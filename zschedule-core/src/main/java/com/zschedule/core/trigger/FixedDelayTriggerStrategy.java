package com.zschedule.core.trigger;

/**
 * 固定延迟触发策略
 * <p>
 * 每次任务执行完成后，等待固定毫秒数再触发下次执行。
 * 下次触发时间 = 当前时间 + interval（在执行完成后计算）。
 *
 * @author zschedule
 * @since 1.0.0
 */
public class FixedDelayTriggerStrategy implements TriggerStrategy {

    /** 延迟间隔（毫秒）*/
    private final long delayMs;

    public FixedDelayTriggerStrategy(long delayMs) {
        if (delayMs <= 0) {
            throw new IllegalArgumentException("delayMs 必须大于 0");
        }
        this.delayMs = delayMs;
    }

    @Override
    public long computeNextTriggerTime(long lastExecutionEndTimeMs) {
        // 基于执行完成时间计算，lastTriggerTimeMs 这里语义为上次执行结束时间
        return lastExecutionEndTimeMs + delayMs;
    }

    @Override
    public String getType() {
        return "FIXED_DELAY";
    }

    public long getDelayMs() {
        return delayMs;
    }
}
