package com.example.epp.modules.auxiliary.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 签到连续统计实体类
 */
@Data
@TableName("biz_checkin_streak")
public class BizCheckinStreak {

    @TableId(type = IdType.AUTO)
    private Long streakId;

    private Long userId;

    private Integer currentStreak;

    private Integer maxStreak;

    private Integer totalCheckins;

    private LocalDate lastCheckinDate;

    private Integer nextRewardDays;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;
}

