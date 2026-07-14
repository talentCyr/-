package com.example.epp.modules.auxiliary.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.epp.modules.auxiliary.dto.PublishDTO;
import com.example.epp.modules.auxiliary.entity.BizWrongQuestion;
import com.example.epp.modules.experience.entity.BizExperience;
import java.util.List;
import java.util.Map;

public interface WrongQuestionService extends IService<BizWrongQuestion> {

    /**
     * 发布错题到经验
     */
    BizExperience publishToExperience(Long questionId, Long userId, PublishDTO publishDTO);

    /**
     * 获取今日需要复习的错题
     */
    List<BizWrongQuestion> getTodayReviewQuestions(Long userId);

    /**
     * 获取艾宾浩斯推送列表
     */
    List<Map<String, Object>> getEbbinghausPushList(Long userId);

    /**
     * 更新复习状态
     */
    void updateReviewStatus(Long questionId, Long userId);

    /**
     * 批量计算复习计划
     */
    void calculateReviewSchedule(Long userId);

    Page<BizWrongQuestion> getWrongQuestionPage(Long userId, Integer page, Integer size);

    /**
     * ✅ 保存错题（设置默认值和 user_id）
     * @param question 错题对象
     * @return 保存后的错题
     */
    BizWrongQuestion saveWrongQuestion(BizWrongQuestion question);

    Map<String, Object> getWrongQuestionStats(Long userId);
}

