package com.zschedule.common.enums;

/**
 * 任务执行状态枚举
 *
 * @author zschedule
 * @since 1.0.0
 */
public enum ExecutionStatus {

    /**
     * 等待分发
     */
    PENDING(0, "等待中"),

    /**
     * 正在分发到 Worker
     */
    DISPATCHING(1, "分发中"),

    /**
     * Worker 正在执行
     */
    RUNNING(2, "执行中"),

    /**
     * 执行成功
     */
    SUCCESS(3, "成功"),

    /**
     * 执行失败
     */
    FAILED(4, "失败"),

    /**
     * 执行超时
     */
    TIMEOUT(5, "超时"),

    /**
     * 已取消
     */
    CANCELLED(6, "已取消"),

    /**
     * 分发失败（无可用 Worker）
     */
    DISPATCH_FAILED(7, "分发失败");

    private final int code;
    private final String desc;

    ExecutionStatus(int code, String desc) {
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
     * 判断是否为终态（不可再变更）
     *
     * @return 是否终态
     */
    public boolean isTerminal() {
        return this == SUCCESS || this == FAILED || this == TIMEOUT
                || this == CANCELLED || this == DISPATCH_FAILED;
    }

    /**
     * 根据 code 获取枚举值
     *
     * @param code 状态码
     * @return 对应枚举值，未找到返回 null
     */
    public static ExecutionStatus of(int code) {
        for (ExecutionStatus status : values()) {
            if (status.code == code) {
                return status;
            }
        }
        return null;
    }
}
