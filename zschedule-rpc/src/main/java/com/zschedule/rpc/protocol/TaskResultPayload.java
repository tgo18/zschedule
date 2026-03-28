package com.zschedule.rpc.protocol;

/**
 * 任务执行结果上报载荷
 * <p>
 * Worker 执行完任务后，向 Server 上报执行结果。
 *
 * @author zschedule
 * @since 1.0.0
 */
public class TaskResultPayload {

    /** 对应分发时的执行日志ID */
    private Long logId;

    /** 任务ID */
    private Long jobId;

    /** Worker 地址 */
    private String workerAddress;

    /** 是否成功 */
    private boolean success;

    /** 结果信息（成功时为摘要，失败时为错误信息）*/
    private String result;

    /** 开始执行时间（毫秒时间戳）*/
    private long startTime;

    /** 执行结束时间（毫秒时间戳）*/
    private long endTime;

    public TaskResultPayload() {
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

    public String getWorkerAddress() {
        return workerAddress;
    }

    public void setWorkerAddress(String workerAddress) {
        this.workerAddress = workerAddress;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getResult() {
        return result;
    }

    public void setResult(String result) {
        this.result = result;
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
}
