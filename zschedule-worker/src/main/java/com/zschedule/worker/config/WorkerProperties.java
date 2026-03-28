package com.zschedule.worker.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * ZSchedule Worker 配置属性
 *
 * @author zschedule
 * @since 1.0.0
 */
@ConfigurationProperties(prefix = "zschedule.worker")
public class WorkerProperties {

    /** 所属应用名（必填，需在 Server 中已配置）*/
    private String appName;

    /** ZSchedule Server 地址（host:port，多个用逗号分隔）*/
    private String serverAddresses = "localhost:9090";

    /** Worker 对外暴露的 RPC 端口（Worker 作为服务端接收 Server 的分发请求）*/
    private int rpcPort = 9091;

    /** 任务执行线程池大小 */
    private int executorThreads = 32;

    /** 任务执行线程池最大队列深度 */
    private int executorQueueSize = 1000;

    /** 心跳间隔（秒）*/
    private int heartbeatIntervalSeconds = 30;

    /** 连接 Server 失败时的重试间隔（秒）*/
    private int connectRetryIntervalSeconds = 5;

    /** Worker 版本（默认读取 Jar MANIFEST）*/
    private String version = "1.0.0";

    public String getAppName() {
        return appName;
    }

    public void setAppName(String appName) {
        this.appName = appName;
    }

    public String getServerAddresses() {
        return serverAddresses;
    }

    public void setServerAddresses(String serverAddresses) {
        this.serverAddresses = serverAddresses;
    }

    public int getRpcPort() {
        return rpcPort;
    }

    public void setRpcPort(int rpcPort) {
        this.rpcPort = rpcPort;
    }

    public int getExecutorThreads() {
        return executorThreads;
    }

    public void setExecutorThreads(int executorThreads) {
        this.executorThreads = executorThreads;
    }

    public int getExecutorQueueSize() {
        return executorQueueSize;
    }

    public void setExecutorQueueSize(int executorQueueSize) {
        this.executorQueueSize = executorQueueSize;
    }

    public int getHeartbeatIntervalSeconds() {
        return heartbeatIntervalSeconds;
    }

    public void setHeartbeatIntervalSeconds(int heartbeatIntervalSeconds) {
        this.heartbeatIntervalSeconds = heartbeatIntervalSeconds;
    }

    public int getConnectRetryIntervalSeconds() {
        return connectRetryIntervalSeconds;
    }

    public void setConnectRetryIntervalSeconds(int connectRetryIntervalSeconds) {
        this.connectRetryIntervalSeconds = connectRetryIntervalSeconds;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }
}
