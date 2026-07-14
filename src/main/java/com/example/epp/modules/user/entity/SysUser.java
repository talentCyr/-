package com.example.epp.modules.user.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("sys_user")
public class SysUser {
    @TableId(type = IdType.AUTO)
    private Long userId;
    private String username;
    private String email;
    private String phone;
    private String passwordHash;
    private String nickname;
    private String avatarUrl;
    private Integer userLevel;
    private Integer totalPoints;
    private Integer realNameStatus;
    private Integer accountStatus;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
