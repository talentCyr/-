package com.example.epp.modules.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.epp.modules.experience.entity.BizExperience;
import com.example.epp.modules.experience.mapper.ExperienceMapper;
import com.example.epp.modules.plan.entity.BizStudyPlan;
import com.example.epp.modules.plan.mapper.PlanMapper;
import com.example.epp.modules.user.service.UserHomeService;
import com.example.epp.modules.user.vo.UserHomeVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class UserHomeServiceImpl implements UserHomeService {

    @Autowired
    private PlanMapper planMapper;

    @Autowired
    private ExperienceMapper experienceMapper;

    @Override
    public UserHomeVO getUserHomeStats(Long userId) {
        UserHomeVO vo = new UserHomeVO();

        // 1. 统计计划数量
        LambdaQueryWrapper<BizStudyPlan> planWrapper = new LambdaQueryWrapper<>();
        planWrapper.eq(BizStudyPlan::getUserId, userId);
        vo.setTotalPlans(planMapper.selectCount(planWrapper).intValue());

        LambdaQueryWrapper<BizStudyPlan> ongoingPlanWrapper = new LambdaQueryWrapper<>();
        ongoingPlanWrapper.eq(BizStudyPlan::getUserId, userId)
                .eq(BizStudyPlan::getPlanStatus, "ongoing");
        vo.setOngoingPlans(planMapper.selectCount(ongoingPlanWrapper).intValue());

        // 2. 统计经验数量
        LambdaQueryWrapper<BizExperience> expWrapper = new LambdaQueryWrapper<>();
        expWrapper.eq(BizExperience::getUserId, userId);
        vo.setTotalExperiences(experienceMapper.selectCount(expWrapper).intValue());

        // 3. 统计点赞和收藏
        vo.setTotalLikes(0);  // 可从点赞表统计
        vo.setTotalCollects(0);  // 可从收藏表统计

        // 4. 连续学习天数（简化）
        vo.setContinuousDays(7);

        return vo;
    }

    @Override
    public Map<String, Object> getRecentActivity(Long userId) {
        Map<String, Object> activity = new HashMap<>();

        // 1. 最近发布的经验
        LambdaQueryWrapper<BizExperience> expWrapper = new LambdaQueryWrapper<>();
        expWrapper.eq(BizExperience::getUserId, userId)
                .orderByDesc(BizExperience::getPublishTime)
                .last("LIMIT 5");
        List<BizExperience> recentExperiences = experienceMapper.selectList(expWrapper);
        activity.put("recentExperiences", recentExperiences);

        // 2. 进行中的计划
        LambdaQueryWrapper<BizStudyPlan> planWrapper = new LambdaQueryWrapper<>();
        planWrapper.eq(BizStudyPlan::getUserId, userId)
                .eq(BizStudyPlan::getPlanStatus, "ongoing")
                .orderByDesc(BizStudyPlan::getCreatedAt)
                .last("LIMIT 5");
        List<BizStudyPlan> ongoingPlans = planMapper.selectList(planWrapper);
        activity.put("ongoingPlans", ongoingPlans);

        return activity;
    }
}

