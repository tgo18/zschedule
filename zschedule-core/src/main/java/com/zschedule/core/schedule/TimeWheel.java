package com.zschedule.core.schedule;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.DelayQueue;
import java.util.concurrent.Delayed;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 多层时间轮核心实现
 * <p>
 * 参考 Kafka 时间轮设计：
 * <ul>
 *   <li>每层时间轮有固定数量的槽（bucket），每个槽代表一个时间格</li>
 *   <li>当前层放不下的任务（超出当前轮时间跨度），放入上层时间轮（溢出轮）</li>
 *   <li>时间推进由 {@link DelayQueue} 驱动，避免空转浪费 CPU</li>
 *   <li>O(1) 时间复杂度的插入和触发</li>
 * </ul>
 * <p>
 * 设计细节：
 * <pre>
 *   第 1 层：tickMs=1ms,  wheelSize=512,  覆盖 512ms
 *   第 2 层：tickMs=512ms, wheelSize=512,  覆盖 ~4.4min
 *   第 3 层：tickMs=~4.4min, wheelSize=512, 覆盖 ~37.8h
 * </pre>
 *
 * @author zschedule
 * @since 1.0.0
 */
public class TimeWheel {

    private static final Logger logger = LoggerFactory.getLogger(TimeWheel.class);

    /** 每个时间格的时长（毫秒）*/
    private final long tickMs;

    /** 时间格数量 */
    private final int wheelSize;

    /** 当前时间轮覆盖的总时长（毫秒），等于 tickMs * wheelSize */
    private final long interval;

    /** 当前时间（指向当前格的起始时间，毫秒）*/
    private final AtomicLong currentTime;

    /** 时间槽数组，每个槽是一个双向链表 */
    private final TimerTaskList[] buckets;

    /** 共享的 DelayQueue，驱动时间推进 */
    private final DelayQueue<TimerTaskList> delayQueue;

    /** 任务总数计数器（跨层共享）*/
    private final AtomicInteger taskCounter;

    /** 溢出轮（上层时间轮），懒初始化 */
    private volatile TimeWheel overflowWheel;

    /**
     * 创建时间轮
     *
     * @param tickMs      每格时长（毫秒）
     * @param wheelSize   格数
     * @param startMs     当前时间（毫秒时间戳）
     * @param taskCounter 跨层共享任务计数器
     * @param delayQueue  跨层共享延迟队列
     */
    public TimeWheel(long tickMs, int wheelSize, long startMs,
                     AtomicInteger taskCounter, DelayQueue<TimerTaskList> delayQueue) {
        this.tickMs = tickMs;
        this.wheelSize = wheelSize;
        this.interval = tickMs * wheelSize;
        this.currentTime = new AtomicLong(startMs - (startMs % tickMs));
        this.taskCounter = taskCounter;
        this.delayQueue = delayQueue;
        this.buckets = new TimerTaskList[wheelSize];
        for (int i = 0; i < wheelSize; i++) {
            buckets[i] = new TimerTaskList(taskCounter);
        }
    }

    /**
     * 向时间轮添加一个任务。
     * <p>
     * 若任务已过期（触发时间 <= 当前时间），返回 false，由调用方立即执行。
     * 若超出当前层覆盖范围，递交给溢出轮处理。
     *
     * @param timerTask 定时任务
     * @return true 表示成功添加；false 表示任务已到期，需立即执行
     */
    public boolean addTask(TimerTask timerTask) {
        long expiration = timerTask.getTriggerTimeMs();
        long now = currentTime.get();

        if (timerTask.isCancelled() || expiration < now + tickMs) {
            // 已过期或在当前格内，立即执行
            return false;
        }

        if (expiration < now + interval) {
            // 在当前层范围内，放入对应槽
            long virtualId = expiration / tickMs;
            int bucketIndex = (int) (virtualId % wheelSize);
            TimerTaskList bucket = buckets[bucketIndex];
            bucket.add(timerTask);

            // 设置该槽的到期时间并加入 DelayQueue（若该槽还没入队）
            if (bucket.setExpiration(virtualId * tickMs)) {
                delayQueue.offer(bucket);
            }
            return true;
        }

        // 超出当前层范围，放入溢出轮
        TimeWheel overflow = getOrCreateOverflowWheel();
        return overflow.addTask(timerTask);
    }

