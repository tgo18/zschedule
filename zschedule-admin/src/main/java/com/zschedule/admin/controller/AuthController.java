package com.zschedule.admin.controller;

import com.zschedule.common.model.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 认证 REST API
 *
 * @author zschedule
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    /**
     * 登录
     *
     * @param credentials 包含 username 和 password 的 Map
     * @return 包含 JWT token 和用户信息的响应
     */
    @PostMapping("/login")
    public ApiResponse<Map<String, Object>> login(@RequestBody Map<String, String> credentials) {
        throw new UnsupportedOperationException("待实现");
    }

    /**
     * 获取当前登录用户信息
     *
     * @return 用户信息
     */
    @GetMapping("/me")
    public ApiResponse<Map<String, Object>> getCurrentUser() {
        throw new UnsupportedOperationException("待实现");
    }
}
