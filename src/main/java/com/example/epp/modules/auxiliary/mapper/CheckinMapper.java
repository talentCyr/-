package com.example.epp.modules.auxiliary.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.epp.modules.auxiliary.entity.BizDailyCheckin;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import java.time.LocalDate;
import java.util.List;

@Mapper
public interface CheckinMapper extends BaseMapper<BizDailyCheckin> {

    @Select("SELECT * FROM biz_daily_checkin WHERE user_id = #{userId} AND checkin_date = #{date}")
    BizDailyCheckin selectByUserAndDate(Long userId, LocalDate date);

    @Select("SELECT * FROM biz_daily_checkin WHERE user_id = #{userId} ORDER BY checkin_date DESC LIMIT #{limit}")
    List<BizDailyCheckin> selectRecentCheckins(Long userId, Integer limit);
}

