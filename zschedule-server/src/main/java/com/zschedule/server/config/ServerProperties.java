package com.zschedule.server.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * ZSchedule Server 配置属性
 *
 * @author zschedule
 * @since 1.0.0
 */
@Component
@ConfigurationProperties(prefix = "zschedule.server")
public class ServerProperties {

    /** Netty RPC 服务端口（Worker 连接此端口）*/
    private int rpcPort = 9090;

    /** 节点ID（集群时须唯一，0~31）*/
    private int nodeId = 0;

    /** 数据中心ID（0~31）*/
    private int dataCenterId = 0;

    /** 时间轮预加载窗口（分钟），提前加载多少分钟内的任务 */
    private int preloadWindowMinutes = 5;

    /** 触发器执行线程数 */
    private int triggerThreads = 16;

    /** Worker 心跳超时判定时间（秒），超过此时间无心跳标记为疑似离线 */
    private int heartbeatSuspectSeconds = 60;

    /** Worker 心跳断开判定时间（秒），超过此时间标记为离线 */
    private int heartbeatOfflineSeconds = 90;

    public int getRpcPort() {
        return rpcPort;
    }

    public void setRpcPort(int rpcPort) {
        this.rpcPort = rpcPort;
    }

    public int getNodeId() {
        return nodeId;
    }

    public void setNodeId(int nodeId) {
        this.nodeId = nodeId;
    }

    public int getDataCenterId() {
        return dataCenterId;
    }

    public void setDataCenterId(int dataCenterId) {
        this.dataCenterId = dataCenterId;
    }

    public int getPreloadWindowMinutes() {
        return preloadWindowMinutes;
    }

    public void setPreloadWindowMinutes(int preloadWindowMinutes) {
        this.preloadWindowMinutes = preloadWindowMinutes;
    }

    public int getTriggerThreads() {
        return triggerThreads;
    }

    public void setTriggerThreads(int triggerThreads) {
        this.triggerThreads = triggerThreads;
    }

    public int getHeartbeatSuspectSeconds() {
        return heartbeatSuspectSeconds;
    }

    public void setHeartbeatSuspectSeconds(int heartbeatSuspectSeconds) {
        this.heartbeatSuspectSeconds = heartbeatSuspectSeconds;
    }

    public int getHeartbeatOfflineSeconds() {
        return heartbeatOfflineSeconds;
    }

    public void setHeartbeatOfflineSeconds(int heartbeatOfflineSeconds) {
        this.heartbeatOfflineSeconds = heartbeatOfflineSeconds;
    }
}
