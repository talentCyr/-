package com.example.epp.modules.experience.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("biz_like_record")
public class BizLikeRecord {
    @TableId(type = IdType.AUTO)
    private Long likeId;
    private String targetType;
    private Long targetId;
    private Long userId;

    @TableField(fill = FieldFill.INSERT)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
}

