package com.example.epp.modules.checkin.service;

import com.example.epp.modules.auxiliary.entity.BizDailyCheckin;
import com.example.epp.modules.auxiliary.entity.BizCheckinReward;
import com.example.epp.modules.auxiliary.vo.CheckinVO;
import com.example.epp.modules.auxiliary.vo.CheckinStreakVO;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 签到服务接口
 */
public interface CheckinService {

    /**
     * ✅ 获取用户签到统计
     */
    Map<String, Object> getCheckinStats(Long userId);

    /**
     * ✅ 获取连续签到天数
     */
    Integer getContinuousDays(Long userId);

    /**
     * ✅ 今日是否已签到
     */
    boolean hasCheckedInToday(Long userId);

    /**
     * ✅ 签到（简化版）
     */
    Map<String, Object> checkin(Long userId);

    // ==================== 控制器需要的方法 ====================

    /**
     * ✅ 签到（完整版，返回 VO）
     */
    CheckinVO checkin(Long userId, BizDailyCheckin checkinData);

    /**
     * ✅ 检查指定日期是否已签到
     */
    boolean hasCheckedIn(Long userId, LocalDate date);

    /**
     * ✅ 获取连续签到信息（返回 VO）
     */
    CheckinStreakVO getStreakInfo(Long userId);

    /**
     * ✅ 获取签到激励列表
     */
    List<BizCheckinReward> getRewards();

    /**
     * ✅ 获取签到历史
     */
    List<BizDailyCheckin> getCheckinHistory(Long userId, Integer page, Integer size);

    /**
     * ✅ 获取本月签到日历
     */
    List<Integer> getCheckinCalendar(Long userId, Integer month);
}

