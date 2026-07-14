package com.example.epp.modules.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.epp.common.exception.BusinessException;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.epp.modules.admin.dto.AdminLoginDTO;
import com.example.epp.modules.admin.entity.SysAdmin;
import com.example.epp.modules.admin.mapper.AdminMapper;
import com.example.epp.modules.admin.service.AdminService;
import com.example.epp.modules.admin.vo.AdminInfoVO;
import com.example.epp.utils.JwtUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class AdminServiceImpl implements AdminService {

    @Autowired
    private AdminMapper adminMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtils jwtUtils;

    @Override
    public String login(String username, String password) {
        SysAdmin admin = adminMapper.selectByUsername(username);
        if (admin == null) {
            throw new BusinessException("管理员账号不存在");
        }

        // ✅ 如果 status 是整数类型（1=active, 0=inactive）
        if (admin.getStatus() != null && admin.getStatus().equals(1)) {
            // 账号正常，继续
        } else {
            throw new BusinessException("管理员账号已被禁用");
        }

        if (!passwordEncoder.matches(password, admin.getPasswordHash())) {
            throw new BusinessException("密码错误");
        }

        admin.setLastLoginTime(LocalDateTime.now());
        adminMapper.updateById(admin);

        return jwtUtils.generateAdminToken(admin.getAdminId());
    }

    @Override
    public SysAdmin getAdminInfo(Long adminId) {
        SysAdmin admin = adminMapper.selectById(adminId);
        if (admin != null) {
            admin.setPasswordHash(null);
        }
        return admin;
    }

    @Override
    public void logout(Long adminId) {
        System.out.println("管理员登出：" + adminId);
    }

    @Override
    public Long getAdminIdByToken(String token) {
        try {
            return jwtUtils.getUserIdFromToken(token);
        } catch (Exception e) {
            throw new BusinessException("Token 无效或已过期");
        }
    }
}

