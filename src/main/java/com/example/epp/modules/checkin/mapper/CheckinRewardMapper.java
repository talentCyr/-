package com.example.epp.modules.checkin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.epp.modules.auxiliary.entity.BizCheckinReward;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 签到激励 Mapper
 */
@Mapper
public interface CheckinRewardMapper extends BaseMapper<BizCheckinReward> {

    /**
     * ✅ 查询所有启用的激励
     */
    @Select("SELECT * FROM biz_checkin_reward WHERE is_active = 1 ORDER BY streak_days ASC")
    List<BizCheckinReward> selectActiveRewards();

    /**
     * ✅ 根据连续天数查询激励
     */
    @Select("SELECT * FROM biz_checkin_reward WHERE streak_days = #{streakDays} AND is_active = 1")
    BizCheckinReward selectByStreakDays(Integer streakDays);

    /**
     * ✅ 查询用户可领取的激励
     */
    @Select("""
        SELECT r.* FROM biz_checkin_reward r
        INNER JOIN biz_checkin_streak s ON r.user_id = s.user_id
        WHERE s.current_streak >= r.streak_days 
        AND r.is_active = 1
        ORDER BY r.streak_days ASC
        """)
    List<BizCheckinReward> selectUserAvailableRewards(Long userId);
}

