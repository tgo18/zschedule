package com.zschedule.store.api;

import java.time.Duration;

/**
 * 分布式锁存储接口
 * <p>
 * 用于 Leader 选举和防重复执行。
 * 基于数据库行实现，无需引入 Redis/ZooKeeper。
 *
 * @author zschedule
 * @since 1.0.0
 */
public interface LockRepository {

    /**
     * 尝试获取分布式锁
     * <p>
     * 使用 UPDATE + 乐观锁，原子性操作，无 SELECT ... FOR UPDATE 竞争。
     *
     * @param lockName 锁名称
     * @param owner    锁持有者标识（通常为 serverNodeId）
     * @param ttl      锁的有效期
     * @return true 表示获取成功
     */
    boolean tryLock(String lockName, String owner, Duration ttl);

    /**
     * 续期锁（Leader 定时调用，保持持有状态）
     *
     * @param lockName 锁名称
     * @param owner    锁持有者标识
     * @param ttl      新的有效期
     * @return true 表示续期成功（仍持有锁）
     */
    boolean renewLock(String lockName, String owner, Duration ttl);

    /**
     * 释放锁
     *
     * @param lockName 锁名称
     * @param owner    锁持有者标识（只能释放自己持有的锁）
     * @return true 表示释放成功
     */
    boolean releaseLock(String lockName, String owner);

    /**
     * 查询锁的当前持有者
     *
     * @param lockName 锁名称
     * @return 持有者标识，未被持有返回 null
     */
    String getLockOwner(String lockName);
}
