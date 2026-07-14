package com.example.epp.modules.auxiliary.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.epp.common.result.Result;
import com.example.epp.modules.auxiliary.dto.PublishDTO;
import com.example.epp.modules.auxiliary.entity.BizWrongQuestion;
import com.example.epp.modules.auxiliary.service.WrongQuestionAiService;
import com.example.epp.modules.auxiliary.service.WrongQuestionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/auxiliary/wrong-questions")
public class WrongQuestionAiController {

    @Autowired
    private WrongQuestionAiService wrongQuestionAiService;  // ✅ AI 分析服务

    @Autowired
    private WrongQuestionService wrongQuestionService;      // ✅ 错题业务服务

    // ✅ 智能分析单道错题
    @PostMapping("/{id}/analyze")
    public Result<Map<String, Object>> analyzeWrongQuestion(@PathVariable Long id,
                                                            @AuthenticationPrincipal Long userId) {
        Long finalUserId = userId != null ? userId : 1L;
        Map<String, Object> result = wrongQuestionAiService.analyzeWrongQuestion(id, finalUserId);
        return Result.success(result);
    }

    // ✅ 批量分析错题
    @PostMapping("/batch-analyze")
    public Result<Map<String, Object>> batchAnalyze(@RequestBody List<Long> questionIds,
                                                    @AuthenticationPrincipal Long userId) {
        Long finalUserId = userId != null ? userId : 1L;
        Map<String, Object> result = wrongQuestionAiService.batchAnalyze(questionIds, finalUserId);
        return Result.success(result);
    }

    // ✅ 发布错题到经验
    @PostMapping("/{id}/publish")
    public Result<Map<String, Object>> publishToExperience(@PathVariable Long id,
                                                           @Validated @RequestBody PublishDTO publishDTO,
                                                           @AuthenticationPrincipal Long userId) {
        try {
            Long finalUserId = userId != null ? userId : 1L;
            var experience = wrongQuestionService.publishToExperience(id, finalUserId, publishDTO);
            return Result.success(Map.of(
                    "experienceId", experience.getExperienceId(),
                    "message", "发布成功，请等待审核"
            ));
        } catch (Exception e) {
            return Result.error(500, e.getMessage());
        }
    }

    // ✅ 获取今日复习推送
    @GetMapping("/review/today")
    public Result<List<Map<String, Object>>> getTodayReview(@AuthenticationPrincipal Long userId) {
        Long finalUserId = userId != null ? userId : 1L;
        List<Map<String, Object>> list = wrongQuestionService.getEbbinghausPushList(finalUserId);
        return Result.success(list);
    }

    // ✅ 完成复习
    @PostMapping("/{id}/review")
    public Result<Void> updateReview(@PathVariable Long id,
                                     @AuthenticationPrincipal Long userId) {
        try {
            Long finalUserId = userId != null ? userId : 1L;
            wrongQuestionService.updateReviewStatus(id, finalUserId);
            return Result.success();
        } catch (Exception e) {
            return Result.error(500, e.getMessage());
        }
    }

    // ✅ 计算复习计划
    @PostMapping("/calculate-schedule")
    public Result<Void> calculateSchedule(@AuthenticationPrincipal Long userId) {
        try {
            Long finalUserId = userId != null ? userId : 1L;
            wrongQuestionService.calculateReviewSchedule(finalUserId);
            return Result.success();
        } catch (Exception e) {
            return Result.error(500, e.getMessage());
        }
    }

    // ✅ 获取错题列表
    @GetMapping
    public Result<Page<BizWrongQuestion>> getWrongQuestions(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @AuthenticationPrincipal Long userId) {

        System.out.println("========================================");
        System.out.println("📋 查询错题列表");
        System.out.println("📋 @AuthenticationPrincipal userId: " + userId);

        Long finalUserId = userId != null ? userId : 1L;
        System.out.println("📋 最终使用的 userId: " + finalUserId);

        Page<BizWrongQuestion> result = wrongQuestionService.getWrongQuestionPage(finalUserId, page, size);

        System.out.println("📊 查询结果总数：" + result.getTotal());
        System.out.println("📊 查询结果记录数：" + result.getRecords().size());
        System.out.println("========================================");

        return Result.success(result);
    }

    // ✅ 添加错题
    @PostMapping
    public Result<BizWrongQuestion> addWrongQuestion(
            @RequestBody BizWrongQuestion question,
            @AuthenticationPrincipal Long userId) {

        System.out.println("========================================");
        System.out.println("📤 添加错题");
        System.out.println("📤 @AuthenticationPrincipal userId: " + userId);

        Long finalUserId = userId != null ? userId : 1L;
        System.out.println("📤 最终使用的 userId: " + finalUserId);

        question.setUserId(finalUserId);
        BizWrongQuestion saved = wrongQuestionService.saveWrongQuestion(question);

        System.out.println("✅ 保存成功，错题 ID: " + saved.getQuestionId());
        System.out.println("✅ 保存的 userId: " + saved.getUserId());
        System.out.println("========================================");

        return Result.success(saved);  // ✅ 确保返回保存的数据
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteWrongQuestion(@PathVariable Long id,
                                            @AuthenticationPrincipal Long userId) {
        System.out.println("🗑️ 删除错题，id: " + id + ", userId: " + userId);

        Long finalUserId = userId != null ? userId : 1L;

        // 验证是否属于当前用户
        BizWrongQuestion question = wrongQuestionService.getById(id);
        if (question == null) {
            return Result.error(404, "错题不存在");
        }
        if (!question.getUserId().equals(finalUserId)) {
            return Result.error(403, "无权删除此错题");
        }

        wrongQuestionService.removeById(id);
        System.out.println("✅ 删除成功");

        return Result.success();
    }

    @PutMapping("/{id}/mastery")
    public Result<BizWrongQuestion> updateMastery(@PathVariable Long id,
                                                  @RequestParam String level,
                                                  @AuthenticationPrincipal Long userId) {
        System.out.println("📝 更新掌握状态，id: " + id + ", level: " + level + ", userId: " + userId);

        Long finalUserId = userId != null ? userId : 1L;

        BizWrongQuestion question = wrongQuestionService.getById(id);
        if (question == null) {
            return Result.error(404, "错题不存在");
        }
        if (!question.getUserId().equals(finalUserId)) {
            return Result.error(403, "无权修改此错题");
        }

        question.setMasteryLevel(level);
        wrongQuestionService.updateById(question);
        System.out.println("✅ 更新成功");

        return Result.success(question);
    }

    @GetMapping("/stats")
    public Result<Map<String, Object>> getWrongQuestionStats(@AuthenticationPrincipal Long userId) {
        Long finalUserId = userId != null ? userId : 1L;
        System.out.println("📊 获取错题统计，userId: " + finalUserId);

        Map<String, Object> stats = wrongQuestionService.getWrongQuestionStats(finalUserId);

        return Result.success(stats);
    }
}

