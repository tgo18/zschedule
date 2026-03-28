package com.zschedule.core.route;

import com.zschedule.common.model.TriggerContext;
import com.zschedule.common.model.WorkerInfo;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Collections;
import java.util.List;
import java.util.SortedMap;
import java.util.TreeMap;

/**
 * 一致性哈希路由策略
 * <p>
 * 相同的任务参数（jobParam）哈希到相同 Worker，适合有状态任务（如分布式锁、本地缓存）。
 * 使用虚拟节点（每个 Worker 160 个虚拟节点）减少数据倾斜。
 *
 * @author zschedule
 * @since 1.0.0
 */
public class ConsistentHashRouteHandler implements RouteStrategyHandler {

    /** 每个 Worker 虚拟节点数 */
    private static final int VIRTUAL_NODE_COUNT = 160;

    @Override
    public List<WorkerInfo> route(List<WorkerInfo> candidates, TriggerContext triggerContext) {
        // 构建哈希环
        TreeMap<Long, WorkerInfo> hashRing = buildHashRing(candidates);
        if (hashRing.isEmpty()) {
            return Collections.singletonList(candidates.get(0));
        }

        // 用 jobParam 作为哈希 key（为空时用 jobId）
        String hashKey = triggerContext.getJobParam() != null
                ? triggerContext.getJobParam()
                : String.valueOf(triggerContext.getJobId());

        long hash = hash(hashKey);
        // 顺时针找到第一个大于等于 hash 的节点
        SortedMap<Long, WorkerInfo> tailMap = hashRing.tailMap(hash);
        WorkerInfo target = tailMap.isEmpty()
                ? hashRing.firstEntry().getValue()
                : tailMap.get(tailMap.firstKey());

        return Collections.singletonList(target);
    }

    @Override
    public String getStrategyName() {
        return "CONSISTENT_HASH";
    }

    private TreeMap<Long, WorkerInfo> buildHashRing(List<WorkerInfo> candidates) {
        TreeMap<Long, WorkerInfo> ring = new TreeMap<>();
        for (WorkerInfo worker : candidates) {
            for (int i = 0; i < VIRTUAL_NODE_COUNT; i++) {
                long virtualNodeHash = hash(worker.getAddress() + "#" + i);
                ring.put(virtualNodeHash, worker);
            }
        }
        return ring;
    }

    /**
     * MD5 哈希并取前 8 字节转换为 long
     */
    private long hash(String key) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] bytes = md.digest(key.getBytes(StandardCharsets.UTF_8));
            long result = 0;
            for (int i = 0; i < 8; i++) {
                result |= ((long) (bytes[i] & 0xFF)) << (i * 8);
            }
            return result;
        } catch (NoSuchAlgorithmException e) {
            // MD5 在标准 JVM 中必然存在，不会到达此处
            throw new IllegalStateException("MD5 算法不可用", e);
        }
    }
}
