package com.example.epp.modules.ai.controller;

import com.example.epp.common.result.Result;
import com.example.epp.modules.ai.service.AiPlanService;
import com.example.epp.modules.ai.vo.AiPlanRequest;
import com.example.epp.modules.ai.vo.AiPlanResponse;
import com.example.epp.modules.plan.entity.BizDailyTask;
import com.example.epp.modules.plan.entity.BizStudyPlan;
import com.example.epp.modules.plan.service.DailyTaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/ai/plan")
public class AiPlanController {

    @Autowired
    private AiPlanService aiPlanService;

    @Autowired
    private DailyTaskService dailyTaskService;

    // 智能生成计划
    @PostMapping("/generate")
    public Result<AiPlanResponse> generatePlan(@RequestBody AiPlanRequest request,
                                               @AuthenticationPrincipal Long userId) {
        request.setUserId(userId != null ? userId : 1L);
        AiPlanResponse response = aiPlanService.generatePlan(request);
        return Result.success(response);
    }

    // 保存生成的计划
    @PostMapping("/save")
    public Result<BizStudyPlan> savePlan(@RequestBody Map<String, Object> planData,
                                         @AuthenticationPrincipal Long userId) {
        AiPlanResponse response = new AiPlanResponse();
        response.setPlanData(planData);
        BizStudyPlan plan = aiPlanService.saveGeneratedPlan(userId != null ? userId : 1L, response);

        // 生成每日任务
        aiPlanService.generateDailyTasks(plan);

        return Result.success(plan);
    }

    // 获取每日任务
    @GetMapping("/tasks")
    public Result<List<BizDailyTask>> getDailyTasks(@RequestParam LocalDate date,
                                                    @AuthenticationPrincipal Long userId) {
        Long finalUserId = userId != null ? userId : 1L;
        List<BizDailyTask> tasks = dailyTaskService.getTasksByDate(finalUserId, date);
        return Result.success(tasks);
    }

    // 完成任务
    @PostMapping("/tasks/{taskId}/complete")
    public Result<Void> completeTask(@PathVariable Long taskId,
                                     @AuthenticationPrincipal Long userId) {
        Long finalUserId = userId != null ? userId : 1L;
        dailyTaskService.completeTask(taskId, finalUserId);
        return Result.success();
    }

    // 获取任务统计
    @GetMapping("/tasks/stats")
    public Result<Map<String, Object>> getTaskStats(@RequestParam(required = false) LocalDate startDate,
                                                    @RequestParam(required = false) LocalDate endDate,
                                                    @AuthenticationPrincipal Long userId) {
        Long finalUserId = userId != null ? userId : 1L;
        Map<String, Object> stats = dailyTaskService.getTaskStats(finalUserId, startDate, endDate);
        return Result.success(stats);
    }
}

