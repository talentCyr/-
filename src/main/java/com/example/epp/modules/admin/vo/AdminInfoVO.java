package com.example.epp.modules.admin.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class AdminInfoVO {
    private Long adminId;
    private String username;
    private String nickname;
    private String email;
    private String role;
    private LocalDateTime lastLoginTime;
}

