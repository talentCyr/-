package com.example.epp.modules.auxiliary.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

/**
 * 签到激励实体类
 */
@Data
@TableName("biz_checkin_reward")
public class BizCheckinReward {

    @TableId(type = IdType.AUTO)
    private Integer rewardId;

    private Integer streakDays;

    private String rewardType;

    private Integer rewardValue;

    private String rewardName;

    private String rewardIcon;

    private String description;

    private Integer isActive;
}