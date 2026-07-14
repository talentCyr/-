package com.example.epp.modules.auxiliary.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("biz_wrong_question")
public class BizWrongQuestion {
    @TableId(type = IdType.AUTO)
    private Long questionId;
    private Long userId;
    private String subject;
    private String questionContent;
    private String userAnswer;
    private String correctAnswer;
    private String analysis;
    private String masteryLevel;
    private Integer reviewCount;
    private LocalDateTime lastReviewTime;
    private String errorReason;
    private String tags;
    private String imageUrls;

    // ✅ 新增：AI 分析
    private String aiAnalysis;
    private String aiSuggestions;
    private String knowledgePoints;

    // ✅ 新增字段
    private Integer isPublished;          // 是否已发布 (0/1)
    private LocalDateTime publishTime;    // 发布时间
    private LocalDateTime nextReviewTime; // 下次复习时间
    private Integer reviewStage;          // 复习阶段 (0-7)

    @TableField(fill = FieldFill.INSERT)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;
}

