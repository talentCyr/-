package com.example.epp.modules.admin.controller;

import com.example.epp.common.result.PageResult;
import com.example.epp.common.result.Result;
import com.example.epp.modules.experience.entity.BizExperience;
import com.example.epp.modules.experience.service.ExperienceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 管理员经验审核 Controller
 */
@RestController
@RequestMapping("/admin/experiences")
public class AdminExperienceController {

    @Autowired
    private ExperienceService experienceService;

    /**
     * ✅ 获取经验审核列表（分页）
     */
    @GetMapping
    public Result<PageResult<BizExperience>> getExperienceList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String status) {

        System.out.println("========================================");
        System.out.println("📋 获取经验审核列表");
        System.out.println("📋 page: " + page + ", size: " + size);
        System.out.println("📋 status: " + (status != null ? status : "全部"));

        PageResult<BizExperience> result = experienceService.getExperiencePageForAdmin(page, size, status);

        System.out.println("📊 查询结果总数：" + result.getTotal());
        System.out.println("📊 当前页记录数：" + result.getRecords().size());
        System.out.println("========================================");

        return Result.success(result);
    }

    /**
     * ✅ 审核经验（修复：确保参数正确接收）
     */
    @PostMapping("/{id}/audit")
    public Result<Void> auditExperience(
            @PathVariable("id") Long id,
            @RequestParam("status") String status,  // ✅ 必须参数
            @RequestParam(value = "reason", required = false, defaultValue = "") String reason,
            @AuthenticationPrincipal Long adminId) {

        System.out.println("========================================");
        System.out.println("🔍 审核经验");
        System.out.println("🔍 experienceId: " + id);
        System.out.println("🔍 status: " + status);
        System.out.println("🔍 status 是否为空：" + (status == null || status.isEmpty()));
        System.out.println("🔍 reason: " + reason);
        System.out.println("🔍 adminId: " + adminId);

        // ✅ 验证参数
        if (status == null || status.isEmpty()) {
            System.out.println("❌ status 参数为空");
            return Result.error(400, "status 参数不能为空");
        }

        try {
            // ✅ 将 status 转换为 action（approve/reject）
            String action = "approved".equals(status) ? "approve" : "reject";
            System.out.println("🔄 action: " + action);

            experienceService.auditExperience(id, action, reason, adminId);

            System.out.println("✅ 审核成功");
            System.out.println("========================================");
            return Result.success();
        } catch (Exception e) {
            System.out.println("❌ 审核失败：" + e.getMessage());
            e.printStackTrace();
            System.out.println("========================================");
            return Result.error(500, e.getMessage());
        }
    }


    /**
     * ✅ 获取审核统计
     */
    @GetMapping("/stats")
    public Result<Map<String, Object>> getAuditStats() {
        System.out.println("📊 获取审核统计");

        Map<String, Object> stats = experienceService.getAuditStats();

        return Result.success(stats);
    }
}
