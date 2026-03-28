package com.zschedule.admin.controller;

import com.zschedule.common.model.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 仪表盘 REST API
 *
 * @author zschedule
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/dashboard")
public class DashboardController {

    /**
     * 获取仪表盘汇总数据
     * <p>
     * 返回字段：
     * <ul>
     *   <li>totalJobs: 任务总数</li>
     *   <li>runningJobs: 运行中任务数</li>
     *   <li>onlineWorkers: 在线 Worker 数</li>
     *   <li>todaySuccessCount: 今日执行成功次数</li>
     *   <li>todayFailCount: 今日执行失败次数</li>
     *   <li>successRate: 今日成功率（0.0~1.0）</li>
     * </ul>
     *
     * @return 汇总指标
     */
    @GetMapping("/summary")
    public ApiResponse<Map<String, Object>> getSummary() {
        throw new UnsupportedOperationException("待实现");
    }

    /**
     * 获取近 24 小时执行趋势数据（按小时分桶）
     *
     * @return 每小时 {success, fail, total} 统计
     */
    @GetMapping("/timeline")
    public ApiResponse<Object> getTimeline() {
        throw new UnsupportedOperationException("待实现");
    }

    /**
     * 获取失败次数最多的任务 TOP N
     *
     * @return TOP 10 失败任务列表
     */
    @GetMapping("/top-failures")
    public ApiResponse<Object> getTopFailures() {
        throw new UnsupportedOperationException("待实现");
    }
}
