package com.example.epp.modules.admin.controller;

import com.example.epp.common.result.Result;
import com.example.epp.modules.admin.service.AdminDashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 管理员控制台 Controller
 */
@RestController
@RequestMapping("/admin/dashboard")
public class AdminDashboardController {

    @Autowired
    private AdminDashboardService adminDashboardService;

    /**
     * ✅ 获取控制台统计数据
     */
    @GetMapping("/stats")
    public Result<Map<String, Object>> getDashboardStats(@AuthenticationPrincipal Long adminId) {
        System.out.println("📊 管理员获取统计数据，adminId: " + adminId);

        Map<String, Object> stats = adminDashboardService.getDashboardStats();
        System.out.println("📊 统计数据：" + stats);

        return Result.success(stats);
    }

    /**
     * ✅ 获取待审核经验列表
     */
    @GetMapping("/experiences/pending")
    public Result<Map<String, Object>> getPendingExperiences(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {

        System.out.println("📋 获取待审核经验，page: " + page + ", size: " + size);

        Map<String, Object> result = adminDashboardService.getPendingExperiences(page, size);

        return Result.success(result);
    }

    /**
     * ✅ 获取用户增长趋势
     */
    @GetMapping("/user-growth")
    public Result<Map<String, Object>> getUserGrowth(
            @RequestParam(defaultValue = "7") Integer days) {

        System.out.println("📈 获取用户增长趋势，days: " + days);

        Map<String, Object> result = adminDashboardService.getUserGrowth(days);

        return Result.success(result);
    }
}

