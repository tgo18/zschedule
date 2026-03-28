package com.zschedule.store.api;

import com.zschedule.common.enums.JobStatus;

/**
 * 任务查询条件
 *
 * @author zschedule
 * @since 1.0.0
 */
public class JobQuery {

    private String appName;
    private String jobName;
    private String handlerName;
    private JobStatus status;

    public JobQuery() {
    }

    public static JobQuery of() {
        return new JobQuery();
    }

    public JobQuery appName(String appName) {
        this.appName = appName;
        return this;
    }

    public JobQuery jobName(String jobName) {
        this.jobName = jobName;
        return this;
    }

    public JobQuery handlerName(String handlerName) {
        this.handlerName = handlerName;
        return this;
    }

    public JobQuery status(JobStatus status) {
        this.status = status;
        return this;
    }

    public String getAppName() {
        return appName;
    }

    public String getJobName() {
        return jobName;
    }

    public String getHandlerName() {
        return handlerName;
    }

    public JobStatus getStatus() {
        return status;
    }
}
