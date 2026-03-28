package com.zschedule.store.api;

import com.zschedule.common.enums.ExecutionStatus;

import java.time.LocalDateTime;

/**
 * 执行日志查询条件
 *
 * @author zschedule
 * @since 1.0.0
 */
public class LogQuery {

    private Long jobId;
    private ExecutionStatus status;
    private LocalDateTime fromTime;
    private LocalDateTime toTime;
    private String workerAddress;

    public LogQuery() {
    }

    public static LogQuery of() {
        return new LogQuery();
    }

    public LogQuery jobId(Long jobId) {
        this.jobId = jobId;
        return this;
    }

    public LogQuery status(ExecutionStatus status) {
        this.status = status;
        return this;
    }

    public LogQuery fromTime(LocalDateTime fromTime) {
        this.fromTime = fromTime;
        return this;
    }

    public LogQuery toTime(LocalDateTime toTime) {
        this.toTime = toTime;
        return this;
    }

    public LogQuery workerAddress(String workerAddress) {
        this.workerAddress = workerAddress;
        return this;
    }

    public Long getJobId() {
        return jobId;
    }

    public ExecutionStatus getStatus() {
        return status;
    }

    public LocalDateTime getFromTime() {
        return fromTime;
    }

    public LocalDateTime getToTime() {
        return toTime;
    }

    public String getWorkerAddress() {
        return workerAddress;
    }
}
