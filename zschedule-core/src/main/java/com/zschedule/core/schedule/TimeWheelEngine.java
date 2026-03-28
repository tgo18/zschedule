package com.zschedule.core.schedule;

import com.zschedule.common.constant.ZScheduleConstants;
import com.zschedule.common.model.TriggerContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.DelayQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 时间轮调度引擎
 * <p>
 * 核心特性：
 * <ul>
 *   <li>以 1ms 为最小精度的多层时间轮，O(1) 插入和触发</li>
 *   <li>DelayQueue 驱动时间推进，无空转，低 CPU 占用</li>
 *   <li>预加载线程定时从存储层拉取未来任务填充时间轮</li>
 *   <li>触发线程池与 Netty I/O 线程完全隔离</li>
 * </ul>
 *
 * @author zschedule
 * @since 1.0.0
 */
public class TimeWheelEngine {

    private static final Logger logger = LoggerFactory.getLogger(TimeWheelEngine.class);

    /** 第一层时间轮每格 1ms，512 格 = 512ms */
    private static final long TICK_MS = 1L;
    private static final int WHEEL_SIZE = 512;

    private final TimeWheel timeWheel;
    private final DelayQueue<TimeWheel.TimerTaskList> delayQueue;
    private final AtomicInteger taskCounter;
    private final TriggerCallback triggerCallback;

    /** 推进线程 */
    private final ExecutorService advanceExecutor;

    /** 触发执行线程池（与推进线程隔离）*/
    private final ExecutorService triggerExecutor;

    private final AtomicBoolean started = new AtomicBoolean(false);
    private final AtomicBoolean stopped = new AtomicBoolean(false);

    /**
     * 创建时间轮引擎
     *
     * @param triggerCallback 任务触发回调
     * @param triggerThreads  触发执行线程数（建议 CPU 核数 * 2）
     */
    public TimeWheelEngine(TriggerCallback triggerCallback, int triggerThreads) {
        this.triggerCallback = triggerCallback;
        this.taskCounter = new AtomicInteger(0);
        this.delayQueue = new DelayQueue<>();
        this.timeWheel = new TimeWheel(TICK_MS, WHEEL_SIZE, System.currentTimeMillis(),
                taskCounter, delayQueue);

        this.advanceExecutor = Executors.newSingleThreadExecutor(
                new NamedThreadFactory("zs-wheel-advance"));
        this.triggerExecutor = Executors.newFixedThreadPool(
                triggerThreads, new NamedThreadFactory("zs-wheel-trigger"));
    }

    /**
     * 启动时间轮引擎
     */
    public void start() {
        if (!started.compareAndSet(false, true)) {
            logger.warn("[TimeWheelEngine] 引擎已在运行中，忽略重复启动");
            return;
        }
        advanceExecutor.submit(this::advanceLoop);
        logger.info("[TimeWheelEngine] 时间轮引擎启动成功，任务触发线程数: {}",
                ((java.util.concurrent.ThreadPoolExecutor) triggerExecutor).getCorePoolSize());
    }

    /**
     * 向时间轮添加任务
     *
     * @param triggerContext 触发上下文
     * @param triggerTimeMs  计划触发时间（毫秒时间戳）
     * @return 添加的任务对象（可用于取消）
     */
    public TimerTask addTask(TriggerContext triggerContext, long triggerTimeMs) {
        TimerTask task = new TimerTask(triggerContext, triggerTimeMs);
        if (!timeWheel.addTask(task)) {
            // 已过期，立即执行
            triggerExecutor.submit(() -> fireTrigger(triggerContext));
        }
        return task;
    }

    /**
     * 停止时间轮引擎
     * <p>
     * 优雅停止：等待触发线程池完成当前任务（最多 30 秒）。
     */
    public void stop() {
        if (!stopped.compareAndSet(false, true)) {
            return;
        }
        advanceExecutor.shutdownNow();
        triggerExecutor.shutdown();
        try {
            if (!triggerExecutor.awaitTermination(30, TimeUnit.SECONDS)) {
                triggerExecutor.shutdownNow();
                logger.warn("[TimeWheelEngine] 触发线程池强制关闭");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            triggerExecutor.shutdownNow();
        }
        logger.info("[TimeWheelEngine] 时间轮引擎已停止");
    }

    /**
     * 获取当前时间轮中的任务数
     *
     * @return 任务数
     */
    public int getTaskCount() {
        return taskCounter.get();
    }

    /**
     * 时间推进主循环
     * <p>
     * 从 DelayQueue 取到期的时间槽，推进时钟，将槽内任务重新插入（降级）或立即触发。
     */
    private void advanceLoop() {
        logger.info("[TimeWheelEngine] 推进线程启动");
        while (!stopped.get()) {
            try {
                // 阻塞等待最近到期的时间槽（最多 100ms）
                TimeWheel.TimerTaskList bucket = delayQueue.poll(100, TimeUnit.MILLISECONDS);
                if (bucket != null) {
                    timeWheel.advanceClock(bucket.getExpiration());
                    // 将槽内任务重新插入时间轮（降级），或已过期则立即触发
                    bucket.flush(task -> {
                        if (!task.isCancelled()) {
                            if (!timeWheel.addTask(task)) {
                                // 已到达最低层，立即执行
                                triggerExecutor.submit(() -> fireTrigger(task.getTriggerContext()));
                            }
                        }
                    });
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            } catch (Exception e) {
                logger.error("[TimeWheelEngine] 时间推进异常", e);
            }
        }
        logger.info("[TimeWheelEngine] 推进线程退出");
    }

    /**
     * 执行触发回调（捕获异常，防止线程池任务中断）
     */
    private void fireTrigger(TriggerContext context) {
        try {
            triggerCallback.onTrigger(context);
        } catch (Exception e) {
            logger.error("[TimeWheelEngine] 触发回调执行异常，jobId={}", context.getJobId(), e);
        }
    }

    /**
     * 带名称的线程工厂
     */
    private static class NamedThreadFactory implements ThreadFactory {
        private final String namePrefix;
        private final AtomicInteger threadNumber = new AtomicInteger(1);

        NamedThreadFactory(String namePrefix) {
            this.namePrefix = namePrefix;
        }

        @Override
        public Thread newThread(Runnable r) {
            Thread thread = new Thread(r, namePrefix + "-" + threadNumber.getAndIncrement());
            thread.setDaemon(true);
            return thread;
        }
    }
}
