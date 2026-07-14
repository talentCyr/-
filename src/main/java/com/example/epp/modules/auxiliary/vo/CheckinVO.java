package com.example.epp.modules.auxiliary.vo;

import lombok.Data;
import java.time.LocalDate;

/**
 * 签到响应 VO
 */
@Data
public class CheckinVO {

    private Boolean success;

    private String message;

    private Integer points;

    private Integer continuousDays;

    private Integer totalCheckins;

    private LocalDate checkinDate;

    private Integer nextRewardDays;
}

