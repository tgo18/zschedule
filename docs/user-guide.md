# ZSchedule 使用说明

## 快速开始

### 1. 环境要求

- JDK 17+
- Maven 3.9+
- MySQL 8.0+ 或 PostgreSQL 14+（开发测试可用 H2）

### 2. 启动 Server

**（1）创建数据库：**
```sql
CREATE DATABASE zschedule DEFAULT CHARACTER SET utf8mb4;
```

**（2）配置 application.yml：**
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/zschedule?useUnicode=true&characterEncoding=utf8
    username: root
    password: yourpassword

zschedule:
  server:
    rpc-port: 9090
    node-id: 1
```

**（3）启动 Server：**
```bash
java -jar zschedule-server-1.0.0.jar
```

Flyway 会自动初始化所有表结构（包含默认管理员 `admin/zschedule123`）。

**（4）访问 Admin UI：**
打开浏览器访问 `http://localhost:8081`，默认账号 `admin/zschedule123`。

---

### 3. 接入 Worker

**（1）添加依赖（Maven）：**
```xml
<dependency>
    <groupId>com.zschedule</groupId>
    <artifactId>zschedule-spring-boot-starter</artifactId>
    <version>1.0.0</version>
</dependency>
```

**（2）配置 application.yml：**
```yaml
zschedule:
  worker:
    app-name: my-application          # 应用名（必填）
    server-addresses: localhost:9090   # Server RPC 地址
    rpc-port: 9091                    # 本 Worker RPC 端口
```

**（3）定义任务处理器：**
```java
@Component
public class MyJobs {

    /**
     * 简单任务：handleName = "helloJob"
     */
    @ZJob("helloJob")
    public JobResult hello(JobContext context) {
        context.log("执行参数: {}", context.getJobParam());
        return JobResult.success("Hello from Worker!");
    }

    /**
     * 分片任务：handleName = "bigDataJob"
     * 配合 SHARDING_BROADCAST 路由策略使用
     */
    @ZJob(value = "bigDataJob", description = "大数据分片处理")
    public JobResult processBigData(JobContext context) {
        int index = context.getShardIndex();
        int total = context.getShardTotal();

        context.log("处理分片 [{}/{}]", index + 1, total);

        // SELECT * FROM data WHERE MOD(id, ?) = ?
        // dataRepository.processSharding(total, index);

        return JobResult.success("分片 " + (index + 1) + "/" + total + " 完成");
    }
}
```

---

## 在 Admin 后台创建任务

### 创建 CRON 任务

1. 进入 **任务管理** → 点击 **新建任务**
2. 填写字段：

| 字段 | 值 | 说明 |
|------|----|------|
| 应用名 | my-application | 与 worker.app-name 一致 |
| 任务名称 | 数据清理 | 任意描述性名称 |
| 处理器名称 | helloJob | 对应 @ZJob("helloJob") |
| 触发类型 | CRON | |
| CRON 表达式 | `0 0 2 * * ?` | 每天 2 点执行 |
| 路由策略 | 最低负载 | 推荐 |
| 最大重试次数 | 3 | |

3. 点击 **保存** → 任务状态自动变为 **正常**

### 创建分片任务

| 字段 | 值 |
|------|----|
| 触发类型 | CRON |
| 路由策略 | 分片广播 |
| 处理器名称 | bigDataJob |

分片广播模式下，框架自动将 Worker 数量作为 `shardTotal`，
依次分配 `shardIndex = 0, 1, 2...` 到各 Worker 并行执行。

### 手动触发

在任务列表中点击 **触发** 按钮，或通过 API：
```bash
curl -X POST http://localhost:8081/api/v1/jobs/123/trigger \
  -H "Authorization: Bearer <token>"
```

---

## 工作流（DAG）使用

### 创建串行工作流

```
提取数据 → 转换数据 → 加载数据
```

在 Admin UI **工作流设计器** 中：
1. 拖拽 3 个 Job 节点
2. 连接边：extract → transform → load
3. 配置触发时间

### 通过 API 创建

```json
POST /api/v1/workflows
{
  "name": "ETL 数据管道",
  "appName": "data-service",
  "triggerType": 1,
  "triggerExpression": "0 0 1 * * ?",
  "nodes": [
    {"nodeId": "n1", "type": "JOB", "jobId": 101},
    {"nodeId": "n2", "type": "JOB", "jobId": 102},
    {"nodeId": "n3", "type": "JOB", "jobId": 103}
  ],
  "edges": [
    {"from": "n1", "to": "n2"},
    {"from": "n2", "to": "n3"}
  ]
}
```

---

## 常见配置

### 错过触发策略

| 策略 | 适用场景 |
|------|---------|
| FIRE_IMMEDIATELY | 数据同步类任务，宕机重启后补偿执行 |
| FIRE_NEXT_CYCLE（默认）| 定时报告类任务，跳过错过的时间 |
| IGNORE | 日志清理等幂等任务，无需补偿 |
| FIRE_ALL_MISSED | 计费类任务，必须全部执行 |

### 日志策略

高频任务（如每秒执行）建议设置 `logPolicy: FAILURES_ONLY` 减少存储压力：

```yaml
# 在 Admin 编辑任务时配置，或通过 API：
{
  "logPolicy": 2  // 1=全量 2=仅失败 3=采样 4=不记录
}
```

### 超时配置

```java
// 在任务定义中配置（Admin UI 或 API）
timeoutMs: 60000  // 60 秒超时，超时后 Worker 执行被中断
```

---

## 集群部署

### Server 集群（2 节点）

```yaml
# server-1/application.yml
zschedule.server.node-id: 1

# server-2/application.yml
zschedule.server.node-id: 2
```

两个 Server 共享同一数据库，自动 Leader 选举，无需 ZooKeeper。

### Worker 集群

Worker 直接启动多实例，配置相同：
```yaml
zschedule:
  worker:
    app-name: order-service
    server-addresses: server1:9090,server2:9090
```

新增 Worker 无需修改任何配置，Server 自动发现并纳入路由池。

---

## 监控

ZSchedule 内置 Micrometer 指标，默认导出 Prometheus 格式：

```
GET /actuator/prometheus
```

关键指标：
- `zschedule_trigger_total{status="success/failed"}` 触发计数
- `zschedule_dispatch_duration_ms` 分发延迟
- `zschedule_worker_count{app,status}` Worker 在线数
- `zschedule_timewheel_task_count` 时间轮中任务数

---

## 告警配置

在 Admin UI **告警规则** 中配置：

| 类型 | 说明 |
|------|------|
| 连续失败 N 次 | 任务连续失败超过阈值 |
| 执行超时 | 任务执行时间超过配置 |
| Worker 离线 | 应用下所有 Worker 离线 |

支持渠道：Webhook、Email、DingTalk、Slack
