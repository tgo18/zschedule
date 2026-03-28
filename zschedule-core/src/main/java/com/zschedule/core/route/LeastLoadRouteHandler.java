package com.zschedule.core.route;

import com.zschedule.common.model.TriggerContext;
import com.zschedule.common.model.WorkerInfo;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * 最低负载路由策略（默认推荐策略）
 * <p>
 * 根据 Worker 上报的实时心跳数据（CPU、内存、运行中任务数）计算综合负载分，
 * 优先选择负载最低的 Worker，相比轮询更能有效避免热点。
 *
 * @author zschedule
 * @since 1.0.0
 */
public class LeastLoadRouteHandler implements RouteStrategyHandler {

    @Override
    public List<WorkerInfo> route(List<WorkerInfo> candidates, TriggerContext triggerContext) {
        WorkerInfo target = candidates.stream()
                .min(Comparator.comparingDouble(WorkerInfo::loadScore))
                .orElse(candidates.get(0));
        return Collections.singletonList(target);
    }

    @Override
    public String getStrategyName() {
        return "LEAST_LOAD";
    }
}
