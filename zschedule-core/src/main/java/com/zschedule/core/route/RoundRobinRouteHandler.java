package com.zschedule.core.route;

import com.zschedule.common.model.TriggerContext;
import com.zschedule.common.model.WorkerInfo;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 轮询路由策略
 * <p>
 * 按顺序依次将任务分配给每个 Worker，保证负载均匀分布。
 *
 * @author zschedule
 * @since 1.0.0
 */
public class RoundRobinRouteHandler implements RouteStrategyHandler {

    private final AtomicInteger counter = new AtomicInteger(0);

    @Override
    public List<WorkerInfo> route(List<WorkerInfo> candidates, TriggerContext triggerContext) {
        int index = Math.abs(counter.getAndIncrement() % candidates.size());
        return Collections.singletonList(candidates.get(index));
    }

    @Override
    public String getStrategyName() {
        return "ROUND_ROBIN";
    }
}
