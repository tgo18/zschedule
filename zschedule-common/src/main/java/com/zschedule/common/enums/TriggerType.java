package com.zschedule.common.enums;

/**
 * 触发器类型枚举
 *
 * @author zschedule
 * @since 1.0.0
 */
public enum TriggerType {

    /**
     * CRON 表达式触发（支持 5/6/7 字段）
     */
    CRON(1, "CRON"),

    /**
     * 固定频率触发（间隔固定毫秒数，从上次触发时间计算）
     */
    FIXED_RATE(2, "固定频率"),

    /**
     * 固定延迟触发（间隔固定毫秒数，从上次执行完成时间计算）
     */
    FIXED_DELAY(3, "固定延迟"),

    /**
     * 一次性触发（指定时间触发一次后禁用）
     */
    ONE_TIME(4, "单次执行"),

    /**
     * API 触发（仅通过 REST API 手动触发）
     */
    API(5, "API触发");

    private final int code;
    private final String desc;

    TriggerType(int code, String desc) {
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
     * @param code 类型码
     * @return 对应枚举值，未找到返回 null
     */
    public static TriggerType of(int code) {
        for (TriggerType type : values()) {
            if (type.code == code) {
                return type;
            }
        }
        return null;
    }
}
