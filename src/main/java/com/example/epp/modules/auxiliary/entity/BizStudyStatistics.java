package com.example.epp.modules.auxiliary.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("biz_study_statistics")
public class BizStudyStatistics {
    @TableId(type = IdType.AUTO)
    private Long statId;
    private Long userId;
    private LocalDate statDate;
    private Integer studyMinutes;
    private Integer questionsCompleted;
    private Double accuracyRate;
    private Integer wrongQuestions;
    private String studyType; // video/exercise/review

    @TableField(fill = FieldFill.INSERT)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;
}

