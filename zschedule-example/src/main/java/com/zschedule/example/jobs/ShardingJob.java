package com.zschedule.example.jobs;

import com.zschedule.common.model.JobResult;
import com.zschedule.worker.annotation.ZJob;
import com.zschedule.worker.executor.JobContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * 示例：分片广播任务
 * <p>
 * 使用场景：大数据量处理，将数据按 Worker 数量分片，并行处理。
 * 路由策略选择 SHARDING_BROADCAST，框架自动为每个 Worker 分配不同的 shardIndex。
 *
 * @author zschedule
 * @since 1.0.0
 */
@Component
public class ShardingJob {

    private static final Logger logger = LoggerFactory.getLogger(ShardingJob.class);

    /**
     * 示例：用户数据分片处理
     *
     * @param context 执行上下文，通过 getShardIndex/getShardTotal 获取分片信息
     * @return 执行结果
     */
    @ZJob(value = "shardingJob", description = "分片广播示例任务")
    public JobResult execute(JobContext context) {
        int shardIndex = context.getShardIndex();
        int shardTotal = context.getShardTotal();

        context.log("分片任务开始，分片[{}/{}]", shardIndex + 1, shardTotal);

        // 示例：根据分片信息计算数据范围（实际应结合数据库 MOD 查询）
        // SELECT * FROM user WHERE MOD(id, #{shardTotal}) = #{shardIndex}
        long processedCount = simulateProcess(shardIndex, shardTotal);

        context.log("分片[{}/{}] 处理完成，共处理 {} 条数据", shardIndex + 1, shardTotal, processedCount);
        return JobResult.success(String.format("分片[%d/%d] 处理 %d 条", shardIndex + 1, shardTotal, processedCount));
    }

    /**
     * 模拟数据处理（实际应替换为真实业务逻辑）
     */
    private long simulateProcess(int shardIndex, int shardTotal) {
        logger.info("处理分片 {}/{} 的数据...", shardIndex + 1, shardTotal);
        // 模拟处理耗时
        return 1000L / shardTotal;
    }
}
