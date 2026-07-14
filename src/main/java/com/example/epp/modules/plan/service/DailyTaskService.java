package com.example.epp.modules.plan.service;

import com.example.epp.modules.plan.entity.BizDailyTask;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface DailyTaskService {
    List<BizDailyTask> getTasksByDate(Long userId, LocalDate date);
    List<BizDailyTask> getTasksByPlan(Long planId);
    void completeTask(Long taskId, Long userId);
    void skipTask(Long taskId, Long userId);
    Map<String, Object> getTaskStats(Long userId, LocalDate startDate, LocalDate endDate);
}

