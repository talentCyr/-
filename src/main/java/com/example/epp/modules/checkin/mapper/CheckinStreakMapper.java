package com.example.epp.modules.checkin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.epp.modules.checkin.entity.BizCheckinStreak;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface CheckinStreakMapper extends BaseMapper<BizCheckinStreak> {

    @Select("SELECT current_streak FROM biz_checkin_streak WHERE user_id = #{userId}")
    Integer getCurrentStreak(Long userId);
}
