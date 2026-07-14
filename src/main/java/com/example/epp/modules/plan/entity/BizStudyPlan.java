package com.example.epp.modules.plan.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("biz_study_plan")
public class BizStudyPlan {
    @TableId(type = IdType.AUTO)
    private Long planId;
    private Long userId;
    private Integer categoryId;
    private String planName;
    private String targetScore;

    // ✅ 添加日期格式注解
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate startDate;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate endDate;

    private Double dailyHours;
    private String baseLevel;
    private String planStructure;
    private String planStatus;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;
}
