package com.example.epp.modules.user.controller;

import com.example.epp.common.result.Result;
import com.example.epp.modules.user.service.UserHomeService;
import com.example.epp.modules.user.vo.UserHomeVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/user/home")
public class UserHomeController {

    @Autowired
    private UserHomeService userHomeService;

    @GetMapping("/stats")
    public Result<UserHomeVO> getUserHomeStats(@AuthenticationPrincipal Long userId) {
        Long finalUserId = userId != null ? userId : 1L;
        UserHomeVO stats = userHomeService.getUserHomeStats(finalUserId);
        return Result.success(stats);
    }

    @GetMapping("/recent-activity")
    public Result<Map<String, Object>> getRecentActivity(@AuthenticationPrincipal Long userId) {
        Long finalUserId = userId != null ? userId : 1L;
        Map<String, Object> activity = userHomeService.getRecentActivity(finalUserId);
        return Result.success(activity);
    }
}

