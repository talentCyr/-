package com.example.epp.modules.auxiliary.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 每日签到记录实体类
 */
@Data
@TableName("biz_daily_checkin")
public class BizDailyCheckin {

    @TableId(type = IdType.AUTO)
    private Long checkinId;

    private Long userId;

    private LocalDate checkinDate;

    private LocalDateTime checkinTime;

    private Integer studyDuration;

    private Integer taskCompleted;

    private String mood;

    private String note;

    private Integer pointsEarned;

    @TableField(fill = FieldFill.INSERT)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
}