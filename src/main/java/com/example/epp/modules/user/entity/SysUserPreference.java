package com.example.epp.modules.user.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

@Data
@TableName("sys_user_preference")
public class SysUserPreference {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String targetExamType;
    private String learningStyle;
    private Integer notificationEnabled;
    private String themeMode;
}
