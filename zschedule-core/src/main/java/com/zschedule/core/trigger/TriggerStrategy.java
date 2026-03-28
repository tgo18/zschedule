package com.zschedule.core.trigger;

/**
 * 触发策略接口
 * <p>
 * 负责计算任务下次触发时间，解耦触发时间计算逻辑和调度引擎。
 *
 * @author zschedule
 * @since 1.0.0
 */
public interface TriggerStrategy {

    /**
     * 计算下次触发时间
     *
     * @param lastTriggerTimeMs 上次触发时间（毫秒时间戳），首次触发传入当前时间
     * @return 下次触发时间（毫秒时间戳），返回 -1 表示不再触发
     */
    long computeNextTriggerTime(long lastTriggerTimeMs);

    /**
     * 获取触发策略类型标识
     *
     * @return 策略类型字符串
     */
    String getType();
}
