package com.zschedule.worker.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 标记一个方法为 ZSchedule 任务处理器
 * <p>
 * 使用示例：
 * <pre>{@code
 * @Component
 * public class MyJobs {
 *
 *     @ZJob("orderCleanup")
 *     public JobResult cleanOrders(JobContext context) {
 *         // 业务逻辑
 *         context.log("开始清理过期订单...");
 *         return JobResult.success("清理完成");
 *     }
 *
 *     // 分片任务示例
 *     @ZJob(value = "bigDataProcess", description = "大数据分片处理")
 *     public JobResult processBigData(JobContext context) {
 *         int shardIndex = context.getShardIndex();
 *         int shardTotal = context.getShardTotal();
 *         // 处理当前分片数据
 *         return JobResult.success("分片 " + shardIndex + "/" + shardTotal + " 处理完成");
 *     }
 * }
 * }</pre>
 *
 * @author zschedule
 * @since 1.0.0
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface ZJob {

    /**
     * 处理器名称（全应用内唯一）
     * <p>
     * 与任务定义中的 handlerName 对应。
     */
    String value();

    /**
     * 处理器描述（可选）
     */
    String description() default "";
}
