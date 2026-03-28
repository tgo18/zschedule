package com.zschedule.server.dispatch;

import com.zschedule.common.model.TriggerContext;

/**
 * 任务分发器接口
 * <p>
 * 负责将时间轮触发的任务路由到合适的 Worker 并发送执行请求。
 * 分发流程：
 * <ol>
 *   <li>从 WorkerManager 获取该任务应用的在线 Worker 列表</li>
 *   <li>使用 RouteStrategyHandler 选出目标 Worker</li>
 *   <li>通过 RPC Client 发送 TASK_DISPATCH_REQ</li>
 *   <li>记录执行日志为 DISPATCHING 状态</li>
 *   <li>若分发失败，根据路由策略尝试故障转移或记录 DISPATCH_FAILED</li>
 * </ol>
 *
 * @author zschedule
 * @since 1.0.0
 */
public interface TaskDispatcher {

    /**
     * 分发任务
     *
     * @param triggerContext 触发上下文
     */
    void dispatch(TriggerContext triggerContext);
}
