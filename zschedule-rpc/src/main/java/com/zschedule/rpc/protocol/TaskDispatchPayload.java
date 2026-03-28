package com.zschedule.rpc.protocol;

/**
 * 任务分发消息载荷
 * <p>
 * Server 向 Worker 分发任务时携带的完整信息。
 *
 * @author zschedule
 * @since 1.0.0
 */
public class TaskDispatchPayload {

    /** 执行日志ID（全局唯一，用于结果回报和日志关联）*/
    private Long logId;

    /** 任务ID */
    private Long jobId;

    /** 处理器名称 */
    private String handlerName;

    /** 任务参数 */
    private String jobParam;

    /** 触发时间（毫秒时间戳）*/
    private long triggerTime;

    /** 分片索引（SHARDING_BROADCAST 时使用）*/
    private int shardIndex;

    /** 分片总数 */
    private int shardTotal;

    /** 重试次数 */
    private int retryAttempt;

    /** 执行超时（毫秒，0 表示不限制）*/
    private long timeoutMs;

    /** 工作流实例ID（非工作流任务为 0）*/
    private long workflowInstanceId;

    /** 工作流节点ID */
    private String workflowNodeId;

    public TaskDispatchPayload() {
    }

    public Long getLogId() {
        return logId;
    }

    public void setLogId(Long logId) {
        this.logId = logId;
    }

    public Long getJobId() {
        return jobId;
    }

    public void setJobId(Long jobId) {
        this.jobId = jobId;
    }

    public String getHandlerName() {
        return handlerName;
    }

    public void setHandlerName(String handlerName) {
        this.handlerName = handlerName;
    }

    public String getJobParam() {
        return jobParam;
    }

    public void setJobParam(String jobParam) {
        this.jobParam = jobParam;
    }

    public long getTriggerTime() {
        return triggerTime;
    }

    public void setTriggerTime(long triggerTime) {
        this.triggerTime = triggerTime;
    }

    public int getShardIndex() {
        return shardIndex;
    }

    public void setShardIndex(int shardIndex) {
        this.shardIndex = shardIndex;
    }

    public int getShardTotal() {
        return shardTotal;
    }

    public void setShardTotal(int shardTotal) {
        this.shardTotal = shardTotal;
    }

    public int getRetryAttempt() {
        return retryAttempt;
    }

    public void setRetryAttempt(int retryAttempt) {
        this.retryAttempt = retryAttempt;
    }

    public long getTimeoutMs() {
        return timeoutMs;
    }

    public void setTimeoutMs(long timeoutMs) {
        this.timeoutMs = timeoutMs;
    }

    public long getWorkflowInstanceId() {
        return workflowInstanceId;
    }

    public void setWorkflowInstanceId(long workflowInstanceId) {
        this.workflowInstanceId = workflowInstanceId;
    }

    public String getWorkflowNodeId() {
        return workflowNodeId;
    }

    public void setWorkflowNodeId(String workflowNodeId) {
        this.workflowNodeId = workflowNodeId;
    }
}
