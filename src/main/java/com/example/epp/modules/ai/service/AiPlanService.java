package com.example.epp.modules.ai.service;

import com.example.epp.modules.ai.vo.AiPlanRequest;
import com.example.epp.modules.ai.vo.AiPlanResponse;
import com.example.epp.modules.plan.entity.BizStudyPlan;

public interface AiPlanService {
    AiPlanResponse generatePlan(AiPlanRequest request);
    BizStudyPlan saveGeneratedPlan(Long userId, AiPlanResponse aiResponse);
    void generateDailyTasks(BizStudyPlan plan);
}

