package com.zschedule.common.enums;

/**
 * 执行日志记录策略枚举
 * <p>
 * 对于高频任务（如每秒触发），可配置降低日志记录频率以减少存储压力。
 *
 * @author zschedule
 * @since 1.0.0
 */
public enum LogPolicy {

    /**
     * 记录所有执行（默认）
     */
    ALL(1, "全量记录"),

    /**
     * 只记录失败
     */
    FAILURES_ONLY(2, "仅记录失败"),

    /**
     * 采样记录（每 N 次记录一次，N 由 logSampleRate 配置）
     */
    SAMPLED(3, "采样记录"),

    /**
     * 不记录任何执行日志
     */
    NONE(4, "不记录");

    private final int code;
    private final String desc;

    LogPolicy(int code, String desc) {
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
     * @return 对应枚举值，未找到返回 ALL
     */
    public static LogPolicy of(int code) {
        for (LogPolicy policy : values()) {
            if (policy.code == code) {
                return policy;
            }
        }
        return ALL;
    }
}
