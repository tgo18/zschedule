package com.zschedule.common.model;

/**
 * 任务执行结果
 * <p>
 * 由 JobHandler 返回，用于告知调度中心执行是否成功。
 *
 * @author zschedule
 * @since 1.0.0
 */
public class JobResult {

    /**
     * 是否成功
     */
    private boolean success;

    /**
     * 结果信息（成功时为摘要，失败时为错误信息）
     */
    private String message;

    private JobResult() {
    }

    /**
     * 创建成功结果
     *
     * @return 成功结果
     */
    public static JobResult success() {
        JobResult result = new JobResult();
        result.success = true;
        result.message = "success";
        return result;
    }

    /**
     * 创建带消息的成功结果
     *
     * @param message 结果摘要
     * @return 成功结果
     */
    public static JobResult success(String message) {
        JobResult result = new JobResult();
        result.success = true;
        result.message = message;
        return result;
    }

    /**
     * 创建失败结果
     *
     * @param message 错误信息
     * @return 失败结果
     */
    public static JobResult failed(String message) {
        JobResult result = new JobResult();
        result.success = false;
        result.message = message;
        return result;
    }

    /**
     * 从异常创建失败结果
     *
     * @param e 异常
     * @return 失败结果
     */
    public static JobResult failed(Throwable e) {
        JobResult result = new JobResult();
        result.success = false;
        result.message = e.getClass().getSimpleName() + ": " + e.getMessage();
        return result;
    }

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    @Override
    public String toString() {
        return "JobResult{success=" + success + ", message='" + message + "'}";
    }
}