    /**
     * 推进时间轮指针到指定时间。
     * <p>
     * 将溢出轮中已进入当前层范围的任务重新插入（降级）。
     *
     * @param timeMs 推进到的目标时间（毫秒）
     */
    public void advanceClock(long timeMs) {
        long current = currentTime.get();
        if (timeMs >= current + tickMs) {
            // 更新当前时间到最近格
            long newTime = timeMs - (timeMs % tickMs);
            currentTime.set(newTime);

            // 同步推进溢出轮
            TimeWheel overflow = overflowWheel;
            if (overflow != null) {
                overflow.advanceClock(newTime);
            }
        }
    }

    /**
     * 获取或创建溢出轮（懒初始化，double-check）
     */
    private TimeWheel getOrCreateOverflowWheel() {
        if (overflowWheel == null) {
            synchronized (this) {
                if (overflowWheel == null) {
                    overflowWheel = new TimeWheel(interval, wheelSize, currentTime.get(),
                            taskCounter, delayQueue);
                }
            }
        }
        return overflowWheel;
    }

    public long getTickMs() {
        return tickMs;
    }

    public long getCurrentTime() {
        return currentTime.get();
    }

    /**
     * 带过期时间的时间槽，实现 {@link Delayed} 接口以放入 DelayQueue
     */
    public static class TimerTaskList implements Delayed {

        /** 哨兵节点（头节点，不存储实际任务）*/
        private final TimerTaskEntry root;

        /** 该槽的过期时间（毫秒）*/
        private final AtomicLong expiration = new AtomicLong(-1L);

        /** 跨层共享任务计数 */
        private final AtomicInteger taskCounter;

        public TimerTaskList(AtomicInteger taskCounter) {
            this.taskCounter = taskCounter;
            this.root = new TimerTaskEntry(null, -1L);
            this.root.next = root;
            this.root.prev = root;
        }

        /**
         * 设置过期时间。若与原值不同，返回 true（需重新入队）。
         */
        public boolean setExpiration(long expirationMs) {
            return expiration.getAndSet(expirationMs) != expirationMs;
        }

        public long getExpiration() {
            return expiration.get();
        }

        /**
         * 添加任务到槽尾
         */
        public synchronized void add(TimerTask task) {
            TimerTaskEntry entry = new TimerTaskEntry(task, task.getTriggerTimeMs());
            task.timerTaskEntry = entry;
            entry.list = this;

            // 插入到 root 前（即尾部）
            TimerTaskEntry tail = root.prev;
            entry.next = root;
            entry.prev = tail;
            tail.next = entry;
            root.prev = entry;
            taskCounter.incrementAndGet();
        }

        /**
         * 移除一个任务条目
         */
        public synchronized void remove(TimerTaskEntry entry) {
            if (entry.list == this) {
                entry.next.prev = entry.prev;
                entry.prev.next = entry.next;
                entry.next = null;
                entry.prev = null;
                entry.list = null;
                taskCounter.decrementAndGet();
            }
        }

        /**
         * 遍历并清空所有任务，对每个任务执行指定操作（用于降级到更低层或立即执行）
         *
         * @param f 对每个 TimerTask 执行的操作
         */
        public synchronized void flush(java.util.function.Consumer<TimerTask> f) {
            TimerTaskEntry entry = root.next;
            while (entry != root) {
                remove(entry);
                if (entry.task != null) {
                    f.accept(entry.task);
                }
                entry = root.next;
            }
            expiration.set(-1L);
        }

        @Override
        public long getDelay(TimeUnit unit) {
            long delayMs = Math.max(expiration.get() - System.currentTimeMillis(), 0);
            return unit.convert(delayMs, TimeUnit.MILLISECONDS);
        }

        @Override
        public int compareTo(Delayed other) {
            if (other instanceof TimerTaskList otherList) {
                return Long.compare(expiration.get(), otherList.expiration.get());
            }
            return 0;
        }
    }

    /**
     * 时间槽中的任务条目（双向链表节点）
     */
    static class TimerTaskEntry {
        final TimerTask task;
        final long expirationMs;
        volatile TimerTaskList list;
        TimerTaskEntry next;
        TimerTaskEntry prev;

        TimerTaskEntry(TimerTask task, long expirationMs) {
            this.task = task;
            this.expirationMs = expirationMs;
        }
    }
}
