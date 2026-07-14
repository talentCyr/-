package com.example.epp.modules.plan.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.epp.common.result.PageResult;
import com.example.epp.modules.plan.entity.BizDailyTask;
import com.example.epp.modules.plan.entity.BizStudyPlan;
import com.example.epp.modules.plan.mapper.DailyTaskMapper;
import com.example.epp.modules.plan.mapper.PlanMapper;
import com.example.epp.modules.plan.service.PlanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 计划 Service 实现类
 */
@Service
public class PlanServiceImpl extends ServiceImpl<PlanMapper, BizStudyPlan> implements PlanService {

    @Autowired
    private PlanMapper planMapper;

    @Autowired
    private DailyTaskMapper dailyTaskMapper;

    @Override
    public PageResult<BizStudyPlan> getPlanPage(Long userId, Integer page, Integer size, String keyword, String status) {
        Page<BizStudyPlan> mpPage = new Page<>(page, size);
        LambdaQueryWrapper<BizStudyPlan> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BizStudyPlan::getUserId, userId);

        // 关键词搜索
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(BizStudyPlan::getPlanName, keyword)
                    .or().like(BizStudyPlan::getTargetScore, keyword));
        }

        // 状态筛选
        if (StringUtils.hasText(status)) {
            wrapper.eq(BizStudyPlan::getPlanStatus, status);
        }

        wrapper.orderByDesc(BizStudyPlan::getCreatedAt);

        Page<BizStudyPlan> result = planMapper.selectPage(mpPage, wrapper);
        return PageResult.of(result.getRecords(), result.getTotal(), result.getSize(), result.getCurrent());
    }

    @Override
    public List<BizStudyPlan> getUserPlans(Long userId) {
        LambdaQueryWrapper<BizStudyPlan> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BizStudyPlan::getUserId, userId);
        wrapper.orderByDesc(BizStudyPlan::getCreatedAt);
        return planMapper.selectList(wrapper);
    }

    @Override
    public BizStudyPlan getPlanDetail(Long planId) {
        return planMapper.selectById(planId);
    }

    @Override
    @Transactional
    public void createPlan(BizStudyPlan plan) {
        plan.setPlanStatus("ongoing");
        plan.setCreatedAt(LocalDateTime.now());
        planMapper.insert(plan);
    }

    @Override
    @Transactional
    public void updatePlan(BizStudyPlan plan) {
        planMapper.updateById(plan);
    }

    @Override
    @Transactional
    public void deletePlan(Long planId) {
        planMapper.deleteById(planId);
    }

    @Override
    @Transactional
    public void completeTask(Long taskId, Long userId) {
        BizDailyTask task = dailyTaskMapper.selectById(taskId);
        if (task == null || !task.getUserId().equals(userId)) {
            throw new RuntimeException("任务不存在或无权操作");
        }

        task.setStatus("completed");
        task.setCompletedAt(LocalDateTime.now());
        dailyTaskMapper.updateById(task);
    }

    @Override
    @Transactional
    public void skipTask(Long taskId, Long userId) {
        BizDailyTask task = dailyTaskMapper.selectById(taskId);
        if (task == null || !task.getUserId().equals(userId)) {
            throw new RuntimeException("任务不存在或无权操作");
        }

        task.setStatus("skipped");
        dailyTaskMapper.updateById(task);
    }

    @Override
    public List<BizDailyTask> getTasksByDate(Long userId, LocalDate date) {
        LambdaQueryWrapper<BizDailyTask> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BizDailyTask::getUserId, userId);
        wrapper.eq(BizDailyTask::getTaskDate, date);
        wrapper.orderByAsc(BizDailyTask::getEstimatedMinutes);
        return dailyTaskMapper.selectList(wrapper);
    }

    @Override
    public List<BizDailyTask> getTasksByPlan(Long planId) {
        LambdaQueryWrapper<BizDailyTask> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BizDailyTask::getPlanId, planId);
        wrapper.orderByAsc(BizDailyTask::getTaskDate);
        return dailyTaskMapper.selectList(wrapper);
    }

    @Override
    public Map<String, Object> getTaskStats(Long userId, LocalDate startDate, LocalDate endDate) {
        Map<String, Object> stats = new HashMap<>();

        if (startDate == null) {
            startDate = LocalDate.now().withDayOfMonth(1);
        }
        if (endDate == null) {
            endDate = LocalDate.now();
        }

        LambdaQueryWrapper<BizDailyTask> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BizDailyTask::getUserId, userId);
        wrapper.ge(BizDailyTask::getTaskDate, startDate);
        wrapper.le(BizDailyTask::getTaskDate, endDate);

        List<BizDailyTask> tasks = dailyTaskMapper.selectList(wrapper);

        int total = tasks.size();
        int completed = (int) tasks.stream().filter(t -> "completed".equals(t.getStatus())).count();
        int pending = (int) tasks.stream().filter(t -> "pending".equals(t.getStatus())).count();
        int skipped = (int) tasks.stream().filter(t -> "skipped".equals(t.getStatus())).count();

        stats.put("total", total);
        stats.put("completed", completed);
        stats.put("pending", pending);
        stats.put("skipped", skipped);
        stats.put("completionRate", total > 0 ? (completed * 100 / total) : 0);

        return stats;
    }
}

