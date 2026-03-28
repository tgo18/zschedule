package com.zschedule.core.trigger;

/**
 * 单次执行触发策略
 * <p>
 * 在指定时间触发一次后，不再产生新的触发时间（任务自动转为 DISABLED 状态）。
 *
 * @author zschedule
 * @since 1.0.0
 */
public class OneTimeTriggerStrategy implements TriggerStrategy {

    /** 计划执行时间（毫秒时间戳）*/
    private final long scheduledTimeMs;

    /** 是否已触发 */
    private volatile boolean fired;

    public OneTimeTriggerStrategy(long scheduledTimeMs) {
        if (scheduledTimeMs <= 0) {
            throw new IllegalArgumentException("scheduledTimeMs 必须大于 0");
        }
        this.scheduledTimeMs = scheduledTimeMs;
        this.fired = false;
    }

    @Override
    public long computeNextTriggerTime(long lastTriggerTimeMs) {
        if (fired) {
            // 已触发过，返回 -1 表示不再触发
            return -1L;
        }
        if (lastTriggerTimeMs >= scheduledTimeMs) {
            fired = true;
            return -1L;
        }
        return scheduledTimeMs;
    }

    @Override
    public String getType() {
        return "ONE_TIME";
    }

    public long getScheduledTimeMs() {
        return scheduledTimeMs;
    }
}
