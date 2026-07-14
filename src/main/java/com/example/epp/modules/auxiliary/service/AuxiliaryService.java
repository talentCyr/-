package com.example.epp.modules.auxiliary.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.epp.common.result.PageResult;
import com.example.epp.modules.auxiliary.entity.BizWrongQuestion;
import com.example.epp.modules.auxiliary.entity.BizStudyStatistics;

import java.util.List;
import java.util.Map;

/**
 * 辅助功能 Service 接口（错题本、学习统计等）
 */
public interface AuxiliaryService extends IService<BizWrongQuestion> {

    // ==================== 错题本相关 ====================

    /**
     * 分页查询错题列表
     */
    PageResult<BizWrongQuestion> getWrongQuestions(Long userId, Integer page, Integer size);

    /**
     * 添加错题
     */
    void addWrongQuestion(BizWrongQuestion question);

    /**
     * 更新错题掌握程度
     */
    void updateMastery(Long questionId, String level);

    /**
     * 删除错题
     */
    void deleteWrongQuestion(Long questionId);

    /**
     * 获取待复习的错题
     */
    List<BizWrongQuestion> getReviewQuestions(Long userId);

    // ==================== 学习统计相关 ====================

    /**
     * 分页查询学习统计
     */
    PageResult<BizStudyStatistics> getDailyData(Long userId, Integer page, Integer size);

    /**
     * 获取学习统计汇总
     */
    Map<String, Object> getStatistics(Long userId, String timeRange);

    /**
     * 获取复习计划
     */
    List<Map<String, Object>> getReviewSchedule(Long userId);

    /**
     * 完成复习
     */
    void completeReview(Long scheduleId);

    /**
     * 导出学习数据
     */
    Map<String, Object> exportStudyData(Long userId);
}

