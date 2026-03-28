package com.zschedule.common.model;

import com.zschedule.common.enums.ExecutionStatus;

import java.time.LocalDateTime;

/**
 * 任务执行日志
 *
 * @author zschedule
 * @since 1.0.0
 */
public class JobExecutionLog {

    /**
     * 日志ID（雪花算法生成）
     */
    private Long logId;

    /**
     * 关联任务ID
     */
    private Long jobId;

    /**
     * 关联工作流实例ID（非工作流任务为 0）
     */
    private Long workflowInstanceId;

    /**
     * 执行该任务的 Worker 地址（ip:port）
     */
    private String workerAddress;

    /**
     * 执行状态
     */
    private ExecutionStatus status;

    /**
     * 触发时的任务参数快照
     */
    private String jobParam;

    /**
     * 触发时间（毫秒时间戳）
     */
    private long triggerTime;

    /**
     * Worker 开始执行时间（毫秒时间戳）
     */
    private long startTime;

    /**
     * 执行结束时间（毫秒时间戳）
     */
    private long endTime;

    /**
     * 执行结果摘要（截断到 2048 字符）
     */
    private String result;

    /**
     * 当前重试次数（0 表示首次执行）
     */
    private int retryAttempt;

    /**
     * 日志创建时间
     */
    private LocalDateTime createTime;

    public JobExecutionLog() {
    }

    /**
     * 计算执行耗时（毫秒）
     *
     * @return 耗时，未结束返回 -1
     */
    public long costMs() {
        if (startTime > 0 && endTime > 0) {
            return endTime - startTime;
        }
        return -1L;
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

    public Long getWorkflowInstanceId() {
        return workflowInstanceId;
    }

    public void setWorkflowInstanceId(Long workflowInstanceId) {
        this.workflowInstanceId = workflowInstanceId;
    }

    public String getWorkerAddress() {
        return workerAddress;
    }

    public void setWorkerAddress(String workerAddress) {
        this.workerAddress = workerAddress;
    }

    public ExecutionStatus getStatus() {
        return status;
    }

    public void setStatus(ExecutionStatus status) {
        this.status = status;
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

    public long getStartTime() {
        return startTime;
    }

    public void setStartTime(long startTime) {
        this.startTime = startTime;
    }

    public long getEndTime() {
        return endTime;
    }

    public void setEndTime(long endTime) {
        this.endTime = endTime;
    }

    public String getResult() {
        return result;
    }

    public void setResult(String result) {
        this.result = result;
    }

    public int getRetryAttempt() {
        return retryAttempt;
    }

    public void setRetryAttempt(int retryAttempt) {
        this.retryAttempt = retryAttempt;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    @Override
    public String toString() {
        return "JobExecutionLog{logId=" + logId + ", jobId=" + jobId + ", status=" + status
                + ", workerAddress='" + workerAddress + "', costMs=" + costMs() + "}";
    }
}
