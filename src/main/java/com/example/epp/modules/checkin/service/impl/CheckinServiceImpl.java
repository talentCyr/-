package com.example.epp.modules.checkin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.epp.modules.auxiliary.entity.BizDailyCheckin;
import com.example.epp.modules.auxiliary.entity.BizCheckinReward;
import com.example.epp.modules.checkin.entity.BizCheckinStreak;
import com.example.epp.modules.checkin.mapper.CheckinRecordMapper;
import com.example.epp.modules.checkin.mapper.CheckinStreakMapper;
import com.example.epp.modules.checkin.mapper.CheckinRewardMapper;  // ✅ 新增导入
import com.example.epp.modules.checkin.service.CheckinService;
import com.example.epp.modules.auxiliary.vo.CheckinVO;
import com.example.epp.modules.auxiliary.vo.CheckinStreakVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 签到服务实现类
 */
@Service
public class CheckinServiceImpl extends ServiceImpl<CheckinRecordMapper, BizDailyCheckin>
        implements CheckinService {

    @Autowired
    private CheckinRecordMapper checkinRecordMapper;

    @Autowired
    private CheckinStreakMapper checkinStreakMapper;

    @Autowired
    private CheckinRewardMapper checkinRewardMapper;  // ✅ 新增注入

    // ==================== 基础方法 ====================

    @Override
    public Map<String, Object> getCheckinStats(Long userId) {
        System.out.println("📊 获取签到统计，userId: " + userId);

        Map<String, Object> stats = new HashMap<>();

        // 1. 连续签到天数
        Integer currentStreak = checkinStreakMapper.getCurrentStreak(userId);
        stats.put("continuousDays", currentStreak != null ? currentStreak : 0);

        // 2. 总签到次数
        Integer totalCheckins = checkinRecordMapper.countByUser(userId);
        stats.put("totalCheckins", totalCheckins != null ? totalCheckins : 0);

        // 3. 今日是否已签到
        stats.put("hasCheckedInToday", hasCheckedInToday(userId));

        System.out.println("📊 签到统计：" + stats);

        return stats;
    }

    @Override
    public Integer getContinuousDays(Long userId) {
        Integer currentStreak = checkinStreakMapper.getCurrentStreak(userId);
        return currentStreak != null ? currentStreak : 0;
    }

    @Override
    public boolean hasCheckedInToday(Long userId) {
        LocalDate today = LocalDate.now();
        return hasCheckedIn(userId, today);
    }

    @Override
    @Transactional
    public Map<String, Object> checkin(Long userId) {
        System.out.println("✅ 用户签到，userId: " + userId);

        LocalDate today = LocalDate.now();
        Map<String, Object> result = new HashMap<>();

        // 1. 检查今日是否已签到
        if (hasCheckedInToday(userId)) {
            result.put("success", false);
            result.put("message", "今日已签到");
            return result;
        }

        // 2. 创建签到记录
        BizDailyCheckin record = new BizDailyCheckin();
        record.setUserId(userId);
        record.setCheckinDate(today);
        record.setPointsEarned(10);
        record.setCheckinTime(java.time.LocalDateTime.now());
        checkinRecordMapper.insert(record);

        // 3. 更新连续签到统计
        BizCheckinStreak streak = checkinStreakMapper.selectById(userId);
        if (streak == null) {
            streak = new BizCheckinStreak();
            streak.setUserId(userId);
            streak.setCurrentStreak(1);
            streak.setMaxStreak(1);
            streak.setTotalCheckins(1);
            streak.setLastCheckinDate(today);
            checkinStreakMapper.insert(streak);
        } else {
            LocalDate lastDate = streak.getLastCheckinDate();
            if (lastDate != null) {
                long daysBetween = ChronoUnit.DAYS.between(lastDate, today);
                if (daysBetween == 1) {
                    streak.setCurrentStreak(streak.getCurrentStreak() + 1);
                    streak.setMaxStreak(Math.max(streak.getMaxStreak(), streak.getCurrentStreak()));
                } else if (daysBetween > 1) {
                    streak.setCurrentStreak(1);
                }
            }
            streak.setTotalCheckins(streak.getTotalCheckins() + 1);
            streak.setLastCheckinDate(today);
            checkinStreakMapper.updateById(streak);
        }

        result.put("success", true);
        result.put("message", "签到成功");
        result.put("points", 10);
        result.put("continuousDays", streak.getCurrentStreak());

        System.out.println("✅ 签到成功，连续天数：" + streak.getCurrentStreak());

        return result;
    }

    // ==================== 控制器需要的方法 ====================

    @Override
    public CheckinVO checkin(Long userId, BizDailyCheckin checkinData) {
        System.out.println("✅ 用户签到（完整版），userId: " + userId);

        LocalDate today = LocalDate.now();
        CheckinVO vo = new CheckinVO();

        // 1. 检查今日是否已签到
        if (hasCheckedInToday(userId)) {
            vo.setSuccess(false);
            vo.setMessage("今日已签到");
            vo.setPoints(0);
            vo.setContinuousDays(getContinuousDays(userId));
            return vo;
        }

        // 2. 创建签到记录
        BizDailyCheckin record = new BizDailyCheckin();
        record.setUserId(userId);
        record.setCheckinDate(today);
        record.setPointsEarned(10);
        record.setCheckinTime(java.time.LocalDateTime.now());
        record.setNote(checkinData != null ? checkinData.getNote() : null);
        checkinRecordMapper.insert(record);

        // 3. 更新连续签到统计
        BizCheckinStreak streak = checkinStreakMapper.selectById(userId);
        if (streak == null) {
            streak = new BizCheckinStreak();
            streak.setUserId(userId);
            streak.setCurrentStreak(1);
            streak.setMaxStreak(1);
            streak.setTotalCheckins(1);
            streak.setLastCheckinDate(today);
            checkinStreakMapper.insert(streak);
        } else {
            LocalDate lastDate = streak.getLastCheckinDate();
            if (lastDate != null) {
                long daysBetween = ChronoUnit.DAYS.between(lastDate, today);
                if (daysBetween == 1) {
                    streak.setCurrentStreak(streak.getCurrentStreak() + 1);
                    streak.setMaxStreak(Math.max(streak.getMaxStreak(), streak.getCurrentStreak()));
                } else if (daysBetween > 1) {
                    streak.setCurrentStreak(1);
                }
            }
            streak.setTotalCheckins(streak.getTotalCheckins() + 1);
            streak.setLastCheckinDate(today);
            checkinStreakMapper.updateById(streak);
        }

        vo.setSuccess(true);
        vo.setMessage("签到成功");
        vo.setPoints(10);
        vo.setContinuousDays(streak.getCurrentStreak());
        vo.setTotalCheckins(streak.getTotalCheckins());

        System.out.println("✅ 签到成功，连续天数：" + streak.getCurrentStreak());

        return vo;
    }

    @Override
    public boolean hasCheckedIn(Long userId, LocalDate date) {
        Integer count = checkinRecordMapper.countByUserAndDate(userId, date);
        return count != null && count > 0;
    }

    @Override
    public CheckinStreakVO getStreakInfo(Long userId) {
        System.out.println("📊 获取连续签到信息，userId: " + userId);

        BizCheckinStreak streak = checkinStreakMapper.selectById(userId);
        CheckinStreakVO vo = new CheckinStreakVO();

        if (streak != null) {
            vo.setCurrentStreak(streak.getCurrentStreak() != null ? streak.getCurrentStreak() : 0);
            vo.setMaxStreak(streak.getMaxStreak() != null ? streak.getMaxStreak() : 0);
            vo.setTotalCheckins(streak.getTotalCheckins() != null ? streak.getTotalCheckins() : 0);
            vo.setLastCheckinDate(streak.getLastCheckinDate());
            vo.setNextRewardDays(streak.getNextRewardDays() != null ? streak.getNextRewardDays() : 7);
        } else {
            vo.setCurrentStreak(0);
            vo.setMaxStreak(0);
            vo.setTotalCheckins(0);
            vo.setNextRewardDays(7);
        }

        System.out.println("📊 连续签到信息：" + vo);

        return vo;
    }

    @Override
    public List<BizCheckinReward> getRewards() {
        System.out.println("🎁 获取签到激励列表");

        // ✅ 从数据库查询激励列表
        LambdaQueryWrapper<BizCheckinReward> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BizCheckinReward::getIsActive, 1)
                .orderByAsc(BizCheckinReward::getStreakDays);

        List<BizCheckinReward> rewards = checkinRewardMapper.selectList(wrapper);  // ✅ 现在可以使用了

        // 如果数据库没有数据，返回硬编码的测试数据
        if (rewards.isEmpty()) {
            rewards = new ArrayList<>();

            BizCheckinReward reward1 = new BizCheckinReward();
            reward1.setRewardId(1);
            reward1.setStreakDays(7);
            reward1.setRewardValue(50);
            reward1.setRewardName("周坚持奖");
            reward1.setRewardIcon("🏆");
            reward1.setDescription("连续签到 7 天奖励 50 积分");
            reward1.setIsActive(1);
            rewards.add(reward1);

            BizCheckinReward reward2 = new BizCheckinReward();
            reward2.setRewardId(2);
            reward2.setStreakDays(14);
            reward2.setRewardValue(100);
            reward2.setRewardName("半月坚持奖");
            reward2.setRewardIcon("🏅");
            reward2.setDescription("连续签到 14 天奖励 100 积分");
            reward2.setIsActive(1);
            rewards.add(reward2);

            BizCheckinReward reward3 = new BizCheckinReward();
            reward3.setRewardId(3);
            reward3.setStreakDays(30);
            reward3.setRewardValue(300);
            reward3.setRewardName("月坚持奖");
            reward3.setRewardIcon("👑");
            reward3.setDescription("连续签到 30 天奖励 300 积分");
            reward3.setIsActive(1);
            rewards.add(reward3);
        }

        System.out.println("🎁 激励列表数量：" + rewards.size());

        return rewards;
    }

    @Override
    public List<BizDailyCheckin> getCheckinHistory(Long userId, Integer page, Integer size) {
        System.out.println("📋 获取签到历史，userId: " + userId + ", page: " + page + ", size: " + size);

        Page<BizDailyCheckin> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<BizDailyCheckin> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BizDailyCheckin::getUserId, userId)
                .orderByDesc(BizDailyCheckin::getCheckinDate);

        Page<BizDailyCheckin> result = this.page(pageParam, wrapper);

        System.out.println("📋 签到历史数量：" + result.getRecords().size());

        return result.getRecords();
    }

    @Override
    public List<Integer> getCheckinCalendar(Long userId, Integer month) {
        System.out.println("📅 获取签到日历，userId: " + userId + ", month: " + month);

        LocalDate targetDate = month != null ?
                LocalDate.now().withMonth(month) : LocalDate.now();

        LocalDate monthStart = targetDate.withDayOfMonth(1);
        LocalDate monthEnd = targetDate.withDayOfMonth(targetDate.lengthOfMonth());

        LambdaQueryWrapper<BizDailyCheckin> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BizDailyCheckin::getUserId, userId)
                .ge(BizDailyCheckin::getCheckinDate, monthStart)
                .le(BizDailyCheckin::getCheckinDate, monthEnd);

        List<BizDailyCheckin> checkins = this.list(wrapper);

        List<Integer> checkinDays = checkins.stream()
                .map(c -> c.getCheckinDate().getDayOfMonth())
                .collect(Collectors.toList());

        System.out.println("📅 签到天数：" + checkinDays);

        return checkinDays;
    }
}
