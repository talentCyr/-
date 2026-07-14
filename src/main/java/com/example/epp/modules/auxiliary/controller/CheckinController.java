//package com.example.epp.modules.auxiliary.controller;
//
//import com.example.epp.common.result.Result;
//import com.example.epp.modules.auxiliary.entity.BizDailyCheckin;
//import com.example.epp.modules.auxiliary.entity.BizCheckinReward;
//import com.example.epp.modules.checkin.service.CheckinService;
//import com.example.epp.modules.auxiliary.vo.CheckinVO;
//import com.example.epp.modules.auxiliary.vo.CheckinStreakVO;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.security.core.annotation.AuthenticationPrincipal;
//import org.springframework.web.bind.annotation.*;
//
//import java.time.LocalDate;
//import java.util.List;
//import java.util.Map;
//
//@RestController
//@RequestMapping("/auxiliary/checkin")
//public class CheckinController {
//
//    @Autowired
//    private CheckinService checkinService;
//
//    // 今日打卡
//    @PostMapping
//    public Result<CheckinVO> checkin(@RequestBody BizDailyCheckin checkinData,
//                                     @AuthenticationPrincipal Long userId) {
//        Long finalUserId = userId != null ? userId : 1L;
//        CheckinVO vo = checkinService.checkin(finalUserId, checkinData);
//        return Result.success(vo);
//    }
//
//    // 检查今日是否已打卡
//    @GetMapping("/today")
//    public Result<Boolean> hasCheckedInToday(@AuthenticationPrincipal Long userId) {
//        Long finalUserId = userId != null ? userId : 1L;
//        boolean hasCheckedIn = checkinService.hasCheckedIn(finalUserId, LocalDate.now());
//        return Result.success(hasCheckedIn);
//    }
//
//    // 获取连续打卡信息
//    @GetMapping("/streak")
//    public Result<CheckinStreakVO> getStreakInfo(@AuthenticationPrincipal Long userId) {
//        Long finalUserId = userId != null ? userId : 1L;
//        CheckinStreakVO vo = checkinService.getStreakInfo(finalUserId);
//        return Result.success(vo);
//    }
//
//    // 获取打卡激励列表
//    @GetMapping("/rewards")
//    public Result<List<BizCheckinReward>> getRewards() {
//        List<BizCheckinReward> rewards = checkinService.getRewards();
//        return Result.success(rewards);
//    }
//
//    // 获取打卡历史
//    @GetMapping("/history")
//    public Result<List<BizDailyCheckin>> getCheckinHistory(
//            @RequestParam(defaultValue = "1") Integer page,
//            @RequestParam(defaultValue = "30") Integer size,
//            @AuthenticationPrincipal Long userId) {
//        Long finalUserId = userId != null ? userId : 1L;
//        List<BizDailyCheckin> history = checkinService.getCheckinHistory(finalUserId, page, size);
//        return Result.success(history);
//    }
//
//    // 获取打卡统计
//    @GetMapping("/stats")
//    public Result<Map<String, Object>> getCheckinStats(@AuthenticationPrincipal Long userId) {
//        Long finalUserId = userId != null ? userId : 1L;
//        Map<String, Object> stats = checkinService.getCheckinStats(finalUserId);
//        return Result.success(stats);
//    }
//
//    // 获取本月打卡日历
//    @GetMapping("/calendar")
//    public Result<List<Integer>> getCheckinCalendar(
//            @RequestParam(required = false) Integer month,
//            @AuthenticationPrincipal Long userId) {
//        Long finalUserId = userId != null ? userId : 1L;
//        LocalDate targetDate = month != null ?
//                LocalDate.now().withMonth(month) : LocalDate.now();
//
//        LocalDate monthStart = targetDate.withDayOfMonth(1);
//        LocalDate monthEnd = targetDate.withDayOfMonth(targetDate.lengthOfMonth());
//
//        List<BizDailyCheckin> checkins = checkinService.getCheckinHistory(finalUserId, 1, 100);
//        List<Integer> checkinDays = checkins.stream()
//                .filter(c -> c.getCheckinDate().getMonth().equals(targetDate.getMonth()))
//                .map(c -> c.getCheckinDate().getDayOfMonth())
//                .toList();
//
//        return Result.success(checkinDays);
//    }
//}

