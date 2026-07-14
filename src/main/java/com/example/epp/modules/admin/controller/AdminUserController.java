package com.example.epp.modules.admin.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.epp.common.result.Result;
import com.example.epp.modules.user.entity.SysUser;
import com.example.epp.modules.user.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 管理员用户管理 Controller
 */
@RestController
@RequestMapping("/admin/users")
public class AdminUserController {

    @Autowired
    private UserService userService;

    /**
     * ✅ 获取用户列表（分页）
     */
    @GetMapping
    public Result<Page<SysUser>> getUserList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) Integer status) {

        System.out.println("========================================");
        System.out.println("📋 获取用户列表");
        System.out.println("📋 page: " + page + ", size: " + size);
        System.out.println("📋 username: " + username);
        System.out.println("📋 status: " + status);

        Page<SysUser> result = userService.getUserPageForAdmin(page, size, username, status);

        System.out.println("📊 查询结果总数：" + result.getTotal());
        System.out.println("📊 当前页记录数：" + result.getRecords().size());
        System.out.println("========================================");

        return Result.success(result);
    }

    /**
     * ✅ 冻结/解冻用户
     */
    @PutMapping("/{id}/status")
    public Result<Void> updateUserStatus(@PathVariable Long id,
                                         @RequestParam Integer status) {
        System.out.println("========================================");
        System.out.println("🔧 更新用户状态");
        System.out.println("🔧 userId: " + id);
        System.out.println("🔧 status: " + status);

        try {
            userService.updateUserStatus(id, status);
            System.out.println("✅ 更新成功");
            System.out.println("========================================");
            return Result.success();
        } catch (Exception e) {
            System.out.println("❌ 更新失败：" + e.getMessage());
            System.out.println("========================================");
            return Result.error(500, e.getMessage());
        }
    }

    /**
     * ✅ 获取用户统计
     */
    @GetMapping("/stats")
    public Result<Map<String, Object>> getUserStats() {
        System.out.println("📊 获取用户统计");

        Map<String, Object> stats = userService.getUserStats();

        return Result.success(stats);
    }
}

