package com.example.epp.modules.experience.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.epp.common.result.PageResult;
import com.example.epp.modules.experience.entity.BizExperience;

import java.util.List;
import java.util.Map;

/**
 * 经验服务接口
 */
public interface ExperienceService extends IService<BizExperience> {

    // ==================== 前台用户方法 ====================

    PageResult<BizExperience> getExperiencePage(Integer page, Integer size, String keyword);

    List<BizExperience> getRecommendations();

    void publishExperience(BizExperience experience);

    void updateLikeCount(Long experienceId, Integer delta);

    void updateCollectCount(Long experienceId, Integer delta);

    BizExperience getExperienceDetail(Long experienceId);

    boolean isUserLiked(Long experienceId, Long userId);

    boolean isUserCollected(Long experienceId, Long userId);

    Map<String, Object> getExperienceDetailWithStatus(Long experienceId, Long userId);

    PageResult<BizExperience> getMyCollects(Long userId, Integer page, Integer size);

    // ==================== 管理员审核方法 ====================

    /**
     * ✅ 分页查询经验（管理员审核用）
     */
    PageResult<BizExperience> getExperiencePageForAdmin(Integer page, Integer size, String status);

    /**
     * ✅ 获取审核统计
     */
    Map<String, Object> getAuditStats();

    /**
     * ✅ 审核经验（统一方法）
     */
    void auditExperience(Long experienceId, String action, String reason, Long adminId);

    /**
     * ✅ 记录管理员操作
     */
    void logAdminOperation(Long adminId, String operation, Long targetId);

    /**
     * ✅ 待审核经验列表（兼容旧方法）
     */
    PageResult<BizExperience> getPendingExperiences(Integer page, Integer size);

    /**
     * ✅ 已审核经验列表（兼容旧方法）
     */
    PageResult<BizExperience> getAuditedExperiences(Integer page, Integer size, String status);
}
