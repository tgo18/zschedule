# ZSchedule 架构设计文档

## 1. 设计目标

ZSchedule 是一个高性能分布式定时任务调度框架，针对以下场景设计：

| 目标 | 说明 |
|------|------|
| 高性能 | 10万+任务/分钟，触发延迟 < 10ms |
| 高可用 | 无单点故障，Server/Worker 多节点部署 |
| 轻量级 | 无 Akka/Quartz 重依赖，JVM 内存 < 256MB |
| 优雅 API | 一个注解 `@ZJob` 即可定义任务 |
| 多存储 | MySQL/PostgreSQL/H2，SPI 可扩展 |
| 可观测 | 内置 Micrometer 指标，支持 Prometheus |

## 2. 解决的痛点

### 2.1 对比 xxl-job

| 问题 | xxl-job | ZSchedule |
|------|---------|-----------|
| DB 锁瓶颈 | 每 5 秒 `SELECT ... FOR UPDATE` | 时间轮内存触发，无 DB 锁 |
| 日志表膨胀 | 单表无分区，5M+ 行查询 50s+ | 按月分区，内容表分离 |
| 仅支持 MySQL | 是 | MySQL/PostgreSQL/H2 |
| 无工作流 | 是 | 内置 DAG 工作流引擎 |
| Quartz 依赖 | 是 | 自研时间轮，无 Quartz |

### 2.2 对比 PowerJob

| 问题 | PowerJob | ZSchedule |
|------|----------|-----------|
| Akka 内存开销 | 2-3x 内存 | 无 Akka，Netty 原生 |
| Worker 发现问题 | 偶发 | 持久连接 + 心跳检测 |
| 部署复杂 | 需要独立部署 Server | Server 内嵌 Admin UI |

## 3. 整体架构

```
┌─────────────────────────────────────────────────────────┐
│                  ZSchedule Admin UI                      │
│              (Vue 3 + Element Plus)                      │
└─────────────────────┬───────────────────────────────────┘
                      │ REST API (HTTP)
┌─────────────────────▼───────────────────────────────────┐
│              ZSchedule Server 集群                        │
│  ┌─────────────────────────────────────────────────┐    │
│  │  Leader（DB 乐观锁选举）                          │    │
│  │  ┌────────────┐ ┌────────────┐ ┌────────────┐   │    │
│  │  │ 时间轮引擎  │ │ 任务分发器  │ │  DAG 引擎  │   │    │
│  │  │ TimeWheel  │ │ Dispatcher │ │  Workflow  │   │    │
│  │  └────────────┘ └────────────┘ └────────────┘   │    │
│  └─────────────────────────────────────────────────┘    │
│  ┌─────────────────────────────────────────────────┐    │
│  │  存储层 SPI                                       │    │
│  │  JobRepository | LogRepository | WorkerRepository│    │
│  │  MySQL impl  |  PostgreSQL impl  |  H2 impl      │    │
│  └─────────────────────────────────────────────────┘    │
└─────────────────────┬───────────────────────────────────┘
          Netty RPC   │ (自定义二进制协议，持久连接)
┌─────────────────────▼───────────────────────────────────┐
│           ZSchedule Worker 集群                           │
│  ┌──────────────────┐  ┌──────────────────┐             │
│  │  @ZJob 处理器注册  │  │  心跳 + 指标上报  │             │
│  │  执行线程池        │  │  日志流式上报     │             │
│  └──────────────────┘  └──────────────────┘             │
└─────────────────────────────────────────────────────────┘
```

## 4. 核心模块

### 4.1 时间轮引擎（zschedule-core）

**实现文件：** `com.zschedule.core.schedule.TimeWheelEngine`

```
层级结构：
第 1 层：tickMs=1ms, wheelSize=512  → 覆盖 512ms
第 2 层：tickMs=512ms, wheelSize=512 → 覆盖 ~4.4min
第 3 层：tickMs=~4.4min, wheelSize=512 → 覆盖 ~37.8h
```

**关键性能指标：**
- 任务插入：O(1)
- 任务触发：O(1)
- 内存占用：512 格 × 3 层 = 1536 个槽，每个槽是链表节点
- CPU：DelayQueue 驱动，无空转

**预加载机制：**
服务器每隔 5 分钟从数据库批量查询未来 5 分钟内的触发任务，填充时间轮。
触发路径完全在内存中，无 DB 访问。

### 4.2 RPC 通信层（zschedule-rpc）

**协议格式（17 字节头 + Body）：**
```
+--------+--------+---------+----------+----------+---------+
| Magic  | Version| MsgType | Codec    | SeqId    | BodyLen |
| 2bytes | 1byte  | 1byte   | 1byte    | 8bytes   | 4bytes  |
+--------+--------+---------+----------+----------+---------+
| Body（N bytes）                                           |
+-----------------------------------------------------------+
```

**消息类型：**
- `HEARTBEAT_REQ/RESP`：心跳保活
- `REGISTER_REQ/RESP`：Worker 注册
- `TASK_DISPATCH_REQ/RESP`：任务分发
- `TASK_RESULT_REQ/RESP`：结果回报
- `LOG_REPORT`：日志流式上报

**性能优化：**
- Worker 与 Server 维持**持久 TCP 连接**
- 使用 Netty epoll（Linux）
- 所有 RPC 异步，`CompletableFuture` 回调

