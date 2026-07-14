package com.example.epp.modules.user.vo;

import lombok.Data;

@Data
public class UserInfoVO {
    private Long userId;
    private String username;
    private String nickname;
    private String email;
    private String phone;
    private String avatarUrl;
    private Integer userLevel;
    private Integer totalPoints;
}
