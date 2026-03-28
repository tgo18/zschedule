package com.zschedule.rpc.protocol;

/**
 * RPC 消息类型枚举
 *
 * @author zschedule
 * @since 1.0.0
 */
public enum MessageType {

    /** Worker -> Server：心跳请求 */
    HEARTBEAT_REQ(0x01),

    /** Server -> Worker：心跳响应 */
    HEARTBEAT_RESP(0x02),

    /** Worker -> Server：注册请求 */
    REGISTER_REQ(0x03),

    /** Server -> Worker：注册响应 */
    REGISTER_RESP(0x04),

    /** Server -> Worker：任务分发请求 */
    TASK_DISPATCH_REQ(0x05),

    /** Worker -> Server：任务分发响应（确认收到）*/
    TASK_DISPATCH_RESP(0x06),

    /** Worker -> Server：任务执行结果上报 */
    TASK_RESULT_REQ(0x07),

    /** Server -> Worker：任务结果确认 */
    TASK_RESULT_RESP(0x08),

    /** Server -> Worker：取消任务请求 */
    TASK_CANCEL_REQ(0x09),

    /** Worker -> Server：执行日志上报 */
    LOG_REPORT(0x0A);

    private final byte code;

    MessageType(int code) {
        this.code = (byte) code;
    }

    public byte getCode() {
        return code;
    }

    /**
     * 根据 code 获取枚举值
     *
     * @param code 消息类型码
     * @return 对应枚举值，未找到抛出异常
     */
    public static MessageType of(byte code) {
        for (MessageType type : values()) {
            if (type.code == code) {
                return type;
            }
        }
        throw new IllegalArgumentException("未知消息类型: 0x" + Integer.toHexString(code & 0xFF));
    }
}
