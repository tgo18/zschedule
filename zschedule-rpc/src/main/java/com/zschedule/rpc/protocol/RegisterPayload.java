package com.zschedule.rpc.protocol;

import java.util.List;

/**
 * Worker 注册消息载荷
 * <p>
 * Worker 启动时扫描所有 @ZJob 处理器后，向 Server 发送注册请求。
 *
 * @author zschedule
 * @since 1.0.0
 */
public class RegisterPayload {

    /** Worker 所属应用名（需在 Server 中已配置）*/
    private String appName;

    /** Worker 地址（ip:port）*/
    private String address;

    /** 本 Worker 注册的所有处理器名称 */
    private List<String> handlerNames;

    /** Worker 版本 */
    private String version;

    public RegisterPayload() {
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

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }
}
