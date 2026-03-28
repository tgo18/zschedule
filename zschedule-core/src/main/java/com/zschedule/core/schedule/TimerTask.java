package com.zschedule.core.schedule;

import com.zschedule.common.model.TriggerContext;

/**
 * 时间轮定时任务
 * <p>
 * 封装一次任务触发，放入时间轮指定槽位等待执行。
 *
 * @author zschedule
 * @since 1.0.0
 */
public class TimerTask {

    /**
     * 触发上下文
     */
    private final TriggerContext triggerContext;

    /**
     * 计划触发时间（毫秒时间戳）
     */
    private final long triggerTimeMs;

    /**
     * 任务取消标志
     */
    private volatile boolean cancelled;

    public TimerTask(TriggerContext triggerContext, long triggerTimeMs) {
        this.triggerContext = triggerContext;
        this.triggerTimeMs = triggerTimeMs;
        this.cancelled = false;
    }

    /**
     * 取消该任务（已放入时间轮但尚未触发时使用）
     */
    public void cancel() {
        this.cancelled = true;
    }

    public TriggerContext getTriggerContext() {
        return triggerContext;
    }

    public long getTriggerTimeMs() {
        return triggerTimeMs;
    }

    public boolean isCancelled() {
        return cancelled;
    }
}
