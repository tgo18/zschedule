package com.zschedule.common.model;

/**
 * 触发上下文，包含本次触发的完整信息
 * <p>
 * 由时间轮引擎生成，传递给 TaskDispatcher 进行路由和分发。
 *
 * @author zschedule
 * @since 1.0.0
 */
public class TriggerContext {

    /**
     * 关联任务ID
     */
    private Long jobId;

    /**
     * 本次触发生成的执行日志ID
     */
    private Long logId;

    /**
     * 触发时间（毫秒时间戳）
     */
    private long triggerTime;

    /**
     * 槽位轮次，用于防止重复触发（fencing token）
     */
    private long slotEpoch;

    /**
     * 触发时的任务参数快照
     */
    private String jobParam;

    /**
     * 分片索引（SHARDING_BROADCAST 模式，从 0 开始）
     */
    private int shardIndex;

    /**
     * 分片总数
     */
    private int shardTotal;

    /**
     * 当前重试次数（0 表示首次执行）
     */
    private int retryAttempt;

    /**
     * 工作流实例ID（非工作流任务为 0）
     */
    private long workflowInstanceId;

    /**
     * 工作流节点ID（非工作流任务为 null）
     */
    private String workflowNodeId;

    public TriggerContext() {
    }

    public Long getJobId() {
        return jobId;
    }

    public void setJobId(Long jobId) {
        this.jobId = jobId;
    }

    public Long getLogId() {
        return logId;
    }

    public void setLogId(Long logId) {
        this.logId = logId;
    }

    public long getTriggerTime() {
        return triggerTime;
    }

    public void setTriggerTime(long triggerTime) {
        this.triggerTime = triggerTime;
    }

    public long getSlotEpoch() {
        return slotEpoch;
    }

    public void setSlotEpoch(long slotEpoch) {
        this.slotEpoch = slotEpoch;
    }

    public String getJobParam() {
        return jobParam;
    }

    public void setJobParam(String jobParam) {
        this.jobParam = jobParam;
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
