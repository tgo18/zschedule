package com.zschedule.common.enums;

/**
 * 任务路由策略枚举
 *
 * @author zschedule
 * @since 1.0.0
 */
public enum RouteStrategy {

    /**
     * 轮询：按顺序依次选择 Worker
     */
    ROUND_ROBIN(1, "轮询"),

    /**
     * 随机：随机选择一个 Worker
     */
    RANDOM(2, "随机"),

    /**
     * 最低负载：选择当前负载（CPU/内存/任务数）最低的 Worker
     */
    LEAST_LOAD(3, "最低负载"),

    /**
     * 一致性哈希：相同参数的任务路由到相同 Worker（适合有状态任务）
     */
    CONSISTENT_HASH(4, "一致性哈希"),

    /**
     * 故障转移：依次尝试，直到找到可用 Worker
     */
    FAILOVER(5, "故障转移"),

    /**
     * 广播：分发到所有在线 Worker（每个 Worker 都执行一次）
     */
    BROADCAST(6, "广播"),

    /**
     * 分片广播：将任务分成 N 片，每片分配一个 Worker 并行执行
     */
    SHARDING_BROADCAST(7, "分片广播");

    private final int code;
    private final String desc;

    RouteStrategy(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public int getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }

    /**
     * 根据 code 获取枚举值
     *
     * @param code 策略码
     * @return 对应枚举值，未找到返回 ROUND_ROBIN
     */
    public static RouteStrategy of(int code) {
        for (RouteStrategy strategy : values()) {
            if (strategy.code == code) {
                return strategy;
            }
        }
        return ROUND_ROBIN;
    }
}
