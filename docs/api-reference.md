# ZSchedule API 参考文档

所有 API 路径前缀：`/api/v1/`

## 认证

所有 API（除登录接口）需携带 JWT Token：
```
Authorization: Bearer <token>
```

---

## 认证接口

### 登录

```
POST /api/v1/auth/login
```

**请求体：**
```json
{
  "username": "admin",
  "password": "zschedule123"
}
```

**响应：**
```json
{
  "code": 0,
  "message": "success",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiJ9...",
    "expiresIn": 28800,
    "username": "admin",
    "role": "ADMIN"
  }
}
```

---

## 任务管理

### 创建任务

```
POST /api/v1/jobs
```

**请求体：**
```json
{
  "appName": "order-service",
  "jobName": "订单清理",
  "handlerName": "orderCleanupJob",
  "triggerType": 1,
  "triggerExpression": "0 0 2 * * ?",
  "misfirePolicy": 2,
  "routeStrategy": 3,
  "jobParam": "{\"days\": 30}",
  "maxRetryCount": 3,
  "retryIntervalMs": 60000,
  "timeoutMs": 300000,
  "logPolicy": 1,
  "description": "清理30天前的过期订单"
}
```

**触发类型（triggerType）：**
- `1` = CRON（triggerExpression 为 cron 表达式）
- `2` = FIXED_RATE（triggerExpression 为毫秒间隔）
- `3` = FIXED_DELAY（triggerExpression 为毫秒间隔）
- `4` = ONE_TIME（triggerExpression 为毫秒时间戳）
- `5` = API（仅手动触发）

**路由策略（routeStrategy）：**
- `1` = 轮询
- `2` = 随机
- `3` = 最低负载（推荐）
- `4` = 一致性哈希
- `5` = 故障转移
- `6` = 广播
- `7` = 分片广播

**响应：**
```json
{
  "code": 0,
  "data": {
    "jobId": 1234567890123456789,
    "appName": "order-service",
    "jobName": "订单清理",
    "status": 1,
    "nextTriggerTime": 1735747200000
  }
}
```

---

### 更新任务

```
PUT /api/v1/jobs/{jobId}
```

请求体同创建任务，返回更新后的任务信息。

---

### 删除任务

```
DELETE /api/v1/jobs/{jobId}
```

**响应：**
```json
{"code": 0, "message": "success"}
```

---

### 查询任务详情

```
GET /api/v1/jobs/{jobId}
```

---

### 分页查询任务

```
GET /api/v1/jobs?appName=&jobName=&status=&page=1&size=20
```

**响应：**
```json
{
  "code": 0,
  "data": {
    "records": [...],
    "total": 100,
    "page": 1,
    "size": 20
  }
}
```

---

### 手动触发任务

```
POST /api/v1/jobs/{jobId}/trigger?jobParam=xxx
```

`jobParam` 可选，不传则使用任务默认参数。

---

### 暂停/恢复任务

```
POST /api/v1/jobs/{jobId}/pause
POST /api/v1/jobs/{jobId}/resume
```

---

## 执行日志

### 分页查询日志

```
GET /api/v1/logs?jobId=&status=&from=2026-01-01T00:00:00&to=2026-01-31T23:59:59&page=1&size=20
```

**status 值：**
- `0` = 等待中
- `1` = 分发中
- `2` = 运行中
- `3` = 成功
- `4` = 失败
- `5` = 超时
- `6` = 取消

---

### 查询日志输出内容

```
GET /api/v1/logs/{logId}/output
```

**响应：**
```json
{
  "code": 0,
  "data": "[02:01:00.123] 开始执行...\n[02:01:01.456] 处理完成，共清理 42 条记录"
}
```

---

### 终止运行中的任务

```
POST /api/v1/logs/{logId}/terminate
```

---

## Worker 管理

### 查询 Worker 列表

```
GET /api/v1/workers?appName=order-service
```

**响应：**
```json
{
  "code": 0,
  "data": [
    {
      "appName": "order-service",
      "address": "10.0.0.1:9091",
      "status": 1,
      "cpuUsage": 0.32,
      "memoryUsage": 0.45,
      "runningTaskCount": 3,
      "handlerNames": ["orderCleanupJob", "bigDataJob"],
      "lastHeartbeatTime": "2026-03-28T10:00:00"
    }
  ]
}
```

---

## 工作流管理

### 创建工作流

```
POST /api/v1/workflows
```

**请求体：**
```json
{
  "name": "ETL 数据管道",
  "appName": "data-service",
  "description": "每日数据ETL处理",
  "triggerType": 1,
  "triggerExpression": "0 0 1 * * ?",
  "nodes": [
    {"nodeId": "n1", "type": "JOB", "jobId": 101, "name": "提取数据"},
    {"nodeId": "n2", "type": "JOB", "jobId": 102, "name": "转换数据"},
    {"nodeId": "n3", "type": "JOB", "jobId": 103, "name": "加载数据"}
  ],
  "edges": [
    {"from": "n1", "to": "n2"},
    {"from": "n2", "to": "n3"}
  ]
}
```

**节点类型（type）：**
- `JOB`：执行一个任务
- `FORK`：并行分叉
- `JOIN`：等待所有分支完成
- `DECISION`：条件分支（condition 字段填 SpEL 表达式）

---

### 查询工作流执行实例

```
GET /api/v1/workflows/{workflowId}/instances?page=1&size=20
```

---

## 仪表盘

### 获取汇总指标

```
GET /api/v1/dashboard/summary
```

**响应：**
```json
{
  "code": 0,
  "data": {
    "totalJobs": 256,
    "runningJobs": 12,
    "onlineWorkers": 8,
    "todaySuccessCount": 3421,
    "todayFailCount": 5,
    "successRate": 0.9985
  }
}
```

---

### 获取执行趋势（近 24 小时，按小时）

```
GET /api/v1/dashboard/timeline
```

**响应：**
```json
{
  "code": 0,
  "data": {
    "labels": ["00:00", "01:00", ..., "23:00"],
    "success": [120, 85, ...],
    "fail": [2, 0, ...],
    "total": [122, 85, ...]
  }
}
```

---

## 通用响应格式

```json
{
  "code": 0,         // 0=成功，其他=失败
  "message": "success",
  "data": {}         // 业务数据（失败时为 null）
}
```

**错误码：**
- `400` = 参数错误
- `401` = 未认证
- `403` = 权限不足
- `404` = 资源不存在
- `500` = 服务器内部错误
