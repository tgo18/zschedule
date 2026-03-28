package com.zschedule.core.schedule;

import com.zschedule.common.model.TriggerContext;

/**
 * 时间轮触发回调接口
 * <p>
 * 当时间轮到达某个任务的触发时间时，调用此回调将 TriggerContext 传递给调度分发层。
 *
 * @author zschedule
 * @since 1.0.0
 */
@FunctionalInterface
public interface TriggerCallback {

    /**
     * 处理任务触发事件
     *
     * @param triggerContext 触发上下文
     */
    void onTrigger(TriggerContext triggerContext);
}
