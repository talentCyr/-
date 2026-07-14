package com.example.epp.modules.admin.service;

import java.util.Map;

/**
 * 管理员控制台服务接口
 */
public interface AdminDashboardService {

    /**
     * 获取控制台统计数据
     */
    Map<String, Object> getDashboardStats();

    /**
     * 获取待审核经验列表
     */
    Map<String, Object> getPendingExperiences(Integer page, Integer size);

    /**
     * 获取用户增长趋势
     */
    Map<String, Object> getUserGrowth(Integer days);
}
