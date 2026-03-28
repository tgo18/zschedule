package com.zschedule.common.enums;

/**
 * 错过触发策略枚举
 * <p>
 * 当调度服务重启或宕机导致任务错过触发时，决定补偿行为。
 *
 * @author zschedule
 * @since 1.0.0
 */
public enum MisfirePolicy {

    /**
     * 立即触发一次：服务恢复后立即补偿执行一次
     */
    FIRE_IMMEDIATELY(1, "立即触发"),

    /**
     * 等待下次触发：跳过错过的触发，等待下一个调度时间
     */
    FIRE_NEXT_CYCLE(2, "等待下次"),

    /**
     * 忽略：丢弃所有错过的触发
     */
    IGNORE(3, "忽略"),

    /**
     * 全部补偿：补偿执行所有错过的触发次数（谨慎使用）
     */
    FIRE_ALL_MISSED(4, "全部补偿");

    private final int code;
    private final String desc;

    MisfirePolicy(int code, String desc) {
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
     * @return 对应枚举值，未找到返回 FIRE_NEXT_CYCLE
     */
    public static MisfirePolicy of(int code) {
        for (MisfirePolicy policy : values()) {
            if (policy.code == code) {
                return policy;
            }
        }
        return FIRE_NEXT_CYCLE;
    }
}
