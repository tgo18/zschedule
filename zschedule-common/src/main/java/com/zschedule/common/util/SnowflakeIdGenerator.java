package com.zschedule.common.util;

/**
 * 雪花算法 ID 生成器
 * <p>
 * 结构（64 bit）：
 * <pre>
 * 0 | 41位时间戳 | 5位数据中心ID | 5位机器ID | 12位序列号
 * </pre>
 * <ul>
 *   <li>时间戳：相对于起始纪元的毫秒数，可用约 69 年</li>
 *   <li>数据中心ID：0~31</li>
 *   <li>机器ID：0~31</li>
 *   <li>序列号：同一毫秒内最多生成 4096 个 ID</li>
 * </ul>
 *
 * @author zschedule
 * @since 1.0.0
 */
public class SnowflakeIdGenerator {

    /** 起始纪元：2024-01-01 00:00:00 UTC */
    private static final long EPOCH = 1704067200000L;

    /** 机器ID位数 */
    private static final long WORKER_ID_BITS = 5L;

    /** 数据中心ID位数 */
    private static final long DATA_CENTER_ID_BITS = 5L;

    /** 序列号位数 */
    private static final long SEQUENCE_BITS = 12L;

    /** 最大机器ID（31）*/
    private static final long MAX_WORKER_ID = ~(-1L << WORKER_ID_BITS);

    /** 最大数据中心ID（31）*/
    private static final long MAX_DATA_CENTER_ID = ~(-1L << DATA_CENTER_ID_BITS);

    /** 机器ID 左移位数 */
    private static final long WORKER_ID_SHIFT = SEQUENCE_BITS;

    /** 数据中心ID 左移位数 */
    private static final long DATA_CENTER_ID_SHIFT = SEQUENCE_BITS + WORKER_ID_BITS;

    /** 时间戳 左移位数 */
    private static final long TIMESTAMP_LEFT_SHIFT = SEQUENCE_BITS + WORKER_ID_BITS + DATA_CENTER_ID_BITS;

    /** 序列号掩码（4095）*/
    private static final long SEQUENCE_MASK = ~(-1L << SEQUENCE_BITS);

    private final long workerId;
    private final long dataCenterId;

    private long sequence = 0L;
    private long lastTimestamp = -1L;

    /**
     * 创建 ID 生成器
     *
     * @param workerId     机器ID（0~31）
     * @param dataCenterId 数据中心ID（0~31）
     */
    public SnowflakeIdGenerator(long workerId, long dataCenterId) {
        if (workerId > MAX_WORKER_ID || workerId < 0) {
            throw new IllegalArgumentException(
                    String.format("workerId 必须在 [0, %d] 范围内", MAX_WORKER_ID));
        }
        if (dataCenterId > MAX_DATA_CENTER_ID || dataCenterId < 0) {
            throw new IllegalArgumentException(
                    String.format("dataCenterId 必须在 [0, %d] 范围内", MAX_DATA_CENTER_ID));
        }
        this.workerId = workerId;
        this.dataCenterId = dataCenterId;
    }

    /**
     * 生成下一个唯一ID（线程安全）
     *
     * @return 全局唯一 long 类型 ID
     */
    public synchronized long nextId() {
        long timestamp = currentTimeMs();

        if (timestamp < lastTimestamp) {
            throw new RuntimeException(
                    String.format("时钟回拨，拒绝生成ID。上次时间戳: %d, 当前时间戳: %d", lastTimestamp, timestamp));
        }

        if (lastTimestamp == timestamp) {
            sequence = (sequence + 1) & SEQUENCE_MASK;
            if (sequence == 0) {
                // 当前毫秒序列号耗尽，等待下一毫秒
                timestamp = waitNextMillis(lastTimestamp);
            }
        } else {
            sequence = 0L;
        }

        lastTimestamp = timestamp;

        return ((timestamp - EPOCH) << TIMESTAMP_LEFT_SHIFT)
                | (dataCenterId << DATA_CENTER_ID_SHIFT)
                | (workerId << WORKER_ID_SHIFT)
                | sequence;
    }

    /**
     * 等待到下一毫秒
     *
     * @param lastTimestamp 上次时间戳
     * @return 下一毫秒时间戳
     */
    private long waitNextMillis(long lastTimestamp) {
        long timestamp = currentTimeMs();
        while (timestamp <= lastTimestamp) {
            timestamp = currentTimeMs();
        }
        return timestamp;
    }

    private long currentTimeMs() {
        return System.currentTimeMillis();
    }
}