### 4.3 路由策略（zschedule-core）

| 策略 | 接口实现 | 适用场景 |
|------|---------|---------|
| ROUND_ROBIN | `RoundRobinRouteHandler` | 均衡分配 |
| RANDOM | `RandomRouteHandler` | 简单随机 |
| LEAST_LOAD | `LeastLoadRouteHandler` | 负载均衡（推荐） |
| CONSISTENT_HASH | `ConsistentHashRouteHandler` | 有状态任务 |
| FAILOVER | `FailoverRouteHandler` | 高可用 |
| BROADCAST | `BroadcastRouteHandler` | 全节点执行 |
| SHARDING_BROADCAST | `ShardingRouteHandler` | 大数据并行 |

### 4.4 Leader 选举（zschedule-server）

**实现文件：** `com.zschedule.server.cluster.LeaderElector`

```sql
-- 原子操作，无 SELECT FOR UPDATE
UPDATE z_distributed_lock
SET owner = ?, expire_time = NOW() + INTERVAL ? SECOND
WHERE lock_name = 'zschedule:leader'
  AND (owner = ? OR expire_time < NOW())
```

- Leader 每 10 秒续期一次（TTL 30 秒）
- Leader 宕机后，其他节点在 30 秒内选出新 Leader
- 成为 Leader 后，通过 `LeaderChangeListener` 通知调度引擎启动预加载

### 4.5 存储层（zschedule-store）

**关键设计决策：**

1. **z_execution_log 按月分区**
   - 清理方式：`ALTER TABLE DROP PARTITION p202603`（瞬间完成，无行锁）
   - 解决 xxl-job 日志表 5M+ 行 50s 查询问题

2. **日志内容分离**
   - 主表 `z_execution_log` 仅存元数据（状态、时间、结果摘要）
   - 内容表 `z_execution_log_content` 存完整输出
   - 分页查询只扫描主表，性能提升 10x+

3. **异步批量写日志**
   - LMAX Disruptor 环形缓冲区收集日志
   - 每 500ms 或积累 200 条批量写入
   - 写日志不阻塞任务分发路径

4. **无 SELECT FOR UPDATE**
   - 每个 Server 节点只查询自己槽位的任务
   - `idx_slot_next_trigger (assigned_slot, status, next_trigger_time)` 索引精确命中

## 5. 数据流

### 5.1 正常任务触发流程

```
1. 预加载（每5分钟）
   DB.findTriggersInWindow() → TimeWheelEngine.addTask()

2. 时间轮触发
   TimeWheelEngine tick → TriggerCallback.onTrigger(ctx)

3. 任务分发
   TaskDispatcher.dispatch(ctx)
     → WorkerManager.getAvailableWorkers(appName, handlerName)
     → RouteStrategyHandler.route(candidates, ctx)
     → RPC TASK_DISPATCH_REQ → Worker

4. Worker 执行
   Worker 收到 TASK_DISPATCH_REQ
     → JobExecutorManager.execute(handlerName, jobContext)
     → JobHandler.execute(context)
     → RPC TASK_RESULT_REQ → Server

5. 结果处理
   Server 收到 TASK_RESULT_REQ
     → 更新 z_execution_log 状态
     → 计算下次触发时间 → 更新 z_job.next_trigger_time
     → 触发告警（若失败）
```

### 5.2 故障转移流程

```
Worker A 宕机
  → Server 心跳检测（90s 超时）
  → WorkerManager.markOffline("worker-A")
  → 正在运行的任务（状态为 RUNNING）重新分发给 Worker B
  → 记录日志状态为 FAILED（若超过重试次数）或重新触发
```

## 6. 集群部署

### 6.1 Server 集群

```yaml
# server-1
zschedule.server.node-id: 1

# server-2
zschedule.server.node-id: 2
```

- 同一时刻只有 Leader 节点执行调度（槽位分配由 Leader 负责）
- Follower 节点提供 REST API 服务，读请求可分散
- Leader 宕机，最多 30 秒内 Follower 接管

### 6.2 Worker 集群

```yaml
zschedule:
  worker:
    app-name: order-service
    server-addresses: server1:9090,server2:9090  # 多个 Server 地址
```

- Worker 自动选择一个 Server 建立连接
- Server 宕机时，Worker 自动切换到其他 Server
- 增加 Worker 实例无需修改任何配置，Server 自动发现

## 7. 性能数据（目标）

| 指标 | 目标值 |
|------|--------|
| 触发精度 | ±10ms |
| 最大任务数 | 100 万+ |
| 每分钟触发量 | 50 万次 |
| 分发延迟（P99） | < 50ms |
| Server 内存（10万任务）| < 512MB |
| Worker 内存 | < 128MB |

## 8. 技术栈

| 组件 | 选型 | 版本 |
|------|------|------|
| Java | JDK 17 LTS | 17+ |
| 框架 | Spring Boot | 3.2.x |
| NIO | Netty | 4.1.x |
| 数据库 | MySQL/PostgreSQL/H2 | 8.0+/14+/2.x |
| 连接池 | HikariCP | 内含 SB3 |
| 日志缓冲 | LMAX Disruptor | 4.0 |
| 指标 | Micrometer + Prometheus | 内含 SB3 |
| 构建 | Maven | 3.9+ |
| 前端 | Vue 3 + Element Plus | 3.x |
