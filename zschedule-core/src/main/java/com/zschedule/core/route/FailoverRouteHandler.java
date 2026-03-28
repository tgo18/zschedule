package com.zschedule.core.route;

import com.zschedule.common.model.TriggerContext;
import com.zschedule.common.model.WorkerInfo;

import java.util.Collections;
import java.util.List;

/**
 * 故障转移路由策略
 * <p>
 * 按顺序选择第一个可用 Worker；若第一个不可用，则尝试第二个，以此类推。
 * 适合需要高可用但不要求负载均衡的场景。
 * <p>
 * 注意：此策略选出的是第一个 Worker（列表已按优先级排序），
 * 真正的故障转移逻辑在 TaskDispatcher 发送失败时重试下一个。
 *
 * @author zschedule
 * @since 1.0.0
 */
public class FailoverRouteHandler implements RouteStrategyHandler {

    @Override
    public List<WorkerInfo> route(List<WorkerInfo> candidates, TriggerContext triggerContext) {
        // 返回全部候选，TaskDispatcher 按顺序尝试
        return candidates;
    }

    @Override
    public String getStrategyName() {
        return "FAILOVER";
    }
}
