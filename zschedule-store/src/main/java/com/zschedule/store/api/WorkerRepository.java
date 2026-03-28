package com.zschedule.store.api;

import com.zschedule.common.model.WorkerInfo;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Worker 节点存储接口
 *
 * @author zschedule
 * @since 1.0.0
 */
public interface WorkerRepository {

    /**
     * 注册或更新 Worker 信息
     *
     * @param worker Worker 信息
     */
    void registerOrUpdate(WorkerInfo worker);

    /**
     * 更新 Worker 心跳信息
     *
     * @param address         Worker 地址
     * @param cpuUsage        CPU 使用率
     * @param memoryUsage     内存使用率
     * @param runningTaskCount 运行中任务数
     * @param queuedTaskCount  队列任务数
     * @param heartbeatTime   心跳时间
     */
    void updateHeartbeat(String address, double cpuUsage, double memoryUsage,
                         int runningTaskCount, int queuedTaskCount, LocalDateTime heartbeatTime);

    /**
     * 根据地址查询 Worker
     *
     * @param address Worker 地址
     * @return Worker 信息，不存在返回 empty
     */
    Optional<WorkerInfo> findByAddress(String address);

    /**
     * 查询指定应用的所有在线 Worker
     *
     * @param appName 应用名
     * @return 在线 Worker 列表，不为 null
     */
    List<WorkerInfo> findOnlineByAppName(String appName);

    /**
     * 标记 Worker 为离线状态
     *
     * @param address Worker 地址
     */
    void markOffline(String address);

    /**
     * 清理长期未心跳的 Worker 记录
     *
     * @param before 心跳时间早于此值的 Worker 将被清理
     * @return 清理条数
     */
    int cleanupStaleWorkers(LocalDateTime before);
}
