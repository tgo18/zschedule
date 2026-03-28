package com.zschedule.common.exception;

/**
 * 无可用 Worker 异常
 * <p>
 * 当任务分发时，找不到满足条件的在线 Worker 时抛出。
 *
 * @author zschedule
 * @since 1.0.0
 */
public class NoWorkerAvailableException extends ZScheduleException {

    public NoWorkerAvailableException(String appName, String handlerName) {
        super(503, String.format("应用 [%s] 无可用 Worker 执行处理器 [%s]", appName, handlerName));
    }
}
