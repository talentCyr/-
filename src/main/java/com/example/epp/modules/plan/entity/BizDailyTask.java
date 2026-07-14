package com.example.epp.modules.plan.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("biz_daily_task")
public class BizDailyTask {
    @TableId(type = IdType.AUTO)
    private Long taskId;
    private Long planId;
    private Long userId;
    private LocalDate taskDate;
    private String taskName;
    private String taskDescription;
    private String taskType;
    private Integer estimatedMinutes;
    private String status;
    private LocalDateTime completedAt;
    private Long checkinId;

    @TableField(fill = FieldFill.INSERT)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;
}
