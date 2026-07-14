package com.example.epp.modules.experience.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.epp.common.result.PageResult;
import com.example.epp.common.result.Result;
import com.example.epp.modules.experience.entity.BizExperience;
import com.example.epp.modules.experience.service.ExperienceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/admin/experience")
public class ExperienceAdminController {

    @Autowired
    private ExperienceService experienceService;

    // 获取待审核经验列表
    @GetMapping("/pending")
    public Result<PageResult<BizExperience>> getPendingExperiences(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        PageResult<BizExperience> result = experienceService.getPendingExperiences(page, size);
        return Result.success(result);
    }

    // 审核经验（通过/拒绝）
    @PostMapping("/audit/{id}")
    public Result<Void> auditExperience(@PathVariable Long id,
                                        @RequestBody Map<String, String> body,
                                        @AuthenticationPrincipal Long adminId) {
        String action = body.get("action"); // approve / reject
        String reason = body.get("reason");
        experienceService.auditExperience(id, action, reason, adminId);
        return Result.success();
    }

    // 删除经验
    @DeleteMapping("/{id}")
    public Result<Void> deleteExperience(@PathVariable Long id,
                                         @AuthenticationPrincipal Long adminId) {
        experienceService.removeById(id);
        experienceService.logAdminOperation(adminId, "DELETE_EXPERIENCE", id);
        return Result.success();
    }

    // 获取已审核经验列表
    @GetMapping("/audited")
    public Result<PageResult<BizExperience>> getAuditedExperiences(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String status) {
        PageResult<BizExperience> result = experienceService.getAuditedExperiences(page, size, status);
        return Result.success(result);
    }
}
