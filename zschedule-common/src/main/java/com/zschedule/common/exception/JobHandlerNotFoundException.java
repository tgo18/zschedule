package com.zschedule.common.exception;

/**
 * 任务处理器未找到异常
 * <p>
 * 当 Worker 收到任务分发请求，但本地未注册对应 handlerName 时抛出。
 *
 * @author zschedule
 * @since 1.0.0
 */
public class JobHandlerNotFoundException extends ZScheduleException {

    public JobHandlerNotFoundException(String handlerName) {
        super(404, "任务处理器未找到: " + handlerName);
    }
}
