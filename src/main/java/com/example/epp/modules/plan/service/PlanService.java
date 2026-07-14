package com.example.epp.modules.plan.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.epp.common.result.PageResult;
import com.example.epp.modules.plan.entity.BizDailyTask;
import com.example.epp.modules.plan.entity.BizStudyPlan;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 计划 Service 接口
 */
public interface PlanService extends IService<BizStudyPlan> {

    // ==================== 计划相关 ====================

    /**
     * 分页获取用户计划列表
     */
    PageResult<BizStudyPlan> getPlanPage(Long userId, Integer page, Integer size, String keyword, String status);

    /**
     * 获取用户的所有计划
     */
    List<BizStudyPlan> getUserPlans(Long userId);

    /**
     * 获取计划详情
     */
    BizStudyPlan getPlanDetail(Long planId);

    /**
     * 创建计划
     */
    void createPlan(BizStudyPlan plan);

    /**
     * 更新计划
     */
    void updatePlan(BizStudyPlan plan);

    /**
     * 删除计划
     */
    void deletePlan(Long planId);

    // ==================== 任务相关 ====================

    /**
     * 完成任务
     */
    void completeTask(Long taskId, Long userId);

    /**
     * 跳过任务
     */
    void skipTask(Long taskId, Long userId);

    /**
     * 根据日期获取任务列表
     */
    List<BizDailyTask> getTasksByDate(Long userId, LocalDate date);

    /**
     * 根据计划获取任务列表
     */
    List<BizDailyTask> getTasksByPlan(Long planId);

    /**
     * 获取任务统计
     */
    Map<String, Object> getTaskStats(Long userId, LocalDate startDate, LocalDate endDate);
}


