package com.example.epp.modules.auxiliary.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.epp.modules.auxiliary.entity.BizStudyStatistics;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDate;
import java.util.List;

/**
 * 学习统计 Mapper 接口
 */
@Mapper
public interface StudyStatisticsMapper extends BaseMapper<BizStudyStatistics> {

    /**
     * 根据用户 ID 查询学习统计列表
     * @param userId 用户 ID
     * @return 学习统计列表
     */
    @Select("SELECT * FROM biz_study_statistics WHERE user_id = #{userId} ORDER BY stat_date DESC")
    List<BizStudyStatistics> selectByUserId(Long userId);

    /**
     * 根据用户 ID 和日期查询学习统计
     * @param userId 用户 ID
     * @param statDate 统计日期
     * @return 学习统计
     */
    @Select("SELECT * FROM biz_study_statistics WHERE user_id = #{userId} AND stat_date = #{statDate}")
    BizStudyStatistics selectByUserIdAndDate(Long userId, LocalDate statDate);

    /**
     * 查询用户指定日期范围内的学习统计
     * @param userId 用户 ID
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 学习统计列表
     */
    @Select("SELECT * FROM biz_study_statistics WHERE user_id = #{userId} AND stat_date BETWEEN #{startDate} AND #{endDate} ORDER BY stat_date ASC")
    List<BizStudyStatistics> selectByDateRange(Long userId, LocalDate startDate, LocalDate endDate);

    /**
     * 查询用户本周的学习统计
     * @param userId 用户 ID
     * @param weekStart 本周开始日期
     * @param weekEnd 本周结束日期
     * @return 学习统计列表
     */
    @Select("SELECT * FROM biz_study_statistics WHERE user_id = #{userId} AND stat_date BETWEEN #{weekStart} AND #{weekEnd} ORDER BY stat_date ASC")
    List<BizStudyStatistics> selectWeekStats(Long userId, LocalDate weekStart, LocalDate weekEnd);

    /**
     * 查询用户本月的学习统计
     * @param userId 用户 ID
     * @param monthStart 本月开始日期
     * @param monthEnd 本月结束日期
     * @return 学习统计列表
     */
    @Select("SELECT * FROM biz_study_statistics WHERE user_id = #{userId} AND stat_date BETWEEN #{monthStart} AND #{monthEnd} ORDER BY stat_date ASC")
    List<BizStudyStatistics> selectMonthStats(Long userId, LocalDate monthStart, LocalDate monthEnd);

    /**
     * 统计用户总学习时长
     * @param userId 用户 ID
     * @return 总学习时长（分钟）
     */
    @Select("SELECT COALESCE(SUM(study_minutes), 0) FROM biz_study_statistics WHERE user_id = #{userId}")
    Integer sumStudyMinutes(Long userId);

    /**
     * 统计用户总做题数
     * @param userId 用户 ID
     * @return 总做题数
     */
    @Select("SELECT COALESCE(SUM(questions_completed), 0) FROM biz_study_statistics WHERE user_id = #{userId}")
    Integer sumQuestionsCompleted(Long userId);

    /**
     * 统计用户连续学习天数
     * @param userId 用户 ID
     * @return 连续学习天数
     */
    @Select("SELECT COUNT(*) FROM (SELECT stat_date FROM biz_study_statistics WHERE user_id = #{userId} AND study_minutes > 0 ORDER BY stat_date DESC) AS t")
    Integer countContinuousDays(Long userId);

    /**
     * 插入或更新学习统计（每日一条）
     * @param userId 用户 ID
     * @param statDate 统计日期
     * @param studyMinutes 学习时长
     * @param questionsCompleted 完成题目数
     * @param accuracyRate 正确率
     * @return 影响行数
     */
    @Insert("INSERT INTO biz_study_statistics (user_id, stat_date, study_minutes, questions_completed, accuracy_rate, created_at, updated_at) " +
            "VALUES (#{userId}, #{statDate}, #{studyMinutes}, #{questionsCompleted}, #{accuracyRate}, NOW(), NOW()) " +
            "ON DUPLICATE KEY UPDATE " +
            "study_minutes = study_minutes + #{studyMinutes}, " +
            "questions_completed = questions_completed + #{questionsCompleted}, " +
            "accuracy_rate = #{accuracyRate}, " +
            "updated_at = NOW()")
    int insertOrUpdate(Long userId, LocalDate statDate, Integer studyMinutes, Integer questionsCompleted, Double accuracyRate);

    /**
     * 更新学习统计
     * @param userId 用户 ID
     * @param statDate 统计日期
     * @param studyMinutes 学习时长
     * @return 影响行数
     */
    @Update("UPDATE biz_study_statistics SET study_minutes = study_minutes + #{studyMinutes}, updated_at = NOW() WHERE user_id = #{userId} AND stat_date = #{statDate}")
    int addStudyMinutes(Long userId, LocalDate statDate, Integer studyMinutes);

    /**
     * 更新做题数
     * @param userId 用户 ID
     * @param statDate 统计日期
     * @param questionsCompleted 完成题目数
     * @return 影响行数
     */
    @Update("UPDATE biz_study_statistics SET questions_completed = questions_completed + #{questionsCompleted}, updated_at = NOW() WHERE user_id = #{userId} AND stat_date = #{statDate}")
    int addQuestionsCompleted(Long userId, LocalDate statDate, Integer questionsCompleted);

    /**
     * 统计用户学习天数（有学习记录的日期数）
     * @param userId 用户 ID
     * @return 学习天数
     */
    @Select("SELECT COUNT(DISTINCT stat_date) FROM biz_study_statistics WHERE user_id = #{userId} AND study_minutes > 0")
    Integer countStudyDays(Long userId);

    /**
     * 查询用户最近的学习统计
     * @param userId 用户 ID
     * @param limit 限制条数
     * @return 学习统计列表
     */
    @Select("SELECT * FROM biz_study_statistics WHERE user_id = #{userId} ORDER BY stat_date DESC LIMIT #{limit}")
    List<BizStudyStatistics> selectRecentStats(Long userId, Integer limit);

    /**
     * 统计用户平均每日学习时长
     * @param userId 用户 ID
     * @return 平均学习时长（分钟）
     */
    @Select("SELECT COALESCE(AVG(study_minutes), 0) FROM biz_study_statistics WHERE user_id = #{userId} AND study_minutes > 0")
    Double avgStudyMinutes(Long userId);

    /**
     * 统计用户平均正确率
     * @param userId 用户 ID
     * @return 平均正确率
     */
    @Select("SELECT COALESCE(AVG(accuracy_rate), 0) FROM biz_study_statistics WHERE user_id = #{userId} AND accuracy_rate > 0")
    Double avgAccuracyRate(Long userId);
}

