package com.zschedule.common.model;

import com.zschedule.common.enums.JobStatus;
import com.zschedule.common.enums.LogPolicy;
import com.zschedule.common.enums.MisfirePolicy;
import com.zschedule.common.enums.RouteStrategy;
import com.zschedule.common.enums.TriggerType;

import java.time.LocalDateTime;

/**
 * 任务定义信息
 *
 * @author zschedule
 * @since 1.0.0
 */
public class JobInfo {

    /**
     * 任务ID（雪花算法生成）
     */
    private Long jobId;

    /**
     * 所属应用名（Worker 注册时上报）
     */
    private String appName;

    /**
     * 任务名称
     */
    private String jobName;

    /**
     * 任务描述
     */
    private String description;

    /**
     * 处理器名称（对应 @ZJob value 或类名）
     */
    private String handlerName;

    /**
     * 触发器类型
     */
    private TriggerType triggerType;

    /**
     * 触发表达式（CRON: cron表达式; FIXED_RATE/FIXED_DELAY: 毫秒间隔; ONE_TIME: 时间戳）
     */
    private String triggerExpression;

    /**
     * 错过触发策略
     */
    private MisfirePolicy misfirePolicy;

    /**
     * 路由策略
     */
    private RouteStrategy routeStrategy;

    /**
     * 任务参数（JSON 字符串，由 JobContext 传递给处理器）
     */
    private String jobParam;

    /**
     * 最大重试次数（0 表示不重试）
     */
    private int maxRetryCount;

    /**
     * 重试间隔（毫秒）
     */
    private long retryIntervalMs;

    /**
     * 执行超时时间（毫秒，0 表示不限制）
     */
    private long timeoutMs;

    /**
     * 日志记录策略
     */
    private LogPolicy logPolicy;

    /**
     * 日志采样率（logPolicy=SAMPLED 时生效，例如 10 表示每 10 次记录一次）
     */
    private int logSampleRate;

    /**
     * 任务状态
     */
    private JobStatus status;

    /**
     * 下次触发时间（毫秒时间戳）
     */
    private long nextTriggerTime;

    /**
     * 上次触发时间（毫秒时间戳）
     */
    private long lastTriggerTime;

    /**
     * 分配的服务节点槽位（-1 表示未分配）
     */
    private int assignedSlot;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

    public JobInfo() {
    }

    public Long getJobId() {
        return jobId;
    }

    public void setJobId(Long jobId) {
        this.jobId = jobId;
    }

    public String getAppName() {
        return appName;
    }

    public void setAppName(String appName) {
        this.appName = appName;
    }

    public String getJobName() {
        return jobName;
    }

    public void setJobName(String jobName) {
        this.jobName = jobName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getHandlerName() {
        return handlerName;
    }

    public void setHandlerName(String handlerName) {
        this.handlerName = handlerName;
    }

    public TriggerType getTriggerType() {
        return triggerType;
    }

    public void setTriggerType(TriggerType triggerType) {
        this.triggerType = triggerType;
    }

    public String getTriggerExpression() {
        return triggerExpression;
    }

    public void setTriggerExpression(String triggerExpression) {
        this.triggerExpression = triggerExpression;
    }

    public MisfirePolicy getMisfirePolicy() {
        return misfirePolicy;
    }

    public void setMisfirePolicy(MisfirePolicy misfirePolicy) {
        this.misfirePolicy = misfirePolicy;
    }

    public RouteStrategy getRouteStrategy() {
        return routeStrategy;
    }

    public void setRouteStrategy(RouteStrategy routeStrategy) {
        this.routeStrategy = routeStrategy;
    }

    public String getJobParam() {
        return jobParam;
    }

    public void setJobParam(String jobParam) {
        this.jobParam = jobParam;
    }

    public int getMaxRetryCount() {
        return maxRetryCount;
    }

    public void setMaxRetryCount(int maxRetryCount) {
        this.maxRetryCount = maxRetryCount;
    }

    public long getRetryIntervalMs() {
        return retryIntervalMs;
    }

    public void setRetryIntervalMs(long retryIntervalMs) {
        this.retryIntervalMs = retryIntervalMs;
    }

    public long getTimeoutMs() {
        return timeoutMs;
    }

    public void setTimeoutMs(long timeoutMs) {
        this.timeoutMs = timeoutMs;
    }

    public LogPolicy getLogPolicy() {
        return logPolicy;
    }

    public void setLogPolicy(LogPolicy logPolicy) {
        this.logPolicy = logPolicy;
    }

    public int getLogSampleRate() {
        return logSampleRate;
    }

    public void setLogSampleRate(int logSampleRate) {
        this.logSampleRate = logSampleRate;
    }

    public JobStatus getStatus() {
        return status;
    }

    public void setStatus(JobStatus status) {
        this.status = status;
    }

    public long getNextTriggerTime() {
        return nextTriggerTime;
    }

    public void setNextTriggerTime(long nextTriggerTime) {
        this.nextTriggerTime = nextTriggerTime;
    }

    public long getLastTriggerTime() {
        return lastTriggerTime;
    }

    public void setLastTriggerTime(long lastTriggerTime) {
        this.lastTriggerTime = lastTriggerTime;
    }

    public int getAssignedSlot() {
        return assignedSlot;
    }

    public void setAssignedSlot(int assignedSlot) {
        this.assignedSlot = assignedSlot;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    public LocalDateTime getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(LocalDateTime updateTime) {
        this.updateTime = updateTime;
    }

    @Override
    public String toString() {
        return "JobInfo{jobId=" + jobId + ", appName='" + appName + "', jobName='" + jobName
                + "', handlerName='" + handlerName + "', status=" + status + "}";
    }
}
