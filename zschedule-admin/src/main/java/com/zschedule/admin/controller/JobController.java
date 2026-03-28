package com.zschedule.admin.controller;

import com.zschedule.common.model.ApiResponse;
import com.zschedule.common.model.JobInfo;
import com.zschedule.common.model.PageResult;
import com.zschedule.store.api.JobQuery;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 任务管理 REST API
 *
 * @author zschedule
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/jobs")
public class JobController {

    /**
     * 创建任务
     *
     * @param jobInfo 任务信息
     * @return 创建后的任务（含 jobId）
     */
    @PostMapping
    public ApiResponse<JobInfo> createJob(@RequestBody JobInfo jobInfo) {
        // TODO: 注入 JobService 并实现
        throw new UnsupportedOperationException("待实现");
    }

    /**
     * 更新任务
     *
     * @param jobId   任务ID
     * @param jobInfo 更新内容
     * @return 更新后的任务
     */
    @PutMapping("/{jobId}")
    public ApiResponse<JobInfo> updateJob(@PathVariable long jobId, @RequestBody JobInfo jobInfo) {
        throw new UnsupportedOperationException("待实现");
    }

    /**
     * 删除任务
     *
     * @param jobId 任务ID
     * @return 操作结果
     */
    @DeleteMapping("/{jobId}")
    public ApiResponse<Void> deleteJob(@PathVariable long jobId) {
        throw new UnsupportedOperationException("待实现");
    }

    /**
     * 获取任务详情
     *
     * @param jobId 任务ID
     * @return 任务详情
     */
    @GetMapping("/{jobId}")
    public ApiResponse<JobInfo> getJob(@PathVariable long jobId) {
        throw new UnsupportedOperationException("待实现");
    }

    /**
     * 分页查询任务
     *
     * @param appName     应用名（可选）
     * @param jobName     任务名（模糊匹配，可选）
     * @param handlerName 处理器名（可选）
     * @param status      状态码（可选）
     * @param page        页码，默认 1
     * @param size        每页条数，默认 20
     * @return 分页任务列表
     */
    @GetMapping
    public ApiResponse<PageResult<JobInfo>> listJobs(
            @RequestParam(required = false) String appName,
            @RequestParam(required = false) String jobName,
            @RequestParam(required = false) String handlerName,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        throw new UnsupportedOperationException("待实现");
    }

    /**
     * 手动触发任务
     *
     * @param jobId    任务ID
     * @param jobParam 自定义参数（可选，不传使用任务默认参数）
     * @return 操作结果
     */
    @PostMapping("/{jobId}/trigger")
    public ApiResponse<Void> triggerJob(
            @PathVariable long jobId,
            @RequestParam(required = false) String jobParam) {
        throw new UnsupportedOperationException("待实现");
    }

    /**
     * 暂停任务
     *
     * @param jobId 任务ID
     * @return 操作结果
     */
    @PostMapping("/{jobId}/pause")
    public ApiResponse<Void> pauseJob(@PathVariable long jobId) {
        throw new UnsupportedOperationException("待实现");
    }

    /**
     * 恢复任务
     *
     * @param jobId 任务ID
     * @return 操作结果
     */
    @PostMapping("/{jobId}/resume")
    public ApiResponse<Void> resumeJob(@PathVariable long jobId) {
        throw new UnsupportedOperationException("待实现");
    }
}
