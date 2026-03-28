package com.zschedule.common.model;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Worker 节点信息
 *
 * @author zschedule
 * @since 1.0.0
 */
public class WorkerInfo {

    /**
     * Worker 所属应用名
     */
    private String appName;

    /**
     * Worker 地址（ip:port）
     */
    private String address;

    /**
     * 该 Worker 注册的处理器名称列表
     */
    private List<String> handlerNames;

    /**
     * CPU 使用率（0.0~1.0）
     */
    private double cpuUsage;

    /**
     * 内存使用率（0.0~1.0）
     */
    private double memoryUsage;

    /**
     * 当前正在执行的任务数
     */
    private int runningTaskCount;

    /**
     * 任务队列中等待的任务数
     */
    private int queuedTaskCount;

    /**
     * Worker 状态：1=在线, 2=疑似离线, 3=离线
     */
    private int status;

    /**
     * 最近一次心跳时间
     */
    private LocalDateTime lastHeartbeatTime;

    /**
     * Worker 版本号
     */
    private String version;

    /**
     * 注册时间
     */
    private LocalDateTime registerTime;

    public WorkerInfo() {
    }

    /**
     * 计算综合负载分（越低越空闲，用于 LEAST_LOAD 路由策略）
     *
     * @return 负载分 [0, 3.0]
     */
    public double loadScore() {
        return cpuUsage + memoryUsage + (runningTaskCount > 0 ? Math.min(runningTaskCount / 10.0, 1.0) : 0);
    }

    /**
     * 是否在线
     *
     * @return true 表示在线
     */
    public boolean isOnline() {
        return status == 1;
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

    public List<String> getHandlerNames() {
        return handlerNames;
    }

    public void setHandlerNames(List<String> handlerNames) {
        this.handlerNames = handlerNames;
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

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public LocalDateTime getLastHeartbeatTime() {
        return lastHeartbeatTime;
    }

    public void setLastHeartbeatTime(LocalDateTime lastHeartbeatTime) {
        this.lastHeartbeatTime = lastHeartbeatTime;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public LocalDateTime getRegisterTime() {
        return registerTime;
    }

    public void setRegisterTime(LocalDateTime registerTime) {
        this.registerTime = registerTime;
    }

    @Override
    public String toString() {
        return "WorkerInfo{appName='" + appName + "', address='" + address
                + "', status=" + status + ", loadScore=" + String.format("%.2f", loadScore()) + "}";
    }
}
