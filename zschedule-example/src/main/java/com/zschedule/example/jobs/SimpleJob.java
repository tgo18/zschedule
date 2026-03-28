package com.zschedule.example.jobs;

import com.zschedule.common.model.JobResult;
import com.zschedule.worker.annotation.ZJob;
import com.zschedule.worker.executor.JobContext;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * 示例：简单定时任务
 * <p>
 * 在 Admin 后台创建任务时，handlerName 填写 {@code simpleJob}。
 *
 * @author zschedule
 * @since 1.0.0
 */
@Component
public class SimpleJob {

    /**
     * 示例：每 5 分钟打印一次时间（FIXED_RATE 模式，间隔 300000ms）
     *
     * @param context 执行上下文
     * @return 执行结果
     */
    @ZJob(value = "simpleJob", description = "简单示例任务")
    public JobResult execute(JobContext context) {
        context.log("任务开始执行，参数: {}", context.getJobParam());
        context.log("当前时间: {}", LocalDateTime.now());

        // 模拟业务逻辑
        String result = "处理完成，时间: " + LocalDateTime.now();

        context.log("任务执行完毕");
        return JobResult.success(result);
    }
}
