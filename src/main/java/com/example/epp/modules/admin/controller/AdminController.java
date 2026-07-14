package com.example.epp.modules.admin.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.epp.common.result.Result;
import com.example.epp.modules.admin.dto.AdminLoginDTO;
import com.example.epp.modules.admin.entity.SysAdmin;
import com.example.epp.modules.admin.service.AdminService;
import com.example.epp.modules.admin.vo.AdminInfoVO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/admin/auth")
public class AdminController {

    @Autowired
    private AdminService adminService;

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@Validated @RequestBody AdminLoginDTO loginDTO) {
        try {
            String token = adminService.login(loginDTO.getUsername(), loginDTO.getPassword());
            SysAdmin admin = adminService.getAdminInfo(adminService.getAdminIdByToken(token));

            Map<String, Object> result = new HashMap<>();
            result.put("token", token);
            result.put("adminId", admin.getAdminId());
            result.put("username", admin.getUsername());
            result.put("nickname", admin.getNickname());
            result.put("avatarUrl", admin.getAvatarUrl());
            result.put("role", admin.getRole());

            return Result.success(result);
        } catch (Exception e) {
            return Result.error(401, e.getMessage());
        }
    }

    /**
     * 获取管理员信息
     */
    @GetMapping("/info")
    public Result<SysAdmin> getAdminInfo(@RequestHeader("Authorization") String token) {
        try {
            // 从 Token 中解析管理员 ID
            Long adminId = adminService.getAdminIdByToken(token.replace("Bearer ", ""));
            SysAdmin admin = adminService.getAdminInfo(adminId);
            return Result.success(admin);
        } catch (Exception e) {
            return Result.error(401, "未登录或 Token 已过期");
        }
    }

    /**
     * 管理员登出
     */
    @PostMapping("/logout")
    public Result<Void> logout(@RequestHeader("Authorization") String token) {
        try {
            Long adminId = adminService.getAdminIdByToken(token.replace("Bearer ", ""));
            adminService.logout(adminId);
            return Result.success();
        } catch (Exception e) {
            return Result.error(500, "登出失败");
        }
    }
}

