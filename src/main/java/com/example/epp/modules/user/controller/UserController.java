package com.example.epp.modules.user.controller;

import com.example.epp.common.result.Result;
import com.example.epp.modules.user.dto.LoginDTO;
import com.example.epp.modules.user.entity.SysUser;
import com.example.epp.modules.user.service.UserService;
import com.example.epp.modules.user.vo.UserInfoVO;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;

    /**
     * ✅ 用户登录
     */
    @PostMapping("/auth/login")
    public Result<Map<String, Object>> login(@Validated @RequestBody LoginDTO loginDTO) {
        try {
            String token = userService.login(loginDTO);
            Long userId = userService.getUserIdByToken(token);
            UserInfoVO user = userService.getUserInfo(userId);

            Map<String, Object> result = new HashMap<>();
            result.put("token", token);
            result.put("userId", user.getUserId());
            result.put("username", user.getUsername());
            result.put("nickname", user.getNickname());
            result.put("avatarUrl", user.getAvatarUrl());
            result.put("userLevel", user.getUserLevel());

            return Result.success(result);
        } catch (Exception e) {
            return Result.error(401, e.getMessage());
        }
    }

    /**
     * ✅ 获取当前用户信息（新增 - 解决 404 关键）
     */
    @GetMapping("/info")
    public Result<UserInfoVO> getUserInfo(@AuthenticationPrincipal Long userId) {
        System.out.println("========================================");
        System.out.println("🔍 获取用户信息，userId: " + userId);

        Long finalUserId = userId != null ? userId : 1L;
        UserInfoVO userInfo = userService.getUserInfo(finalUserId);

        System.out.println("✅ 用户信息：" + userInfo.getUsername());
        System.out.println("========================================");

        return Result.success(userInfo);
    }

    /**
     * ✅ 获取用户统计信息（新增 - 解决 404 关键）
     */
    @GetMapping("/stats")
    public Result<Map<String, Object>> getUserStats(@AuthenticationPrincipal Long userId) {
        System.out.println("========================================");
        System.out.println("📊 获取用户统计，userId: " + userId);

        Long finalUserId = userId != null ? userId : 1L;
        Map<String, Object> stats = userService.getUserStats(finalUserId);

        System.out.println("📊 统计数据：" + stats);
        System.out.println("========================================");

        return Result.success(stats);
    }

    /**
     * ✅ 更新用户资料
     */
    @PutMapping("/profile")
    public Result<Void> updateProfile(@AuthenticationPrincipal Long userId,
                                      @RequestBody SysUser user) {
        System.out.println("========================================");
        System.out.println("📝 更新用户资料，userId: " + userId);

        Long finalUserId = userId != null ? userId : 1L;
        userService.updateProfile(finalUserId, user);

        System.out.println("✅ 更新成功");
        System.out.println("========================================");

        return Result.success();
    }

    /**
     * ✅ 用户注册
     */
    @PostMapping("/auth/register")
    public Result<Void> register(@Valid @RequestBody SysUser user) {
        userService.register(user);
        return Result.success();
    }
}

