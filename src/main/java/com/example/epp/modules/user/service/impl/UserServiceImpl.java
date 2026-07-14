package com.example.epp.modules.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.epp.modules.user.dto.LoginDTO;
import com.example.epp.modules.user.entity.SysUser;
import com.example.epp.modules.user.mapper.UserMapper;
import com.example.epp.modules.user.service.UserService;
import com.example.epp.modules.user.vo.UserInfoVO;
import com.example.epp.modules.checkin.service.CheckinService;  // ✅ 新增导入
import com.example.epp.modules.experience.mapper.ExperienceMapper;  // ✅ 新增导入
import com.example.epp.modules.plan.mapper.PlanMapper;  // ✅ 新增导入
import com.example.epp.utils.JwtUtils;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 用户 Service 实现类
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, SysUser> implements UserService {

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private PlanMapper planMapper;  // ✅ 新增

    @Autowired
    private ExperienceMapper experienceMapper;  // ✅ 新增

    @Autowired
    private CheckinService checkinService;  // ✅ 新增

    @PostConstruct
    public void initTestUser() {
        SysUser testUser = this.getOne(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, "test")
        );
        if (testUser == null) {
            SysUser user = new SysUser();
            user.setUsername("test");
            user.setPasswordHash(passwordEncoder.encode("test123"));
            user.setNickname("测试用户");
            user.setEmail("test@example.com");
            user.setUserLevel(1);
            user.setTotalPoints(0);
            user.setAccountStatus(1);
            user.setRealNameStatus(0);
            this.save(user);
            System.out.println("✅ 测试用户已创建：test / test123");
        }
    }

    // ==================== 前台用户方法 ====================

    @Override
    public String login(LoginDTO loginDTO) {
        System.out.println("🔑 用户登录，username: " + loginDTO.getUsername());

        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getUsername, loginDTO.getUsername())
                .or().eq(SysUser::getEmail, loginDTO.getUsername())
                .or().eq(SysUser::getPhone, loginDTO.getUsername());
        SysUser user = this.getOne(wrapper);

        if (user == null) {
            System.out.println("❌ 用户不存在");
            throw new RuntimeException("用户不存在");
        }

        if (!passwordEncoder.matches(loginDTO.getPassword(), user.getPasswordHash())) {
            System.out.println("❌ 密码错误");
            throw new RuntimeException("密码错误");
        }

        if (user.getAccountStatus() != 1) {
            System.out.println("❌ 账号已被冻结");
            throw new RuntimeException("账号已被冻结");
        }

        String token = jwtUtils.generateToken(user.getUserId());
        System.out.println("✅ Token 生成成功");

        return token;
    }

    @Override
    public UserInfoVO getUserInfo(Long userId) {
        SysUser user = this.getById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        UserInfoVO vo = new UserInfoVO();
        BeanUtils.copyProperties(user, vo);
        return vo;
    }

    @Override
    @Transactional
    public void register(SysUser user) {
        System.out.println("📝 用户注册，username: " + user.getUsername());

        // 1. 检查用户名是否存在
        LambdaQueryWrapper<SysUser> usernameWrapper = new LambdaQueryWrapper<>();
        usernameWrapper.eq(SysUser::getUsername, user.getUsername());
        if (this.count(usernameWrapper) > 0) {
            throw new RuntimeException("用户名已存在");
        }

        // 2. 检查邮箱是否存在
        if (user.getEmail() != null && !user.getEmail().isEmpty()) {
            LambdaQueryWrapper<SysUser> emailWrapper = new LambdaQueryWrapper<>();
            emailWrapper.eq(SysUser::getEmail, user.getEmail());
            if (this.count(emailWrapper) > 0) {
                throw new RuntimeException("邮箱已被注册");
            }
        }

        // 3. 检查手机号是否存在
        if (user.getPhone() != null && !user.getPhone().isEmpty()) {
            LambdaQueryWrapper<SysUser> phoneWrapper = new LambdaQueryWrapper<>();
            phoneWrapper.eq(SysUser::getPhone, user.getPhone());
            if (this.count(phoneWrapper) > 0) {
                throw new RuntimeException("手机号已被注册");
            }
        }

        // 4. 密码加密
        String rawPassword = user.getPasswordHash();
        if (rawPassword == null || rawPassword.isEmpty()) {
            throw new RuntimeException("密码不能为空");
        }
        user.setPasswordHash(passwordEncoder.encode(rawPassword));

        // 5. 设置默认值
        user.setUserLevel(1);
        user.setTotalPoints(0);
        user.setAccountStatus(1);
        user.setRealNameStatus(0);

        // 6. 保存用户
        this.save(user);
        System.out.println("✅ 用户注册成功：" + user.getUsername());
    }

    @Override
    @Transactional
    public void updateProfile(Long userId, SysUser user) {
        user.setUserId(userId);
        user.setPasswordHash(null);
        this.updateById(user);
    }

    @Override
    public Long getUserIdByToken(String token) {
        try {
            return jwtUtils.getUserIdFromToken(token);
        } catch (Exception e) {
            throw new RuntimeException("Token 无效或已过期");
        }
    }

    @Override
    public void logout(Long userId) {
        System.out.println("用户登出：" + userId);
    }

    // ==================== 管理员管理方法 ====================

    @Override
    public Page<SysUser> getUserPageForAdmin(Integer page, Integer size, String username, Integer status) {
        System.out.println("🔍 管理员查询用户，username: " + username + ", status: " + status);

        Page<SysUser> pageParam = new Page<>(page, size);

        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();

        // 按用户名模糊查询
        if (username != null && !username.isEmpty()) {
            wrapper.like(SysUser::getUsername, username);
        }

        // 按状态过滤
        if (status != null) {
            wrapper.eq(SysUser::getAccountStatus, status);
        }

        wrapper.orderByDesc(SysUser::getCreatedAt);

        Page<SysUser> result = this.page(pageParam, wrapper);

        System.out.println("📊 查询结果总数：" + result.getTotal());
        System.out.println("📊 当前页记录数：" + result.getRecords().size());

        return result;
    }

    @Override
    @Transactional
    public void updateUserStatus(Long userId, Integer status) {
        System.out.println("🔧 更新用户状态，userId: " + userId + ", status: " + status);

        SysUser user = this.getById(userId);
        if (user == null) {
            System.out.println("❌ 用户不存在");
            throw new RuntimeException("用户不存在");
        }

        user.setAccountStatus(status);
        user.setUpdatedAt(LocalDateTime.now());
        this.updateById(user);

        System.out.println("✅ 更新成功");
    }

    @Override
    public Map<String, Object> getUserStats() {
        System.out.println("📊 获取用户统计");

        Map<String, Object> stats = new HashMap<>();

        // 用户总数
        Long totalCount = this.count(null);
        stats.put("total", totalCount);
        System.out.println("👥 用户总数：" + totalCount);

        // 正常用户数
        LambdaQueryWrapper<SysUser> activeWrapper = new LambdaQueryWrapper<>();
        activeWrapper.eq(SysUser::getAccountStatus, 1);
        Long activeCount = this.count(activeWrapper);
        stats.put("active", activeCount);
        System.out.println("✅ 正常用户：" + activeCount);

        // 冻结用户数
        LambdaQueryWrapper<SysUser> frozenWrapper = new LambdaQueryWrapper<>();
        frozenWrapper.eq(SysUser::getAccountStatus, 0);
        Long frozenCount = this.count(frozenWrapper);
        stats.put("frozen", frozenCount);
        System.out.println("❌ 冻结用户：" + frozenCount);

        // 今日新增用户数
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        LocalDateTime todayEnd = todayStart.plusDays(1);
        LambdaQueryWrapper<SysUser> todayWrapper = new LambdaQueryWrapper<>();
        todayWrapper.ge(SysUser::getCreatedAt, todayStart)
                .lt(SysUser::getCreatedAt, todayEnd);
        Long todayCount = this.count(todayWrapper);
        stats.put("todayNew", todayCount);
        System.out.println("📈 今日新增：" + todayCount);

        return stats;
    }

    /**
     * ✅ 获取用户统计信息（真实数据 - 非硬编码）
     */
    @Override
    public Map<String, Object> getUserStats(Long userId) {
        System.out.println("========================================");
        System.out.println("📊 获取用户统计，userId: " + userId);

        Map<String, Object> stats = new HashMap<>();

        // 1. 总计划数（从 plan 表查询）
        LambdaQueryWrapper<com.example.epp.modules.plan.entity.BizStudyPlan> planWrapper =
                new LambdaQueryWrapper<>();
        planWrapper.eq(com.example.epp.modules.plan.entity.BizStudyPlan::getUserId, userId);
        Long totalPlans = planMapper.selectCount(planWrapper);
        stats.put("totalPlans", totalPlans != null ? totalPlans : 0);
        System.out.println("📋 总计划数：" + totalPlans);

        // 2. 进行中的计划数
        LambdaQueryWrapper<com.example.epp.modules.plan.entity.BizStudyPlan> ongoingWrapper =
                new LambdaQueryWrapper<>();
        ongoingWrapper.eq(com.example.epp.modules.plan.entity.BizStudyPlan::getUserId, userId)
                .eq(com.example.epp.modules.plan.entity.BizStudyPlan::getPlanStatus, "ongoing");
        Long ongoingPlans = planMapper.selectCount(ongoingWrapper);
        stats.put("ongoingPlans", ongoingPlans != null ? ongoingPlans : 0);
        System.out.println("📋 进行中计划：" + ongoingPlans);

        // 3. 总经验数（从 experience 表查询）
        LambdaQueryWrapper<com.example.epp.modules.experience.entity.BizExperience> expWrapper =
                new LambdaQueryWrapper<>();
        expWrapper.eq(com.example.epp.modules.experience.entity.BizExperience::getUserId, userId);
        Long totalExperiences = experienceMapper.selectCount(expWrapper);
        stats.put("totalExperiences", totalExperiences != null ? totalExperiences : 0);
        System.out.println("📄 总经验数：" + totalExperiences);

        // 4. 连续学习天数（从签到表查询 - 真实数据！）
        Integer continuousDays = checkinService.getContinuousDays(userId);
        stats.put("continuousDays", continuousDays);
        System.out.println("🔥 连续学习天数：" + continuousDays);

        // 5. 总积分（从用户表获取）
        SysUser user = this.getById(userId);
        Integer totalPoints = user != null ? user.getTotalPoints() : 0;
        stats.put("totalPoints", totalPoints);
        System.out.println("💰 总积分：" + totalPoints);

        System.out.println("========================================");
        System.out.println("📊 统计数据：" + stats);

        return stats;
    }

    @Override
    public Integer getContinuousDays(Long userId) {
        // TODO: 实现连续学习天数计算逻辑
        // 可以从签到表查询连续签到天数
        return 7; // 临时返回
    }
}
