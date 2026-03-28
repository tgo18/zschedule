package com.zschedule.store.api;

import com.zschedule.common.enums.ExecutionStatus;
import com.zschedule.common.model.JobExecutionLog;
import com.zschedule.common.model.PageResult;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * 任务执行日志存储接口
 *
 * @author zschedule
 * @since 1.0.0
 */
public interface JobExecutionLogRepository {

    /**
     * 保存执行日志（异步批量写入）
     *
     * @param log 执行日志
     */
    void save(JobExecutionLog log);

    /**
     * 更新执行状态
     *
     * @param logId     日志ID
     * @param status    新状态
     * @param result    执行结果（可为 null）
     * @param startTime 开始时间（毫秒时间戳，可为 0）
     * @param endTime   结束时间（毫秒时间戳，可为 0）
     * @return 影响行数
     */
    int updateStatus(long logId, ExecutionStatus status, String result, long startTime, long endTime);

    /**
     * 根据 ID 查询执行日志
     *
     * @param logId 日志ID
     * @return 执行日志，不存在返回 empty
     */
    Optional<JobExecutionLog> findById(long logId);

    /**
     * 分页查询执行日志
     *
     * @param query 查询条件
     * @param page  页码（从 1 开始）
     * @param size  每页条数
     * @return 分页结果
     */
    PageResult<JobExecutionLog> findPage(LogQuery query, int page, int size);

    /**
     * 保存执行日志详情（输出内容）
     *
     * @param logId      日志ID
     * @param logContent 详细输出内容
     */
    void saveLogContent(long logId, String logContent);

    /**
     * 查询执行日志详情
     *
     * @param logId 日志ID
     * @return 详细输出内容，不存在返回 null
     */
    String findLogContent(long logId);

    /**
     * 清理指定时间之前的执行日志（按分区删除，O(1) 操作）
     *
     * @param before 截止时间
     * @return 删除记录数（分区删除时为估算值）
     */
    int cleanupBefore(LocalDateTime before);
}
