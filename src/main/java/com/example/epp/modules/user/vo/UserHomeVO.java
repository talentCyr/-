package com.example.epp.modules.user.vo;

import lombok.Data;

@Data
public class UserHomeVO {
    private Integer totalPlans;
    private Integer ongoingPlans;
    private Integer totalExperiences;
    private Integer totalLikes;
    private Integer totalCollects;
    private Integer continuousDays;
    private Integer totalPoints;
}

