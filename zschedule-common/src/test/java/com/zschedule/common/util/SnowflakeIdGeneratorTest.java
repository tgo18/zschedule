package com.zschedule.common.util;

import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 雪花算法 ID 生成器单元测试
 *
 * @author zschedule
 * @since 1.0.0
 */
class SnowflakeIdGeneratorTest {

    /**
     * 测试：生成的 ID 为正数
     */
    @Test
    void shouldGeneratePositiveId() {
        SnowflakeIdGenerator generator = new SnowflakeIdGenerator(1, 1);
        long id = generator.nextId();
        assertTrue(id > 0, "生成的ID应为正数");
    }

    /**
     * 测试：连续生成的 ID 单调递增
     */
    @Test
    void shouldGenerateMonotonicallyIncreasingIds() {
        SnowflakeIdGenerator generator = new SnowflakeIdGenerator(0, 0);
        long prev = generator.nextId();
        for (int i = 0; i < 1000; i++) {
            long current = generator.nextId();
            assertTrue(current > prev, "ID 应单调递增");
            prev = current;
        }
    }

    /**
     * 测试：不同节点生成的 ID 不冲突
     */
    @Test
    void shouldNotCollideAcrossNodes() {
        SnowflakeIdGenerator generator1 = new SnowflakeIdGenerator(1, 0);
        SnowflakeIdGenerator generator2 = new SnowflakeIdGenerator(2, 0);

        long id1 = generator1.nextId();
        long id2 = generator2.nextId();
        assertNotEquals(id1, id2, "不同节点生成的 ID 不应相同");
    }

    /**
     * 测试：多线程并发生成 ID 无重复
     */
    @Test
    void shouldBeUniqueUnderConcurrency() throws InterruptedException {
        SnowflakeIdGenerator generator = new SnowflakeIdGenerator(0, 0);
        int threadCount = 10;
        int idsPerThread = 1000;
        Set<Long> ids = ConcurrentHashMap.newKeySet();
        AtomicInteger errorCount = new AtomicInteger(0);
        CountDownLatch latch = new CountDownLatch(threadCount);

        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        for (int t = 0; t < threadCount; t++) {
            executor.submit(() -> {
                try {
                    for (int i = 0; i < idsPerThread; i++) {
                        long id = generator.nextId();
                        if (!ids.add(id)) {
                            errorCount.incrementAndGet();
                        }
                    }
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await(10, TimeUnit.SECONDS);
        executor.shutdown();

        assertEquals(0, errorCount.get(), "并发生成的 ID 不应有重复");
        assertEquals(threadCount * idsPerThread, ids.size(), "应生成预期数量的 ID");
    }

    /**
     * 测试：非法参数抛出异常
     */
    @Test
    void shouldThrowOnInvalidParams() {
        assertThrows(IllegalArgumentException.class,
                () -> new SnowflakeIdGenerator(-1, 0), "workerId=-1 应抛出异常");

        assertThrows(IllegalArgumentException.class,
                () -> new SnowflakeIdGenerator(0, 32), "dataCenterId=32 应抛出异常");

        assertThrows(IllegalArgumentException.class,
                () -> new SnowflakeIdGenerator(32, 0), "workerId=32 应抛出异常");
    }
}
