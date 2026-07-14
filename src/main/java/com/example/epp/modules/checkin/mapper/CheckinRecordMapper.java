package com.example.epp.modules.checkin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.epp.modules.auxiliary.entity.BizDailyCheckin;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import java.time.LocalDate;

/**
 * 签到记录 Mapper
 */
@Mapper
public interface CheckinRecordMapper extends BaseMapper<BizDailyCheckin> {

    /**
     * 查询用户指定日期的签到次数
     */
    @Select("SELECT COUNT(*) FROM biz_daily_checkin WHERE user_id = #{userId} AND checkin_date = #{date}")
    Integer countByUserAndDate(Long userId, LocalDate date);

    /**
     * 查询用户总签到次数
     */
    @Select("SELECT COUNT(*) FROM biz_daily_checkin WHERE user_id = #{userId}")
    Integer countByUser(Long userId);
}
