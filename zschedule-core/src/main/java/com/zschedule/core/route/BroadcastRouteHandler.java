package com.zschedule.core.route;

import com.zschedule.common.model.TriggerContext;
import com.zschedule.common.model.WorkerInfo;

import java.util.List;

/**
 * 广播路由策略
 * <p>
 * 将任务分发到所有在线 Worker，每个 Worker 独立执行一次。
 * 适合需要在所有节点执行的任务（如清理本地缓存、更新本地配置）。
 *
 * @author zschedule
 * @since 1.0.0
 */
public class BroadcastRouteHandler implements RouteStrategyHandler {

    @Override
    public List<WorkerInfo> route(List<WorkerInfo> candidates, TriggerContext triggerContext) {
        // 返回全部 Worker，由 TaskDispatcher 逐个分发
        return candidates;
    }

    @Override
    public String getStrategyName() {
        return "BROADCAST";
    }
}
