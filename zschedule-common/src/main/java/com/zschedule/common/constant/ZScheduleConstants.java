package com.zschedule.common.constant;

/**
 * ZSchedule 全局常量
 *
 * @author zschedule
 * @since 1.0.0
 */
public final class ZScheduleConstants {

    private ZScheduleConstants() {
        throw new UnsupportedOperationException("常量类不允许实例化");
    }

    // ==================== RPC 协议常量 ====================

    /** RPC 魔术字节 */
    public static final short RPC_MAGIC = (short) 0x5A53; // "ZS"

    /** RPC 协议版本 */
    public static final byte RPC_VERSION = 0x01;

    /** RPC 帧最大长度（4MB）*/
    public static final int RPC_MAX_FRAME_LENGTH = 4 * 1024 * 1024;

    /** RPC 心跳间隔（秒）*/
    public static final int RPC_HEARTBEAT_INTERVAL_SECONDS = 30;

    /** RPC 心跳超时（秒，超过此时间未收到心跳则认为 Worker 疑似离线）*/
    public static final int RPC_HEARTBEAT_TIMEOUT_SECONDS = 90;

    // ==================== Worker 状态 ====================

    /** Worker 状态：在线 */
    public static final int WORKER_STATUS_ONLINE = 1;

    /** Worker 状态：疑似离线（2次心跳未响应）*/
    public static final int WORKER_STATUS_SUSPECT = 2;

    /** Worker 状态：离线（3次心跳未响应）*/
    public static final int WORKER_STATUS_OFFLINE = 3;

    // ==================== 调度常量 ====================

    /** 任务槽位未分配标记 */
    public static final int SLOT_UNASSIGNED = -1;

    /** 默认预加载窗口（分钟），时间轮提前加载多少分钟内的任务 */
    public static final int DEFAULT_PRELOAD_WINDOW_MINUTES = 5;

    /** 时间轮格数（秒级，3600 格 = 1 小时）*/
    public static final int TIME_WHEEL_SECOND_SLOTS = 3600;

    /** 时间轮格数（分钟级，1440 格 = 24 小时）*/
    public static final int TIME_WHEEL_MINUTE_SLOTS = 1440;

    // ==================== 执行日志常量 ====================

    /** 执行结果最大长度（超出截断）*/
    public static final int MAX_RESULT_LENGTH = 2048;

    /** 执行日志内容最大长度（超出截断）*/
    public static final int MAX_LOG_CONTENT_LENGTH = 65535;

    // ==================== API 响应码 ====================

    /** 业务成功码 */
    public static final int API_CODE_SUCCESS = 0;

    /** 参数错误码 */
    public static final int API_CODE_BAD_REQUEST = 400;

    /** 未授权码 */
    public static final int API_CODE_UNAUTHORIZED = 401;

    /** 禁止访问码 */
    public static final int API_CODE_FORBIDDEN = 403;

    /** 资源不存在码 */
    public static final int API_CODE_NOT_FOUND = 404;

    /** 服务器内部错误码 */
    public static final int API_CODE_SERVER_ERROR = 500;

    // ==================== 分布式锁 ====================

    /** 调度器 Leader 锁名 */
    public static final String LOCK_SCHEDULER_LEADER = "zschedule:leader";

    /** 默认 Leader 锁 TTL（秒）*/
    public static final int LOCK_LEADER_TTL_SECONDS = 30;

    /** Leader 续期间隔（秒）*/
    public static final int LOCK_LEADER_RENEW_INTERVAL_SECONDS = 10;
}
