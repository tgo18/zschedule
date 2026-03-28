package com.zschedule.core.trigger;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 触发策略单元测试
 *
 * @author zschedule
 * @since 1.0.0
 */
class TriggerStrategyTest {

    /**
     * 测试：固定频率策略计算下次触发时间
     */
    @Test
    void fixedRateShouldComputeNextTimeCorrectly() {
        long intervalMs = 5000L;
        FixedRateTriggerStrategy strategy = new FixedRateTriggerStrategy(intervalMs);

        long lastTrigger = 1000000L;
        long nextTrigger = strategy.computeNextTriggerTime(lastTrigger);

        assertEquals(lastTrigger + intervalMs, nextTrigger,
                "FIXED_RATE 下次触发 = 上次触发 + interval");
        assertEquals("FIXED_RATE", strategy.getType());
    }

    /**
     * 测试：固定延迟策略计算下次触发时间
     */
    @Test
    void fixedDelayShouldComputeNextTimeCorrectly() {
        long delayMs = 3000L;
        FixedDelayTriggerStrategy strategy = new FixedDelayTriggerStrategy(delayMs);

        long lastEndTime = 2000000L;
        long nextTrigger = strategy.computeNextTriggerTime(lastEndTime);

        assertEquals(lastEndTime + delayMs, nextTrigger,
                "FIXED_DELAY 下次触发 = 上次完成时间 + delay");
        assertEquals("FIXED_DELAY", strategy.getType());
    }

    /**
     * 测试：单次执行策略触发一次后返回 -1
     */
    @Test
    void oneTimeShouldFireOnceAndStop() {
        long scheduledTime = System.currentTimeMillis() + 10000;
        OneTimeTriggerStrategy strategy = new OneTimeTriggerStrategy(scheduledTime);

        // 首次：返回计划时间
        long first = strategy.computeNextTriggerTime(0L);
        assertEquals(scheduledTime, first);

        // 触发后（传入 >= scheduledTime）：返回 -1
        long afterFire = strategy.computeNextTriggerTime(scheduledTime);
        assertEquals(-1L, afterFire, "触发后应返回 -1");

        // 再次调用：仍返回 -1
        long again = strategy.computeNextTriggerTime(scheduledTime + 1000);
        assertEquals(-1L, again, "已触发的单次任务应持续返回 -1");
    }

    /**
     * 测试：非法参数抛出异常
     */
    @Test
    void shouldThrowOnInvalidInterval() {
        assertThrows(IllegalArgumentException.class,
                () -> new FixedRateTriggerStrategy(0),
                "intervalMs=0 应抛出异常");

        assertThrows(IllegalArgumentException.class,
                () -> new FixedRateTriggerStrategy(-1),
                "intervalMs<0 应抛出异常");

        assertThrows(IllegalArgumentException.class,
                () -> new FixedDelayTriggerStrategy(0),
                "delayMs=0 应抛出异常");

        assertThrows(IllegalArgumentException.class,
                () -> new OneTimeTriggerStrategy(0),
                "scheduledTime=0 应抛出异常");
    }

    /**
     * 测试：固定频率多次计算结果验证
     */
    @Test
    void fixedRateShouldBeConsistent() {
        long intervalMs = 60000L; // 1 分钟
        FixedRateTriggerStrategy strategy = new FixedRateTriggerStrategy(intervalMs);

        long base = 1700000000000L;
        long t1 = strategy.computeNextTriggerTime(base);
        long t2 = strategy.computeNextTriggerTime(t1);
        long t3 = strategy.computeNextTriggerTime(t2);

        assertEquals(base + intervalMs, t1);
        assertEquals(base + 2 * intervalMs, t2);
        assertEquals(base + 3 * intervalMs, t3);
    }
}
