package com.zschedule.admin.controller;

import com.zschedule.common.model.ApiResponse;
import com.zschedule.common.model.WorkerInfo;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Worker 管理 REST API
 *
 * @author zschedule
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/workers")
public class WorkerController {

    /**
     * 查询 Worker 列表
     *
     * @param appName 应用名（可选，不传查询所有）
     * @return Worker 列表
     */
    @GetMapping
    public ApiResponse<List<WorkerInfo>> listWorkers(
            @RequestParam(required = false) String appName) {
        throw new UnsupportedOperationException("待实现");
    }

    /**
     * 获取 Worker 详情
     *
     * @param address Worker 地址（url encoded ip:port）
     * @return Worker 详情
     */
    @GetMapping("/{address}")
    public ApiResponse<WorkerInfo> getWorker(@PathVariable String address) {
        throw new UnsupportedOperationException("待实现");
    }

    /**
     * 禁用 Worker（排空后不接受新任务）
     *
     * @param address Worker 地址
     * @return 操作结果
     */
    @PostMapping("/{address}/disable")
    public ApiResponse<Void> disableWorker(@PathVariable String address) {
        throw new UnsupportedOperationException("待实现");
    }
}
