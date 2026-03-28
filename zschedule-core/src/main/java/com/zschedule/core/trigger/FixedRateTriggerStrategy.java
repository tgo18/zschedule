package com.zschedule.core.trigger;

/**
 * 固定频率触发策略
 * <p>
 * 从上次触发时间开始，每隔固定毫秒数触发一次。
 * 与 {@link FixedDelayTriggerStrategy} 的区别：
 * <ul>
 *   <li>FIXED_RATE：下次触发 = 上次触发时间 + interval（不受执行耗时影响）</li>
 *   <li>FIXED_DELAY：下次触发 = 上次执行完成时间 + interval（受执行耗时影响）</li>
 * </ul>
 *
 * @author zschedule
 * @since 1.0.0
 */
public class FixedRateTriggerStrategy implements TriggerStrategy {

    /** 触发间隔（毫秒）*/
    private final long intervalMs;

    public FixedRateTriggerStrategy(long intervalMs) {
        if (intervalMs <= 0) {
            throw new IllegalArgumentException("intervalMs 必须大于 0");
        }
        this.intervalMs = intervalMs;
    }

    @Override
    public long computeNextTriggerTime(long lastTriggerTimeMs) {
        return lastTriggerTimeMs + intervalMs;
    }

    @Override
    public String getType() {
        return "FIXED_RATE";
    }

    public long getIntervalMs() {
        return intervalMs;
    }
}
