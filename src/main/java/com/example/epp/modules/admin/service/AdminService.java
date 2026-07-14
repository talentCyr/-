package com.example.epp.modules.admin.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.epp.modules.admin.dto.AdminLoginDTO;
import com.example.epp.modules.admin.entity.SysAdmin;
import com.example.epp.modules.admin.vo.AdminInfoVO;

public interface AdminService {
    /**
     * 管理员登录
     */
    String login(String username, String password);

    /**
     * 获取管理员信息
     */
    SysAdmin getAdminInfo(Long adminId);

    /**
     * 管理员登出
     */
    void logout(Long adminId);

    /**
     * ✅ 新增：从 Token 中获取管理员 ID
     */
    Long getAdminIdByToken(String token);
}

