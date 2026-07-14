package com.example.epp.modules.checkin.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("biz_checkin_record")
public class BizCheckinRecord {
    @TableId(type = IdType.AUTO)
    private Long recordId;
    private Long userId;
    private LocalDate checkinDate;
    private Integer points;
    @TableField(fill = FieldFill.INSERT)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
}

