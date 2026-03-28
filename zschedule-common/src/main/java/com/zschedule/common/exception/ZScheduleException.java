package com.zschedule.common.exception;

/**
 * ZSchedule 基础运行时异常
 *
 * @author zschedule
 * @since 1.0.0
 */
public class ZScheduleException extends RuntimeException {

    private final int code;

    public ZScheduleException(String message) {
        super(message);
        this.code = 500;
    }

    public ZScheduleException(int code, String message) {
        super(message);
        this.code = code;
    }

    public ZScheduleException(String message, Throwable cause) {
        super(message, cause);
        this.code = 500;
    }

    public ZScheduleException(int code, String message, Throwable cause) {
        super(message, cause);
        this.code = code;
    }

    public int getCode() {
        return code;
    }
}
