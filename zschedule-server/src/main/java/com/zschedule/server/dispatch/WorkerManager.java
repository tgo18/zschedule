package com.zschedule.server.dispatch;

import com.zschedule.common.model.WorkerInfo;
import com.zschedule.rpc.protocol.HeartbeatPayload;
import com.zschedule.rpc.protocol.RegisterPayload;

import java.util.List;
import java.util.Optional;

/**
 * Worker 管理器接口
 * <p>
 * 维护所有在线 Worker 的实时状态，提供注册、注销、心跳更新和查询功能。
 * 底层结合内存缓存（ConcurrentHashMap）和数据库持久化，保证高性能读取。
 *
 * @author zschedule
 * @since 1.0.0
 */
public interface WorkerManager {

    /**
     * Worker 注册
     *
     * @param payload 注册信息
     * @return 注册后的 WorkerInfo
     */
    WorkerInfo register(RegisterPayload payload);

    /**
     * 处理 Worker 心跳
     *
     * @param payload 心跳信息
     */
    void handleHeartbeat(HeartbeatPayload payload);

    /**
     * 标记 Worker 离线（连接断开时调用）
     *
     * @param address Worker 地址
     */
    void markOffline(String address);

    /**
     * 获取指定应用下所有在线且支持指定处理器的 Worker
     *
     * @param appName     应用名
     * @param handlerName 处理器名称
     * @return 可用 Worker 列表，不为 null
     */
    List<WorkerInfo> getAvailableWorkers(String appName, String handlerName);

    /**
     * 根据地址获取 Worker 信息
     *
     * @param address Worker 地址
     * @return Worker 信息
     */
    Optional<WorkerInfo> getWorker(String address);

    /**
     * 获取指定应用的所有 Worker（含离线）
     *
     * @param appName 应用名
     * @return Worker 列表
     */
    List<WorkerInfo> getAllWorkers(String appName);
}
