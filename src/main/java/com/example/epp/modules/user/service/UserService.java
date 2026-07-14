package com.example.epp.modules.user.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.epp.modules.user.dto.LoginDTO;
import com.example.epp.modules.user.entity.SysUser;
import com.example.epp.modules.user.vo.UserInfoVO;

import java.util.Map;

/**
 * 用户服务接口
 */
public interface UserService extends IService<SysUser> {

    // ==================== 前台用户方法 ====================

    /**
     * 用户登录
     */
    String login(LoginDTO loginDTO);

    /**
     * 获取用户信息
     */
    UserInfoVO getUserInfo(Long userId);

    /**
     * 用户注册
     */
    void register(SysUser user);

    /**
     * 更新用户资料
     */
    void updateProfile(Long userId, SysUser user);

    /**
     * 从 Token 中获取用户 ID
     */
    Long getUserIdByToken(String token);

    /**
     * 用户登出
     */
    void logout(Long userId);

    // ==================== 管理员管理方法 ====================

    /**
     * ✅ 分页查询用户（管理员用）
     */
    Page<SysUser> getUserPageForAdmin(Integer page, Integer size, String username, Integer status);

    /**
     * ✅ 更新用户状态
     */
    void updateUserStatus(Long userId, Integer status);

    /**
     * ✅ 获取用户统计
     */
    Map<String, Object> getUserStats();
    /**
     * ✅ 获取用户统计信息
     */
    Map<String, Object> getUserStats(Long userId);

    /**
     * ✅ 获取连续学习天数
     */
    Integer getContinuousDays(Long userId);
}
