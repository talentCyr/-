package com.example.epp.modules.ai.vo;

import lombok.Data;

@Data
public class AiPlanRequest {
    private Long userId;
    private Integer categoryId;
    private String categoryName;
    private String targetScore;
    private String baseLevel;
    private Integer days;
    private Double dailyHours;
    private String prompt;
}
