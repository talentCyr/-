package com.example.epp.modules.ai.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * AI 生成记录实体类
 * 对应数据库表：biz_ai_plan_record
 */
@Data
@TableName("biz_ai_plan_record")
public class BizAiPlanRecord {

    /**
     * 记录 ID（主键）
     */
    @TableId(type = IdType.AUTO)
    private Long recordId;

    /**
     * 用户 ID（外键）
     */
    private Long userId;

    /**
     * 关联计划 ID（外键）
     */
    private Long planId;

    /**
     * 用户输入的提示词
     */
    private String promptText;

    /**
     * AI 生成的原始响应
     */
    private String aiResponse;

    /**
     * 解析后的计划结构（JSON）
     */
    private String planStructure;

    // ✅ 新增：大模型分析建议
    private String aiAnalysis;

    /**
     * 使用的 AI 模型名称
     */
    private String modelName;

    /**
     * 消耗的 Token 数
     */
    private Integer tokenUsed;

    /**
     * 状态（success/failed）
     */
    private String status;

    /**
     * 错误信息
     */
    private String errorMessage;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
}


