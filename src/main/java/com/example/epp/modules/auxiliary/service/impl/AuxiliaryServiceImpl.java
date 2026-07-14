package com.example.epp.modules.auxiliary.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.epp.common.result.PageResult;
import com.example.epp.modules.auxiliary.entity.BizWrongQuestion;
import com.example.epp.modules.auxiliary.entity.BizStudyStatistics;
import com.example.epp.modules.auxiliary.mapper.WrongQuestionMapper;
import com.example.epp.modules.auxiliary.mapper.StudyStatisticsMapper;
import com.example.epp.modules.auxiliary.service.AuxiliaryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 辅助功能 Service 实现类（错题本、学习统计等）
 */
@Service
public class AuxiliaryServiceImpl extends ServiceImpl<WrongQuestionMapper, BizWrongQuestion> implements AuxiliaryService {

    @Autowired
    private WrongQuestionMapper wrongQuestionMapper;

    @Autowired
    private StudyStatisticsMapper studyStatisticsMapper;

    @Override
    public PageResult<BizWrongQuestion> getWrongQuestions(Long userId, Integer page, Integer size) {
        Page<BizWrongQuestion> mpPage = new Page<>(page, size);
        LambdaQueryWrapper<BizWrongQuestion> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BizWrongQuestion::getUserId, userId);
        wrapper.orderByDesc(BizWrongQuestion::getCreatedAt);

        Page<BizWrongQuestion> result = wrongQuestionMapper.selectPage(mpPage, wrapper);
        return PageResult.of(result.getRecords(), result.getTotal(), result.getSize(), result.getCurrent());
    }

    @Override
    @Transactional
    public void addWrongQuestion(BizWrongQuestion question) {
        question.setMasteryLevel("unmastered");
        question.setReviewCount(0);
        question.setLastReviewTime(LocalDateTime.now());
        wrongQuestionMapper.insert(question);
    }

    @Override
    @Transactional
    public void updateMastery(Long questionId, String level) {
        BizWrongQuestion question = new BizWrongQuestion();
        question.setQuestionId(questionId);
        question.setMasteryLevel(level);  // ✅ String 类型
        wrongQuestionMapper.updateById(question);
    }

    @Override
    @Transactional
    public void deleteWrongQuestion(Long questionId) {
        wrongQuestionMapper.deleteById(questionId);
    }

    @Override
    public List<BizWrongQuestion> getReviewQuestions(Long userId) {
        LambdaQueryWrapper<BizWrongQuestion> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BizWrongQuestion::getUserId, userId);
        wrapper.and(w -> w.eq(BizWrongQuestion::getMasteryLevel, "unmastered")
                .or().eq(BizWrongQuestion::getMasteryLevel, "reviewing"));
        wrapper.orderByAsc(BizWrongQuestion::getLastReviewTime);
        return wrongQuestionMapper.selectList(wrapper);
    }

    @Override
    public PageResult<BizStudyStatistics> getDailyData(Long userId, Integer page, Integer size) {
        Page<BizStudyStatistics> mpPage = new Page<>(page, size);
        LambdaQueryWrapper<BizStudyStatistics> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BizStudyStatistics::getUserId, userId);
        wrapper.orderByDesc(BizStudyStatistics::getStatDate);

        Page<BizStudyStatistics> result = studyStatisticsMapper.selectPage(mpPage, wrapper);
        return PageResult.of(result.getRecords(), result.getTotal(), result.getSize(), result.getCurrent());
    }

    @Override
    public Map<String, Object> getStatistics(Long userId, String timeRange) {
        Map<String, Object> stats = new HashMap<>();

        stats.put("totalStudyHours", 0);
        stats.put("totalQuestions", 0);
        stats.put("accuracyRate", 0);
        stats.put("continuousDays", 0);
        stats.put("weekData", getWeekData(userId));
        stats.put("monthData", getMonthData(userId));

        return stats;
    }

    @Override
    public List<Map<String, Object>> getReviewSchedule(Long userId) {
        List<Map<String, Object>> schedule = new ArrayList<>();

        List<BizWrongQuestion> reviewQuestions = getReviewQuestions(userId);
        for (BizWrongQuestion question : reviewQuestions) {
            Map<String, Object> item = new HashMap<>();
            item.put("questionId", question.getQuestionId());
            item.put("subject", question.getSubject());
            item.put("masteryLevel", question.getMasteryLevel());
            item.put("lastReviewTime", question.getLastReviewTime());
            schedule.add(item);
        }

        return schedule;
    }

    @Override
    @Transactional
    public void completeReview(Long scheduleId) {
        BizWrongQuestion question = new BizWrongQuestion();
        question.setQuestionId(scheduleId);
        question.setLastReviewTime(LocalDateTime.now());
        question.setReviewCount(1);
        wrongQuestionMapper.updateById(question);
    }

    @Override
    public Map<String, Object> exportStudyData(Long userId) {
        Map<String, Object> data = new HashMap<>();

        LambdaQueryWrapper<BizWrongQuestion> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BizWrongQuestion::getUserId, userId);
        data.put("totalWrongQuestions", wrongQuestionMapper.selectCount(wrapper));

        data.put("statistics", getStatistics(userId, "all"));

        return data;
    }

    // 辅助方法
    private List<Map<String, Object>> getWeekData(Long userId) {
        List<Map<String, Object>> weekData = new ArrayList<>();
        LocalDate today = LocalDate.now();

        for (int i = 6; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            Map<String, Object> dayData = new HashMap<>();
            dayData.put("date", date);
            dayData.put("studyHours", 0);
            dayData.put("questions", 0);
            weekData.add(dayData);
        }

        return weekData;
    }

    private List<Map<String, Object>> getMonthData(Long userId) {
        List<Map<String, Object>> monthData = new ArrayList<>();
        LocalDate today = LocalDate.now();
        LocalDate monthStart = today.withDayOfMonth(1);

        for (LocalDate date = monthStart; !date.isAfter(today); date = date.plusDays(1)) {
            Map<String, Object> dayData = new HashMap<>();
            dayData.put("date", date);
            dayData.put("studyHours", 0);
            dayData.put("questions", 0);
            monthData.add(dayData);
        }

        return monthData;
    }


}

