package com.zschedule.admin.controller;

import com.zschedule.common.model.ApiResponse;
import com.zschedule.common.model.JobExecutionLog;
import com.zschedule.common.model.PageResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 执行日志 REST API
 *
 * @author zschedule
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/logs")
public class LogController {

    /**
     * 分页查询执行日志
     *
     * @param jobId   任务ID（可选）
     * @param status  状态（可选）
     * @param from    开始时间 ISO8601（可选）
     * @param to      结束时间 ISO8601（可选）
     * @param page    页码，默认 1
     * @param size    每页条数，默认 20
     * @return 分页执行日志
     */
    @GetMapping
    public ApiResponse<PageResult<JobExecutionLog>> listLogs(
            @RequestParam(required = false) Long jobId,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String to,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        throw new UnsupportedOperationException("待实现");
    }

    /**
     * 获取执行日志详情（含完整输出内容）
     *
     * @param logId 日志ID
     * @return 日志详情
     */
    @GetMapping("/{logId}")
    public ApiResponse<JobExecutionLog> getLog(@PathVariable long logId) {
        throw new UnsupportedOperationException("待实现");
    }

    /**
     * 获取执行日志输出内容
     *
     * @param logId 日志ID
     * @return 输出内容字符串
     */
    @GetMapping("/{logId}/output")
    public ApiResponse<String> getLogOutput(@PathVariable long logId) {
        throw new UnsupportedOperationException("待实现");
    }

    /**
     * 终止正在运行的任务
     *
     * @param logId 日志ID（对应正在运行的执行实例）
     * @return 操作结果
     */
    @PostMapping("/{logId}/terminate")
    public ApiResponse<Void> terminateTask(@PathVariable long logId) {
        throw new UnsupportedOperationException("待实现");
    }
}
