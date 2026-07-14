package com.example.epp.utils;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/**
 * 艾宾浩斯遗忘曲线工具类
 * 复习阶段间隔：5 分钟、30 分钟、12 小时、1 天、2 天、4 天、7 天、15 天
 */
public class EbbinghausUtil {

    // 复习阶段间隔（分钟）
    private static final int[] REVIEW_INTERVALS = {
            5,      // 阶段 1: 5 分钟后
            30,     // 阶段 2: 30 分钟后
            720,    // 阶段 3: 12 小时后
            1440,   // 阶段 4: 1 天后
            2880,   // 阶段 5: 2 天后
            5760,   // 阶段 6: 4 天后
            10080,  // 阶段 7: 7 天后
            21600   // 阶段 8: 15 天后
    };

    // 各阶段记忆保留率（估算值）
    private static final double[] RETENTION_RATES = {
            100.0,  // 刚学习
            58.2,   // 20 分钟后
            44.2,   // 1 小时后
            35.8,   // 9 小时后
            33.7,   // 1 天后
            27.8,   // 2 天后
            25.4,   // 6 天后
            21.1    // 31 天后
    };

    /**
     * 计算下次复习时间
     * @param lastReviewTime 最后复习时间
     * @param reviewStage 当前复习阶段
     * @return 下次复习时间
     */
    public static LocalDateTime calculateNextReviewTime(LocalDateTime lastReviewTime, int reviewStage) {
        if (lastReviewTime == null) {
            return LocalDateTime.now();
        }

        int intervalMinutes = getReviewInterval(reviewStage);
        return lastReviewTime.plusMinutes(intervalMinutes);
    }

    /**
     * 获取复习阶段间隔（分钟）
     */
    public static int getReviewInterval(int reviewStage) {
        if (reviewStage < 0 || reviewStage >= REVIEW_INTERVALS.length) {
            return REVIEW_INTERVALS[0];
        }
        return REVIEW_INTERVALS[reviewStage];
    }

    /**
     * 计算记忆保留率
     * @param lastReviewTime 最后复习时间
     * @return 记忆保留率 (0-100)
     */
    public static double calculateRetentionRate(LocalDateTime lastReviewTime) {
        if (lastReviewTime == null) {
            return 100.0;
        }

        long minutesElapsed = ChronoUnit.MINUTES.between(lastReviewTime, LocalDateTime.now());

        // 根据经过的时间估算保留率
        if (minutesElapsed <= 20) {
            return 100.0;
        } else if (minutesElapsed <= 60) {
            return 58.2;
        } else if (minutesElapsed <= 540) {
            return 44.2;
        } else if (minutesElapsed <= 1440) {
            return 35.8;
        } else if (minutesElapsed <= 2880) {
            return 33.7;
        } else if (minutesElapsed <= 8640) {
            return 27.8;
        } else if (minutesElapsed <= 44640) {
            return 25.4;
        } else {
            return 21.1;
        }
    }

    /**
     * 判断是否需要复习
     * @param nextReviewTime 下次复习时间
     * @return 是否需要复习
     */
    public static boolean isDueForReview(LocalDateTime nextReviewTime) {
        if (nextReviewTime == null) {
            return true;
        }
        return !LocalDateTime.now().isBefore(nextReviewTime);
    }

    /**
     * 获取复习阶段描述
     */
    public static String getStageDescription(int stage) {
        String[] descriptions = {
                "首次学习",
                "5 分钟后复习",
                "30 分钟后复习",
                "12 小时后复习",
                "1 天后复习",
                "2 天后复习",
                "4 天后复习",
                "7 天后复习",
                "15 天后复习"
        };
        if (stage >= 0 && stage < descriptions.length) {
            return descriptions[stage];
        }
        return "未知阶段";
    }
}