package com.example.epp.modules.experience.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.epp.common.result.PageResult;
import com.example.epp.modules.experience.entity.BizCollectRecord;
import com.example.epp.modules.experience.entity.BizExperience;
import com.example.epp.modules.experience.entity.BizLikeRecord;
import com.example.epp.modules.experience.mapper.CollectRecordMapper;
import com.example.epp.modules.experience.mapper.ExperienceMapper;
import com.example.epp.modules.experience.mapper.LikeRecordMapper;
import com.example.epp.modules.experience.service.ExperienceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 经验 Service 实现类
 */
@Service
public class ExperienceServiceImpl extends ServiceImpl<ExperienceMapper, BizExperience>
        implements ExperienceService {

    @Autowired
    private ExperienceMapper experienceMapper;

    @Autowired
    private LikeRecordMapper likeRecordMapper;

    @Autowired
    private CollectRecordMapper collectRecordMapper;

    // ==================== 前台用户方法 ====================

    @Override
    public boolean isUserLiked(Long experienceId, Long userId) {
        if (userId == null) return false;
        BizLikeRecord record = likeRecordMapper.selectByUserAndTarget("experience", experienceId, userId);
        return record != null;
    }

    @Override
    public boolean isUserCollected(Long experienceId, Long userId) {
        if (userId == null) return false;
        BizCollectRecord record = collectRecordMapper.selectByUserAndExperience(experienceId, userId);
        return record != null;
    }

    @Override
    public Map<String, Object> getExperienceDetailWithStatus(Long experienceId, Long userId) {
        BizExperience exp = this.getById(experienceId);
        if (exp == null) {
            return null;
        }
        // 增加浏览量
        this.update(null, new LambdaUpdateWrapper<BizExperience>()
                .eq(BizExperience::getExperienceId, experienceId)
                .setSql("view_count = view_count + 1"));

        Map<String, Object> result = new HashMap<>();
        result.put("experience", exp);
        result.put("isLiked", isUserLiked(experienceId, userId));
        result.put("isCollected", isUserCollected(experienceId, userId));
        return result;
    }

    @Override
    public PageResult<BizExperience> getExperiencePage(Integer page, Integer size, String keyword) {
        Page<BizExperience> mpPage = new Page<>(page, size);
        LambdaQueryWrapper<BizExperience> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BizExperience::getReviewStatus, "approved");
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(BizExperience::getTitle, keyword)
                    .or().like(BizExperience::getContent, keyword));
        }
        wrapper.orderByDesc(BizExperience::getPublishTime);
        Page<BizExperience> result = this.page(mpPage, wrapper);
        return PageResult.of(result.getRecords(), result.getTotal(), result.getSize(), result.getCurrent());
    }

    @Override
    public List<BizExperience> getRecommendations() {
        LambdaQueryWrapper<BizExperience> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BizExperience::getReviewStatus, "approved");
        wrapper.orderByDesc(BizExperience::getLikeCount);
        wrapper.last("LIMIT 10");
        return this.list(wrapper);
    }

    @Override
    @Transactional
    public void publishExperience(BizExperience experience) {
        experience.setReviewStatus("pending");
        experience.setLikeCount(0);
        experience.setCollectCount(0);
        experience.setCommentCount(0);
        experience.setViewCount(0);
        this.save(experience);
    }

    @Override
    @Transactional
    public void updateLikeCount(Long experienceId, Integer delta) {
        this.update(null, new LambdaUpdateWrapper<BizExperience>()
                .eq(BizExperience::getExperienceId, experienceId)
                .setSql("like_count = like_count + " + delta));
    }

    @Override
    @Transactional
    public void updateCollectCount(Long experienceId, Integer delta) {
        this.update(null, new LambdaUpdateWrapper<BizExperience>()
                .eq(BizExperience::getExperienceId, experienceId)
                .setSql("collect_count = collect_count + " + delta));
    }

    @Override
    public BizExperience getExperienceDetail(Long experienceId) {
        BizExperience exp = this.getById(experienceId);
        if (exp != null) {
            this.update(null, new LambdaUpdateWrapper<BizExperience>()
                    .eq(BizExperience::getExperienceId, experienceId)
                    .setSql("view_count = view_count + 1"));
        }
        return exp;
    }

    @Override
    public PageResult<BizExperience> getMyCollects(Long userId, Integer page, Integer size) {
        Page<BizExperience> mpPage = new Page<>(page, size);
        List<BizExperience> list = experienceMapper.selectCollectsByPage(userId, mpPage);
        long total = experienceMapper.countCollects(userId);
        return PageResult.of(list, Long.valueOf(total), Long.valueOf(size), Long.valueOf(page));
    }

    // ==================== 管理员审核方法 ====================

    @Override
    public PageResult<BizExperience> getExperiencePageForAdmin(Integer page, Integer size, String status) {
        System.out.println("🔍 管理员查询经验，status: " + status);

        Page<BizExperience> mpPage = new Page<>(page, size);
        LambdaQueryWrapper<BizExperience> wrapper = new LambdaQueryWrapper<>();

        // ✅ 根据状态过滤
        if (status != null && !status.isEmpty() && !status.equals("all")) {
            wrapper.eq(BizExperience::getReviewStatus, status);
            System.out.println("🔍 过滤状态：" + status);
        }

        wrapper.orderByDesc(BizExperience::getPublishTime);
        Page<BizExperience> result = this.page(mpPage, wrapper);

        System.out.println("📊 查询结果总数：" + result.getTotal());
        System.out.println("📊 当前页记录数：" + result.getRecords().size());

        return PageResult.of(result.getRecords(), result.getTotal(), result.getSize(), result.getCurrent());
    }

    @Override
    public Map<String, Object> getAuditStats() {
        System.out.println("📊 获取审核统计");

        Map<String, Object> stats = new HashMap<>();

        // 待审核数量
        LambdaQueryWrapper<BizExperience> pendingWrapper = new LambdaQueryWrapper<>();
        pendingWrapper.eq(BizExperience::getReviewStatus, "pending");
        Long pendingCount = this.count(pendingWrapper);
        stats.put("pending", pendingCount);
        System.out.println("⏳ 待审核：" + pendingCount);

        // 已通过数量
        LambdaQueryWrapper<BizExperience> approvedWrapper = new LambdaQueryWrapper<>();
        approvedWrapper.eq(BizExperience::getReviewStatus, "approved");
        Long approvedCount = this.count(approvedWrapper);
        stats.put("approved", approvedCount);
        System.out.println("✅ 已通过：" + approvedCount);

        // 已拒绝数量
        LambdaQueryWrapper<BizExperience> rejectedWrapper = new LambdaQueryWrapper<>();
        rejectedWrapper.eq(BizExperience::getReviewStatus, "rejected");
        Long rejectedCount = this.count(rejectedWrapper);
        stats.put("rejected", rejectedCount);
        System.out.println("❌ 已拒绝：" + rejectedCount);

        // 总数
        Long totalCount = this.count(null);
        stats.put("total", totalCount);
        System.out.println("📊 总数：" + totalCount);

        return stats;
    }

    @Override
    @Transactional
    public void auditExperience(Long experienceId, String action, String reason, Long adminId) {
        System.out.println("📝 审核经验，experienceId: " + experienceId);
        System.out.println("📝 action: " + action);
        System.out.println("📝 adminId: " + adminId);

        BizExperience experience = this.getById(experienceId);
        if (experience == null) {
            throw new RuntimeException("经验不存在");
        }

        if (!"pending".equals(experience.getReviewStatus())) {
            throw new RuntimeException("该经验不在待审核状态");
        }

        // ✅ 根据 action 更新状态
        if ("approve".equals(action)) {
            experience.setReviewStatus("approved");
            System.out.println("✅ 审核通过");
        } else if ("reject".equals(action)) {
            experience.setReviewStatus("rejected");
            experience.setReviewComment(reason);
            System.out.println("❌ 审核拒绝");
        }

        experience.setUpdatedAt(LocalDateTime.now());
        this.updateById(experience);

        logAdminOperation(adminId, "AUDIT_EXPERIENCE", experienceId);
        System.out.println("✅ 审核完成");
    }

    @Override
    public void logAdminOperation(Long adminId, String operation, Long targetId) {
        System.out.println("📋 管理员 " + adminId + " 执行操作：" + operation + "，目标 ID：" + targetId);
    }

    @Override
    public PageResult<BizExperience> getPendingExperiences(Integer page, Integer size) {
        Page<BizExperience> mpPage = new Page<>(page, size);
        LambdaQueryWrapper<BizExperience> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BizExperience::getReviewStatus, "pending");
        wrapper.orderByDesc(BizExperience::getPublishTime);
        Page<BizExperience> result = this.page(mpPage, wrapper);
        return PageResult.of(result.getRecords(), result.getTotal(), result.getSize(), result.getCurrent());
    }

    @Override
    public PageResult<BizExperience> getAuditedExperiences(Integer page, Integer size, String status) {
        Page<BizExperience> mpPage = new Page<>(page, size);
        LambdaQueryWrapper<BizExperience> wrapper = new LambdaQueryWrapper<>();
        if (status != null && !status.isEmpty()) {
            wrapper.eq(BizExperience::getReviewStatus, status);
        } else {
            wrapper.in(BizExperience::getReviewStatus, "approved", "rejected");
        }
        wrapper.orderByDesc(BizExperience::getPublishTime);
        Page<BizExperience> result = this.page(mpPage, wrapper);
        return PageResult.of(result.getRecords(), result.getTotal(), result.getSize(), result.getCurrent());
    }
}
