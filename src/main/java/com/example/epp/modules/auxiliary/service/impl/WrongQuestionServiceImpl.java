package com.example.epp.modules.auxiliary.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.epp.utils.EbbinghausUtil;
import com.example.epp.modules.auxiliary.dto.PublishDTO;
import com.example.epp.modules.auxiliary.entity.BizWrongQuestion;
import com.example.epp.modules.auxiliary.mapper.WrongQuestionMapper;
import com.example.epp.modules.auxiliary.service.WrongQuestionService;
import com.example.epp.modules.experience.entity.BizExperience;
import com.example.epp.modules.experience.service.ExperienceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class WrongQuestionServiceImpl extends ServiceImpl<WrongQuestionMapper, BizWrongQuestion>
        implements WrongQuestionService {

    @Autowired
    private WrongQuestionMapper wrongQuestionMapper;

    @Autowired
    private ExperienceService experienceService;

    @Override
    @Transactional
    public BizExperience publishToExperience(Long questionId, Long userId, PublishDTO publishDTO) {
        // 1. 获取错题
        BizWrongQuestion question = this.getById(questionId);
        if (question == null) {
            throw new RuntimeException("错题不存在");
        }

        // 2. 检查是否已发布
        if (question.getIsPublished() != null && question.getIsPublished() == 1) {
            throw new RuntimeException("该错题已发布过");
        }

        // 3. 创建经验
        BizExperience experience = new BizExperience();
        experience.setUserId(userId);
        experience.setTitle(publishDTO.getTitle() != null ? publishDTO.getTitle() :
                question.getSubject() + " - 错题解析");
        experience.setContent(buildExperienceContent(question, publishDTO));
        experience.setCategoryId(publishDTO.getCategoryId());
        experience.setTags(question.getTags() != null ? question.getTags() : "错题，" + question.getSubject());
        experience.setReviewStatus("pending");
        experience.setPublishTime(LocalDateTime.now());

        experienceService.save(experience);

        // 4. 更新错题发布状态
        question.setIsPublished(1);
        question.setPublishTime(LocalDateTime.now());
        this.updateById(question);

        return experience;
    }

    @Override
    public List<BizWrongQuestion> getTodayReviewQuestions(Long userId) {
        LocalDateTime today = LocalDateTime.now().toLocalDate().atStartOfDay();
        LocalDateTime tomorrow = today.plusDays(1);

        LambdaQueryWrapper<BizWrongQuestion> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BizWrongQuestion::getUserId, userId)
                .lt(BizWrongQuestion::getNextReviewTime, tomorrow)
                .ge(BizWrongQuestion::getNextReviewTime, today)
                .orderByAsc(BizWrongQuestion::getNextReviewTime);

        return this.list(wrapper);
    }

    @Override
    public List<Map<String, Object>> getEbbinghausPushList(Long userId) {
        List<BizWrongQuestion> questions = getTodayReviewQuestions(userId);
        List<Map<String, Object>> result = new ArrayList<>();

        for (BizWrongQuestion q : questions) {
            Map<String, Object> item = new HashMap<>();
            item.put("questionId", q.getQuestionId());
            item.put("subject", q.getSubject());
            item.put("questionContent", q.getQuestionContent());
            item.put("nextReviewTime", q.getNextReviewTime());
            item.put("reviewStage", q.getReviewStage());
            item.put("stageDescription", EbbinghausUtil.getStageDescription(q.getReviewStage()));
            item.put("memoryRetention", EbbinghausUtil.calculateRetentionRate(q.getLastReviewTime()));
            item.put("isDue", EbbinghausUtil.isDueForReview(q.getNextReviewTime()));
            result.add(item);
        }

        return result;
    }

    @Override
    @Transactional
    public void updateReviewStatus(Long questionId, Long userId) {
        BizWrongQuestion question = this.getById(questionId);
        if (question == null) {
            throw new RuntimeException("错题不存在");
        }

        int newStage = (question.getReviewStage() != null ? question.getReviewStage() : 0) + 1;
        question.setReviewStage(newStage);
        question.setLastReviewTime(LocalDateTime.now());
        question.setNextReviewTime(EbbinghausUtil.calculateNextReviewTime(LocalDateTime.now(), newStage));
        question.setReviewCount(question.getReviewCount() != null ? question.getReviewCount() + 1 : 1);

        if (newStage >= 7) {
            question.setMasteryLevel("mastered");
        }

        this.updateById(question);
    }

    @Override
    public void calculateReviewSchedule(Long userId) {
        LambdaQueryWrapper<BizWrongQuestion> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BizWrongQuestion::getUserId, userId)
                .ne(BizWrongQuestion::getMasteryLevel, "mastered");

        List<BizWrongQuestion> questions = this.list(wrapper);

        for (BizWrongQuestion q : questions) {
            int stage = q.getReviewStage() != null ? q.getReviewStage() : 0;
            q.setNextReviewTime(EbbinghausUtil.calculateNextReviewTime(
                    q.getLastReviewTime() != null ? q.getLastReviewTime() : LocalDateTime.now(),
                    stage));
            this.updateById(q);
        }
    }

    // 构建经验内容
    private String buildExperienceContent(BizWrongQuestion question, PublishDTO publishDTO) {
        StringBuilder content = new StringBuilder();
        content.append("## 题目\n\n").append(question.getQuestionContent()).append("\n\n");

        if (question.getUserAnswer() != null) {
            content.append("## 我的答案\n\n").append(question.getUserAnswer()).append("\n\n");
        }

        content.append("## 正确答案\n\n").append(question.getCorrectAnswer()).append("\n\n");

        if (question.getAnalysis() != null) {
            content.append("## 题目解析\n\n").append(question.getAnalysis()).append("\n\n");
        }

        if (question.getAiAnalysis() != null) {
            content.append("## AI 智能分析\n\n").append(question.getAiAnalysis()).append("\n\n");
        }

        if (question.getAiSuggestions() != null) {
            content.append("## 学习建议\n\n").append(question.getAiSuggestions()).append("\n\n");
        }

        if (publishDTO.getReflection() != null && !publishDTO.getReflection().isEmpty()) {
            content.append("## 个人反思\n\n").append(publishDTO.getReflection()).append("\n\n");
        }

        content.append("## 知识点\n\n");
        content.append(question.getKnowledgePoints() != null ? question.getKnowledgePoints() : "待补充");

        return content.toString();
    }

    @Override
    public Page<BizWrongQuestion> getWrongQuestionPage(Long userId, Integer page, Integer size) {
        System.out.println("========================================");
        System.out.println("🔍 查询错题分页");
        System.out.println("🔍 查询用户 ID: " + userId);
        System.out.println("🔍 页码：" + page + ", 每页大小：" + size);

        // 创建分页对象
        Page<BizWrongQuestion> pageParam = new Page<>(page, size);

        // 创建查询条件
        LambdaQueryWrapper<BizWrongQuestion> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BizWrongQuestion::getUserId, userId)  // ✅ 关键：按 user_id 过滤
                .orderByDesc(BizWrongQuestion::getCreatedAt);  // 按创建时间倒序

        // 执行查询
        Page<BizWrongQuestion> result = this.page(pageParam, wrapper);

        System.out.println("📊 查询结果总数：" + result.getTotal());
        System.out.println("📊 当前页记录数：" + result.getRecords().size());
        System.out.println("========================================");

        return result;
    }

    @Override
    @Transactional
    public BizWrongQuestion saveWrongQuestion(BizWrongQuestion question) {
        System.out.println("========================================");
        System.out.println("💾 保存错题");
        System.out.println("💾 传入的 userId: " + question.getUserId());
        System.out.println("💾 传入的 subject: " + question.getSubject());
        System.out.println("💾 传入的 questionContent: " +
                (question.getQuestionContent() != null
                    ? question.getQuestionContent().substring(0, Math.min(question.getQuestionContent().length(), 20))
                    : "null"));

        // ✅ 1. 验证必填字段
        if (question.getUserId() == null) {
            throw new RuntimeException("用户 ID 不能为空");
        }
        if (question.getQuestionContent() == null || question.getQuestionContent().trim().isEmpty()) {
            throw new RuntimeException("题目内容不能为空");
        }
        if (question.getCorrectAnswer() == null || question.getCorrectAnswer().trim().isEmpty()) {
            throw new RuntimeException("正确答案不能为空");
        }

        // ✅ 2. 设置默认值
        if (question.getMasteryLevel() == null || question.getMasteryLevel().isEmpty()) {
            question.setMasteryLevel("unmastered");  // 默认未掌握
            System.out.println("📌 设置默认 masteryLevel: unmastered");
        }
        if (question.getReviewCount() == null) {
            question.setReviewCount(0);  // 默认复习 0 次
            System.out.println("📌 设置默认 reviewCount: 0");
        }
        if (question.getIsPublished() == null) {
            question.setIsPublished(0);  // 默认未发布
            System.out.println("📌 设置默认 isPublished: 0");
        }
        if (question.getReviewStage() == null) {
            question.setReviewStage(0);  // 默认复习阶段 0
            System.out.println("📌 设置默认 reviewStage: 0");
        }

        // ✅ 3. 设置时间
        LocalDateTime now = LocalDateTime.now();
        question.setCreatedAt(now);
        question.setUpdatedAt(now);

        System.out.println("📌 设置 createdAt: " + now);
        System.out.println("📌 设置 updatedAt: " + now);

        // ✅ 4. 保存到数据库
        boolean saved = this.save(question);

        if (saved) {
            System.out.println("✅ 保存成功");
            System.out.println("✅ 生成的 questionId: " + question.getQuestionId());
            System.out.println("✅ 保存的 userId: " + question.getUserId());
        } else {
            System.out.println("❌ 保存失败");
            throw new RuntimeException("错题保存失败");
        }

        System.out.println("========================================");

        return question;
    }

    @Override
    public Map<String, Object> getWrongQuestionStats(Long userId) {
        System.out.println("========================================");
        System.out.println("📊 查询错题统计，userId: " + userId);

        Map<String, Object> stats = new HashMap<>();

        // 1. 查询总数
        LambdaQueryWrapper<BizWrongQuestion> totalWrapper = new LambdaQueryWrapper<>();
        totalWrapper.eq(BizWrongQuestion::getUserId, userId);
        Long totalCount = this.count(totalWrapper);
        stats.put("total", totalCount);
        System.out.println("📊 错题总数：" + totalCount);

        // 2. 查询未掌握数量
        LambdaQueryWrapper<BizWrongQuestion> unmasteredWrapper = new LambdaQueryWrapper<>();
        unmasteredWrapper.eq(BizWrongQuestion::getUserId, userId)
                .eq(BizWrongQuestion::getMasteryLevel, "unmastered");
        Long unmasteredCount = this.count(unmasteredWrapper);
        stats.put("unmastered", unmasteredCount);
        System.out.println("📊 未掌握数量：" + unmasteredCount);

        // 3. 查询已掌握数量
        LambdaQueryWrapper<BizWrongQuestion> masteredWrapper = new LambdaQueryWrapper<>();
        masteredWrapper.eq(BizWrongQuestion::getUserId, userId)
                .eq(BizWrongQuestion::getMasteryLevel, "mastered");
        Long masteredCount = this.count(masteredWrapper);
        stats.put("mastered", masteredCount);
        System.out.println("📊 已掌握数量：" + masteredCount);

        // 4. 查询今日需复习数量
        LocalDateTime today = LocalDateTime.now().toLocalDate().atStartOfDay();
        LocalDateTime tomorrow = today.plusDays(1);
        LambdaQueryWrapper<BizWrongQuestion> reviewWrapper = new LambdaQueryWrapper<>();
        reviewWrapper.eq(BizWrongQuestion::getUserId, userId)
                .lt(BizWrongQuestion::getNextReviewTime, tomorrow)
                .ge(BizWrongQuestion::getNextReviewTime, today);
        Long reviewCount = this.count(reviewWrapper);
        stats.put("reviewToday", reviewCount);
        System.out.println("📊 今日需复习数量：" + reviewCount);

        System.out.println("========================================");

        return stats;
    }
}

