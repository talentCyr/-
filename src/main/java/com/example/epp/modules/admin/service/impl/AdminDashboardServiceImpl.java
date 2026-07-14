package com.example.epp.modules.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.epp.modules.admin.service.AdminDashboardService;
import com.example.epp.modules.experience.entity.BizExperience;
import com.example.epp.modules.experience.mapper.ExperienceMapper;
import com.example.epp.modules.plan.entity.BizStudyPlan;
import com.example.epp.modules.plan.mapper.PlanMapper;
import com.example.epp.modules.user.entity.SysUser;
import com.example.epp.modules.user.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * 管理员控制台服务实现类
 */
@Service
public class AdminDashboardServiceImpl implements AdminDashboardService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private ExperienceMapper experienceMapper;

    @Autowired
    private PlanMapper planMapper;

    /**
     * ✅ 获取控制台统计数据
     */
    @Override
    public Map<String, Object> getDashboardStats() {
        System.out.println("📊 查询控制台统计数据");

        Map<String, Object> stats = new HashMap<>();

        // 1. 用户总数
        Long userCount = userMapper.selectCount(null);
        stats.put("userCount", userCount);
        System.out.println("👥 用户总数：" + userCount);

        // 2. 经验总数
        Long experienceCount = experienceMapper.selectCount(null);
        stats.put("experienceCount", experienceCount);
        System.out.println("📄 经验总数：" + experienceCount);

        // 3. 计划总数
        Long planCount = planMapper.selectCount(null);
        stats.put("planCount", planCount);
        System.out.println("📅 计划总数：" + planCount);

        // 4. 今日打卡数（今日创建的计划数）
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        LocalDateTime todayEnd = todayStart.plusDays(1);
        LambdaQueryWrapper<BizStudyPlan> todayWrapper = new LambdaQueryWrapper<>();
        todayWrapper.ge(BizStudyPlan::getCreatedAt, todayStart)
                .lt(BizStudyPlan::getCreatedAt, todayEnd);
        Long todayCheckInCount = planMapper.selectCount(todayWrapper);
        stats.put("todayCheckIn", todayCheckInCount);
        System.out.println("✅ 今日打卡：" + todayCheckInCount);

        // 5. 待审核经验数
        LambdaQueryWrapper<BizExperience> pendingWrapper = new LambdaQueryWrapper<>();
        pendingWrapper.eq(BizExperience::getReviewStatus, "pending");
        Long pendingCount = experienceMapper.selectCount(pendingWrapper);
        stats.put("pendingCount", pendingCount);
        System.out.println("⏳ 待审核：" + pendingCount);

        return stats;
    }

    /**
     * ✅ 获取待审核经验列表
     */
    @Override
    public Map<String, Object> getPendingExperiences(Integer page, Integer size) {
        System.out.println("📋 查询待审核经验，page: " + page + ", size: " + size);

        LambdaQueryWrapper<BizExperience> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BizExperience::getReviewStatus, "pending")
                .orderByDesc(BizExperience::getPublishTime);

        // 分页查询
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<BizExperience> pageParam =
                new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(page, size);
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<BizExperience> result =
                experienceMapper.selectPage(pageParam, wrapper);

        Map<String, Object> response = new HashMap<>();
        response.put("list", result.getRecords());
        response.put("total", result.getTotal());
        response.put("page", page);
        response.put("size", size);

        System.out.println("📊 待审核经验总数：" + result.getTotal());

        return response;
    }

    /**
     * ✅ 获取用户增长趋势
     */
    @Override
    public Map<String, Object> getUserGrowth(Integer days) {
        System.out.println("📈 查询用户增长趋势，days: " + days);

        List<Map<String, Object>> growthData = new ArrayList<>();
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(days - 1);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        // 查询每天的新增用户数
        for (LocalDate date = startDate; !date.isAfter(endDate); date = date.plusDays(1)) {
            LocalDateTime dayStart = date.atStartOfDay();
            LocalDateTime dayEnd = dayStart.plusDays(1);

            LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
            wrapper.ge(SysUser::getCreatedAt, dayStart)
                    .lt(SysUser::getCreatedAt, dayEnd);

            Long count = userMapper.selectCount(wrapper);

            Map<String, Object> dayData = new HashMap<>();
            dayData.put("date", date.format(formatter));
            dayData.put("count", count);
            growthData.add(dayData);
        }

        Map<String, Object> response = new HashMap<>();
        response.put("list", growthData);
        response.put("days", days);

        System.out.println("📊 增长数据条数：" + growthData.size());

        return response;
    }
}

