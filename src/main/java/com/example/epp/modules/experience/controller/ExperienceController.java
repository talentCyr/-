package com.example.epp.modules.experience.controller;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.example.epp.common.result.PageResult;
import com.example.epp.common.result.Result;
import com.example.epp.modules.experience.entity.BizExperience;
import com.example.epp.modules.experience.service.ExperienceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 经验 Controller - 只负责基础 CRUD
 */
@RestController
@RequestMapping("/experience")
public class ExperienceController {

    @Autowired
    private ExperienceService experienceService;

    // ✅ 获取经验列表
    @GetMapping("/list")
    public Result<PageResult<BizExperience>> getExperienceList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword) {
        PageResult<BizExperience> result = experienceService.getExperiencePage(page, size, keyword);
        return Result.success(result);
    }

    // ✅ 获取推荐经验
    @GetMapping("/recommend")
    public Result<List<BizExperience>> getRecommendations() {
        List<BizExperience> list = experienceService.getRecommendations();
        return Result.success(list);
    }

    // ✅ 获取经验详情（包含用户点赞/收藏状态）
    @GetMapping("/{id}")
    public Result<Map<String, Object>> getExperienceDetail(@PathVariable Long id,
                                                           @AuthenticationPrincipal Long userId) {
        System.out.println("📖 获取经验详情：ID=" + id + ", 用户 ID=" + userId);

        Map<String, Object> result = experienceService.getExperienceDetailWithStatus(id, userId);

        if (result == null) {
            return Result.error(404, "经验不存在");
        }

        System.out.println("   点赞状态：" + result.get("isLiked"));
        System.out.println("   收藏状态：" + result.get("isCollected"));

        return Result.success(result);
    }


    // ✅ 发布经验
    @PostMapping
    public Result<Void> publishExperience(@RequestBody BizExperience experience,
                                          @AuthenticationPrincipal Long userId) {
        experience.setUserId(userId != null ? userId : 1L);
        experienceService.publishExperience(experience);
        return Result.success();
    }

    // ✅ 更新经验
    @PutMapping("/{id}")
    public Result<Void> updateExperience(@PathVariable Long id,
                                         @RequestBody BizExperience experience) {
        experience.setExperienceId(id);
        experienceService.updateById(experience);
        return Result.success();
    }

    // ✅ 删除经验
    @DeleteMapping("/{id}")
    public Result<Void> deleteExperience(@PathVariable Long id) {
        experienceService.removeById(id);
        return Result.success();
    }

    // ✅ 获取用户收藏的经验列表
    @GetMapping("/my-collects")
    public Result<PageResult<BizExperience>> getMyCollects(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @AuthenticationPrincipal Long userId) {
        Long finalUserId = userId != null ? userId : 1L;
        PageResult<BizExperience> result = experienceService.getMyCollects(finalUserId, page, size);
        return Result.success(result);
    }


}
