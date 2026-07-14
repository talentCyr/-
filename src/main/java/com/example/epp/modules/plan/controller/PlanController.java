package com.example.epp.modules.plan.controller;

import com.example.epp.common.result.PageResult;
import com.example.epp.common.result.Result;
import com.example.epp.modules.plan.entity.BizDailyTask;
import com.example.epp.modules.plan.entity.BizStudyPlan;
import com.example.epp.modules.plan.service.PlanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/plan")
public class PlanController {

    @Autowired
    private PlanService planService;

    // ✅ 获取计划列表（分页）
    @GetMapping("/list")
    public Result<PageResult<BizStudyPlan>> getPlanList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status,
            @AuthenticationPrincipal Long userId) {
        Long finalUserId = userId != null ? userId : 1L;
        PageResult<BizStudyPlan> result = planService.getPlanPage(finalUserId, page, size, keyword, status);
        return Result.success(result);
    }

    // 获取计划详情
    @GetMapping("/{id}")
    public Result<BizStudyPlan> getPlanDetail(@PathVariable Long id) {
        BizStudyPlan plan = planService.getPlanDetail(id);
        return Result.success(plan);
    }

    // 创建计划
    @PostMapping
    public Result<Void> createPlan(@RequestBody BizStudyPlan plan,
                                   @AuthenticationPrincipal Long userId) {
        plan.setUserId(userId != null ? userId : 1L);
        planService.createPlan(plan);
        return Result.success();
    }

    // 更新计划
    @PutMapping("/{id}")
    public Result<Void> updatePlan(@PathVariable Long id,
                                   @RequestBody BizStudyPlan plan) {
        plan.setPlanId(id);
        planService.updatePlan(plan);
        return Result.success();
    }

    // 删除计划
    @DeleteMapping("/{id}")
    public Result<Void> deletePlan(@PathVariable Long id) {
        planService.deletePlan(id);
        return Result.success();
    }

    // 获取每日任务
    @GetMapping("/tasks")
    public Result<List<BizDailyTask>> getDailyTasks(
            @RequestParam LocalDate date,
            @AuthenticationPrincipal Long userId) {
        Long finalUserId = userId != null ? userId : 1L;
        List<BizDailyTask> tasks = planService.getTasksByDate(finalUserId, date);
        return Result.success(tasks);
    }

    // 完成任务
    @PostMapping("/tasks/{taskId}/complete")
    public Result<Void> completeTask(@PathVariable Long taskId,
                                     @AuthenticationPrincipal Long userId) {
        Long finalUserId = userId != null ? userId : 1L;
        planService.completeTask(taskId, finalUserId);
        return Result.success();
    }

    // 获取任务统计
    @GetMapping("/tasks/stats")
    public Result<Map<String, Object>> getTaskStats(
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate,
            @AuthenticationPrincipal Long userId) {
        Long finalUserId = userId != null ? userId : 1L;
        Map<String, Object> stats = planService.getTaskStats(finalUserId, startDate, endDate);
        return Result.success(stats);
    }

    // 更新计划状态
    @PutMapping("/{id}/status")
    public Result<Void> updatePlanStatus(@PathVariable Long id,
                                         @RequestBody Map<String, String> body) {
        String status = body.get("status");
        BizStudyPlan plan = planService.getPlanDetail(id);
        if (plan == null) {
            return Result.error(404, "计划不存在");
        }
        plan.setPlanStatus(status);
        planService.updatePlan(plan);
        return Result.success();
    }

}

