package com.zschedule.common.enums;

/**
 * 任务状态枚举
 *
 * @author zschedule
 * @since 1.0.0
 */
public enum JobStatus {

    /**
     * 正常（启用）
     */
    NORMAL(1, "正常"),

    /**
     * 暂停
     */
    PAUSED(2, "暂停"),

    /**
     * 已禁用
     */
    DISABLED(3, "已禁用");

    private final int code;
    private final String desc;

    JobStatus(int code, String desc) {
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
     * @param code 状态码
     * @return 对应枚举值，未找到返回 null
     */
    public static JobStatus of(int code) {
        for (JobStatus status : values()) {
            if (status.code == code) {
                return status;
            }
        }
        return null;
    }
}
