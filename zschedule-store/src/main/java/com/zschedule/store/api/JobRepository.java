package com.zschedule.store.api;

import com.zschedule.common.model.JobInfo;
import com.zschedule.common.model.PageResult;

import java.util.List;
import java.util.Optional;

/**
 * 任务定义存储接口
 * <p>
 * 定义任务 CRUD 操作，屏蔽底层数据库差异。
 *
 * @author zschedule
 * @since 1.0.0
 */
public interface JobRepository {

    /**
     * 保存任务（新增或更新）
     *
     * @param job 任务信息
     * @return 保存后的任务信息（含数据库生成字段）
     */
    JobInfo save(JobInfo job);

    /**
     * 根据 ID 查询任务
     *
     * @param jobId 任务ID
     * @return 任务信息，不存在返回 empty
     */
    Optional<JobInfo> findById(long jobId);

    /**
     * 根据应用名查询该应用的所有启用任务
     *
     * @param appName 应用名
     * @return 任务列表，不为 null
     */
    List<JobInfo> findEnabledByAppName(String appName);

    /**
     * 查询指定时间窗口内、属于指定槽位的任务（用于时间轮预加载）
     * <p>
     * 仅返回状态为 NORMAL 的任务。
     *
     * @param fromMs     开始时间（毫秒时间戳，inclusive）
     * @param toMs       结束时间（毫秒时间戳，exclusive）
     * @param serverSlot 服务节点槽位
     * @return 待触发任务列表，不为 null
     */
    List<JobInfo> findTriggersInWindow(long fromMs, long toMs, int serverSlot);

    /**
     * 更新任务的下次触发时间
     *
     * @param jobId           任务ID
     * @param nextTriggerTime 下次触发时间（毫秒时间戳）
     * @return 影响行数
     */
    int updateNextTriggerTime(long jobId, long nextTriggerTime);

    /**
     * 更新任务槽位分配
     *
     * @param jobId        任务ID
     * @param assignedSlot 分配的槽位
     * @return 影响行数
     */
    int updateAssignedSlot(long jobId, int assignedSlot);

    /**
     * 分页查询任务
     *
     * @param query 查询条件
     * @param page  页码（从 1 开始）
     * @param size  每页条数
     * @return 分页结果
     */
    PageResult<JobInfo> findPage(JobQuery query, int page, int size);

    /**
     * 删除任务（逻辑删除或物理删除）
     *
     * @param jobId 任务ID
     * @return 影响行数
     */
    int deleteById(long jobId);
}
