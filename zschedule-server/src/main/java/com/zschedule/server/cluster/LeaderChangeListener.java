package com.zschedule.server.cluster;

/**
 * Leader 变更监听器接口
 *
 * @author zschedule
 * @since 1.0.0
 */
public interface LeaderChangeListener {

    /**
     * 当前节点成为 Leader 时调用
     *
     * @param nodeId 当前节点ID
     */
    void onBecomeLeader(String nodeId);

    /**
     * 当前节点失去 Leader 时调用
     *
     * @param nodeId 当前节点ID
     */
    void onLostLeadership(String nodeId);
}
