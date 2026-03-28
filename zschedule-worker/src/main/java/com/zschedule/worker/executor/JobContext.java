package com.zschedule.worker.executor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 任务执行上下文
 * <p>
 * 由框架在任务执行前注入，提供参数获取、日志记录和进度上报能力。
 * 线程隔离：每次任务执行创建独立的 JobContext 实例，通过 ThreadLocal 注入。
 *
 * @author zschedule
 * @since 1.0.0
 */
public class JobContext {

    private static final Logger logger = LoggerFactory.getLogger(JobContext.class);

    /** 执行日志ID */
    private final long logId;

    /** 任务ID */
    private final long jobId;

    /** 任务参数 */
    private final String jobParam;

    /** 分片索引（0 起始）*/
    private final int shardIndex;

    /** 分片总数 */
    private final int shardTotal;

    /** 当前重试次数 */
    private final int retryAttempt;

    /** 执行日志缓冲（用于批量上报）*/
    private final List<String> logBuffer = new ArrayList<>(64);

    public JobContext(long logId, long jobId, String jobParam,
                     int shardIndex, int shardTotal, int retryAttempt) {
        this.logId = logId;
        this.jobId = jobId;
        this.jobParam = jobParam;
        this.shardIndex = shardIndex;
        this.shardTotal = shardTotal;
        this.retryAttempt = retryAttempt;
    }

    /**
     * 追加一行执行日志（格式：[HH:mm:ss.SSS] message）
     *
     * @param message 日志内容
     * @param args    占位符参数（同 SLF4J 格式）
     */
    public void log(String message, Object... args) {
        String formatted = formatMessage(message, args);
        synchronized (logBuffer) {
            logBuffer.add(formatted);
        }
        // 同时输出到应用日志，方便本地调试
        logger.info("[Job logId={}] {}", logId, formatted);
    }

    /**
     * 获取日志缓冲内容（用于框架层批量上报）
     *
     * @return 不可变日志列表
     */
    public List<String> getLogBuffer() {
        synchronized (logBuffer) {
            return Collections.unmodifiableList(new ArrayList<>(logBuffer));
        }
    }

    public long getLogId() {
        return logId;
    }

    public long getJobId() {
        return jobId;
    }

    public String getJobParam() {
        return jobParam;
    }

    public int getShardIndex() {
        return shardIndex;
    }

    public int getShardTotal() {
        return shardTotal;
    }

    public int getRetryAttempt() {
        return retryAttempt;
    }

    /**
     * 是否分片任务
     *
     * @return true 表示是分片任务
     */
    public boolean isSharding() {
        return shardTotal > 1;
    }

    private String formatMessage(String message, Object[] args) {
        String timestamp = java.time.LocalTime.now()
                .format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss.SSS"));
        String formatted = message;
        if (args != null && args.length > 0) {
            for (Object arg : args) {
                formatted = formatted.replaceFirst("\\{}", arg != null ? arg.toString() : "null");
            }
        }
        return "[" + timestamp + "] " + formatted;
    }
}
