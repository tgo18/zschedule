# ZSchedule

高性能、轻量级分布式定时任务调度框架

> 比 xxl-job 更快、比 PowerJob 更轻、注解驱动更优雅

## 核心优势

| 特性 | ZSchedule | xxl-job | PowerJob |
|------|-----------|---------|----------|
| 调度引擎 | **时间轮 O(1)** | DB 轮询（5s） | DB 轮询 |
| 重依赖 | **无** | Quartz | Akka |
| 数据库 | **MySQL/PG/H2** | 仅 MySQL | MySQL/Oracle |
| 日志存储 | **月分区 + 内容分离** | 单表易膨胀 | 单表 |
| 工作流 | **DAG 支持** | 不支持 | 支持 |
| API 风格 | **@ZJob 注解** | 配置式 | 配置式 |
| JVM 内存 | **< 256MB** | ~256MB | ~512MB |

## 架构概览

```
Admin UI (Vue 3)
     │ REST API
ZSchedule Server（时间轮引擎 + 任务分发 + DAG 工作流）
     │ Netty RPC
ZSchedule Worker（@ZJob 注解处理器）
```

## 快速开始

### 1. 接入 Worker（30 秒上手）

```xml
<dependency>
    <groupId>com.zschedule</groupId>
    <artifactId>zschedule-spring-boot-starter</artifactId>
    <version>1.0.0</version>
</dependency>
```

```yaml
# application.yml
zschedule:
  worker:
    app-name: my-app
    server-addresses: localhost:9090
```

```java
@Component
public class MyJobs {

    @ZJob("orderCleanup")
    public JobResult cleanOrders(JobContext context) {
        context.log("清理30天前的订单...");
        // 业务逻辑
        return JobResult.success("清理完成");
    }
}
```

### 2. 启动 Server

```bash
# 初始化数据库后启动（Flyway 自动建表）
java -jar zschedule-server-1.0.0.jar

# Admin UI: http://localhost:8081
# 默认账号: admin / zschedule123
```

## 路由策略

| 策略 | 说明 |
|------|------|
| 最低负载（推荐） | 根据 CPU/内存/任务数自动选择最空闲的 Worker |
| 轮询 | 依次分配 |
| 随机 | 随机选择 |
| 一致性哈希 | 相同参数路由到相同 Worker（有状态任务） |
| 故障转移 | 依次尝试，自动跳过不可用 Worker |
| 广播 | 所有 Worker 都执行 |
| 分片广播 | 数据分片后各 Worker 并行处理 |

## 分片任务示例

```java
@ZJob(value = "bigDataProcess", description = "大数据分片处理")
public JobResult process(JobContext context) {
    int index = context.getShardIndex();
    int total = context.getShardTotal();

    // SELECT * FROM data WHERE MOD(id, total) = index
    return JobResult.success("分片 " + (index+1) + "/" + total + " 完成");
}
```

在 Admin UI 选择路由策略 **分片广播**，框架自动将任务分为 N 片并行执行。

## 工作流（DAG）

```json
{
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

支持串行、并行（FORK/JOIN）、条件分支（DECISION）等节点类型。

## 模块结构

```
zschedule/
├── zschedule-common          # 公共模型、枚举、工具类
├── zschedule-core            # 时间轮、路由策略、DAG 引擎
├── zschedule-rpc             # Netty RPC 通信层
├── zschedule-store           # 存储层 SPI（MySQL/PG/H2）
├── zschedule-server          # 调度服务端（Spring Boot）
├── zschedule-worker          # Worker SDK（Spring Boot）
├── zschedule-admin           # Admin REST API（Spring Boot）
├── zschedule-spring-boot-starter  # Spring Boot 自动配置
└── zschedule-example         # 示例应用
```

## 文档

- [架构设计文档](docs/architecture.md)
- [使用说明](docs/user-guide.md)
- [API 参考](docs/api-reference.md)

## 构建

```bash
mvn clean package -DskipTests
```

## 运行测试

```bash
mvn test
```

## 技术栈

- Java 17 + Spring Boot 3.2
- Netty 4.1（高性能 RPC）
- LMAX Disruptor（异步日志流水线）
- Micrometer + Prometheus（可观测性）
- Vue 3 + Element Plus（Admin UI）
- JUnit 5 + Testcontainers（集成测试）

## License

Apache License 2.0
