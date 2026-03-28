package com.zschedule.server.cluster;

import com.zschedule.common.constant.ZScheduleConstants;
import com.zschedule.store.api.LockRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * 基于数据库行锁的 Leader 选举器
 * <p>
 * 工作原理：
 * <ol>
 *   <li>每个 Server 节点定时尝试更新 z_distributed_lock 表中的 Leader 锁</li>
 *   <li>UPDATE 语句使用乐观条件（owner=当前节点 OR 锁已过期），原子操作无需 SELECT FOR UPDATE</li>
 *   <li>成为 Leader 后，每 {@value ZScheduleConstants#LOCK_LEADER_RENEW_INTERVAL_SECONDS} 秒续期一次</li>
 *   <li>Leader 宕机后，锁 TTL 过期，其他节点竞争成为新 Leader</li>
 * </ol>
 *
 * @author zschedule
 * @since 1.0.0
 */
@Component
public class LeaderElector implements InitializingBean, DisposableBean {

    private static final Logger logger = LoggerFactory.getLogger(LeaderElector.class);

    private final LockRepository lockRepository;
    private final String nodeId;

    private final AtomicBoolean isLeader = new AtomicBoolean(false);
    private final List<LeaderChangeListener> listeners = new CopyOnWriteArrayList<>();
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread t = new Thread(r, "zs-leader-elector");
        t.setDaemon(true);
        return t;
    });

    public LeaderElector(LockRepository lockRepository, String nodeId) {
        this.lockRepository = lockRepository;
        this.nodeId = nodeId;
    }

    @Override
    public void afterPropertiesSet() {
        // 每隔 LOCK_LEADER_RENEW_INTERVAL_SECONDS 秒尝试获取或续期 Leader 锁
        scheduler.scheduleWithFixedDelay(
                this::tryElect,
                0,
                ZScheduleConstants.LOCK_LEADER_RENEW_INTERVAL_SECONDS,
                TimeUnit.SECONDS
        );
        logger.info("[LeaderElector] 启动，节点ID={}", nodeId);
    }

    @Override
    public void destroy() {
        scheduler.shutdownNow();
        if (isLeader.get()) {
            lockRepository.releaseLock(ZScheduleConstants.LOCK_SCHEDULER_LEADER, nodeId);
            logger.info("[LeaderElector] 释放 Leader 锁，节点ID={}", nodeId);
        }
    }

    /**
     * 当前节点是否为 Leader
     *
     * @return true 表示当前节点是 Leader
     */
    public boolean isLeader() {
        return isLeader.get();
    }

    /**
     * 添加 Leader 变更监听器
     *
     * @param listener 监听器
     */
    public void addListener(LeaderChangeListener listener) {
        listeners.add(listener);
    }

    private void tryElect() {
        try {
            Duration ttl = Duration.ofSeconds(ZScheduleConstants.LOCK_LEADER_TTL_SECONDS);
            boolean acquired = isLeader.get()
                    ? lockRepository.renewLock(ZScheduleConstants.LOCK_SCHEDULER_LEADER, nodeId, ttl)
                    : lockRepository.tryLock(ZScheduleConstants.LOCK_SCHEDULER_LEADER, nodeId, ttl);

            if (acquired && !isLeader.get()) {
                isLeader.set(true);
                logger.info("[LeaderElector] 当前节点成为 Leader，节点ID={}", nodeId);
                notifyListeners(true);
            } else if (!acquired && isLeader.get()) {
                isLeader.set(false);
                logger.warn("[LeaderElector] 当前节点失去 Leader，节点ID={}", nodeId);
                notifyListeners(false);
            }
        } catch (Exception e) {
            logger.error("[LeaderElector] 选举异常，节点ID={}", nodeId, e);
        }
    }

    private void notifyListeners(boolean becameLeader) {
        for (LeaderChangeListener listener : listeners) {
            try {
                if (becameLeader) {
                    listener.onBecomeLeader(nodeId);
                } else {
                    listener.onLostLeadership(nodeId);
                }
            } catch (Exception e) {
                logger.error("[LeaderElector] 监听器回调异常", e);
            }
        }
    }
}
