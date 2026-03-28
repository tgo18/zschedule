package com.zschedule.rpc.protocol;

import java.util.List;

/**
 * 心跳消息载荷
 * <p>
 * Worker 每隔 30 秒向 Server 发送心跳，携带实时负载指标。
 * Server 根据这些指标更新 Worker 状态，用于最低负载路由决策。
 *
 * @author zschedule
 * @since 1.0.0
 */
public class HeartbeatPayload {

    /** Worker 所属应用名 */
    private String appName;

    /** Worker 地址（ip:port）*/
    private String address;

    /** CPU 使用率（0.0~1.0）*/
    private double cpuUsage;

    /** 内存使用率（0.0~1.0）*/
    private double memoryUsage;

    /** 当前正在运行的任务数 */
    private int runningTaskCount;

    /** 任务队列积压数 */
    private int queuedTaskCount;

    /** Worker 版本 */
    private String version;

    /** 上报时间戳（毫秒）*/
    private long timestamp;

    public HeartbeatPayload() {
    }

    public String getAppName() {
        return appName;
    }

    public void setAppName(String appName) {
        this.appName = appName;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public double getCpuUsage() {
        return cpuUsage;
    }

    public void setCpuUsage(double cpuUsage) {
        this.cpuUsage = cpuUsage;
    }

    public double getMemoryUsage() {
        return memoryUsage;
    }

    public void setMemoryUsage(double memoryUsage) {
        this.memoryUsage = memoryUsage;
    }

    public int getRunningTaskCount() {
        return runningTaskCount;
    }

    public void setRunningTaskCount(int runningTaskCount) {
        this.runningTaskCount = runningTaskCount;
    }

    public int getQueuedTaskCount() {
        return queuedTaskCount;
    }

    public void setQueuedTaskCount(int queuedTaskCount) {
        this.queuedTaskCount = queuedTaskCount;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
}
