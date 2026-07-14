package com.example.epp.modules.auxiliary.vo;

import lombok.Data;
import java.time.LocalDate;

/**
 * 连续签到信息 VO
 */
@Data
public class CheckinStreakVO {

    private Integer currentStreak;

    private Integer maxStreak;

    private Integer totalCheckins;

    private LocalDate lastCheckinDate;

    private Integer nextRewardDays;

    private Boolean hasCheckedInToday;
}

