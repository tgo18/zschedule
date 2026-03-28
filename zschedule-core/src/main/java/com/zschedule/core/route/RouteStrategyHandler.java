package com.zschedule.core.route;

import com.zschedule.common.model.TriggerContext;
import com.zschedule.common.model.WorkerInfo;

import java.util.List;

/**
 * 路由策略处理器接口
 * <p>
 * 根据不同的路由策略，从候选 Worker 列表中选出目标 Worker。
 *
 * @author zschedule
 * @since 1.0.0
 */
public interface RouteStrategyHandler {

    /**
     * 从候选 Worker 中选择执行目标
     *
     * @param candidates     在线且支持该处理器的 Worker 列表（非空）
     * @param triggerContext 当前触发上下文（包含任务参数、分片信息等）
     * @return 选中的 Worker 列表（广播策略返回多个，其他策略返回单个）
     */
    List<WorkerInfo> route(List<WorkerInfo> candidates, TriggerContext triggerContext);

    /**
     * 获取策略标识
     *
     * @return 策略名称，对应 {@link com.zschedule.common.enums.RouteStrategy} 枚举名
     */
    String getStrategyName();
}
