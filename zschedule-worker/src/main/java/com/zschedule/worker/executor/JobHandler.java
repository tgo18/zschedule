package com.zschedule.worker.executor;

import com.zschedule.common.model.JobResult;

/**
 * 任务处理器接口（注解驱动方式的替代选项）
 * <p>
 * 两种定义任务的方式：
 * <ol>
 *   <li>注解方式（推荐）：在普通方法上标注 {@link com.zschedule.worker.annotation.ZJob}</li>
 *   <li>接口方式：实现此接口，Bean 名称即为处理器名称</li>
 * </ol>
 * <p>
 * 接口方式示例：
 * <pre>{@code
 * @Component("myJobHandler")
 * public class MyJobHandler implements JobHandler {
 *     @Override
 *     public JobResult execute(JobContext context) throws Exception {
 *         return JobResult.success("done");
 *     }
 * }
 * }</pre>
 *
 * @author zschedule
 * @since 1.0.0
 */
@FunctionalInterface
public interface JobHandler {

    /**
     * 执行任务
     *
     * @param context 执行上下文
     * @return 执行结果
     * @throws Exception 执行过程中的异常（框架会捕获并记录为失败）
     */
    JobResult execute(JobContext context) throws Exception;
}
