package com.example.epp.modules.auxiliary.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("biz_review_schedule")
public class BizReviewSchedule {
    @TableId(type = IdType.AUTO)
    private Long scheduleId;
    private Long userId;
    private Long questionId;
    private Integer reviewRound;
    private LocalDate reviewDate;
    private String reviewStatus;
    private LocalDateTime actualReviewTime;
    private LocalDate nextReviewDate;
}
