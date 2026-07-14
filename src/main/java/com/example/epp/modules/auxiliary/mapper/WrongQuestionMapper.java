package com.example.epp.modules.auxiliary.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.epp.modules.auxiliary.entity.BizWrongQuestion;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDate;
import java.util.List;

/**
 * 错题本 Mapper 接口
 */
@Mapper
public interface WrongQuestionMapper extends BaseMapper<BizWrongQuestion> {

    /**
     * 根据用户 ID 查询错题列表
     * @param userId 用户 ID
     * @return 错题列表
     */
    @Select("SELECT * FROM biz_wrong_question WHERE user_id = #{userId} ORDER BY created_at DESC")
    List<BizWrongQuestion> selectByUserId(Long userId);

    /**
     * 根据用户 ID 和掌握程度查询错题
     * @param userId 用户 ID
     * @param masteryLevel 掌握程度（unmastered/reviewing/mastered）
     * @return 错题列表
     */
    @Select("SELECT * FROM biz_wrong_question WHERE user_id = #{userId} AND mastery_level = #{masteryLevel} ORDER BY last_review_time ASC")
    List<BizWrongQuestion> selectByUserIdAndMastery(Long userId, String masteryLevel);

    /**
     * 查询待复习的错题（未掌握或复习中）
     * @param userId 用户 ID
     * @return 错题列表
     */
    @Select("SELECT * FROM biz_wrong_question WHERE user_id = #{userId} AND (mastery_level = 'unmastered' OR mastery_level = 'reviewing') ORDER BY last_review_time ASC")
    List<BizWrongQuestion> selectReviewQuestions(Long userId);

    /**
     * 统计用户错题总数
     * @param userId 用户 ID
     * @return 错题数量
     */
    @Select("SELECT COUNT(*) FROM biz_wrong_question WHERE user_id = #{userId}")
    Integer countByUserId(Long userId);

    /**
     * 统计各掌握程度的错题数量
     * @param userId 用户 ID
     * @return 各掌握程度的数量
     */
    @Select("SELECT mastery_level, COUNT(*) as count FROM biz_wrong_question WHERE user_id = #{userId} GROUP BY mastery_level")
    List<MasteryCountVO> countByMasteryLevel(Long userId);

    /**
     * 更新错题掌握程度
     * @param questionId 错题 ID
     * @param masteryLevel 掌握程度
     * @return 影响行数
     */
    @Update("UPDATE biz_wrong_question SET mastery_level = #{masteryLevel}, last_review_time = NOW() WHERE question_id = #{questionId}")
    int updateMasteryLevel(Long questionId, String masteryLevel);

    /**
     * 更新错题复习次数
     * @param questionId 错题 ID
     * @return 影响行数
     */
    @Update("UPDATE biz_wrong_question SET review_count = review_count + 1, last_review_time = NOW() WHERE question_id = #{questionId}")
    int incrementReviewCount(Long questionId);

    /**
     * 查询用户指定日期范围内的错题
     * @param userId 用户 ID
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 错题列表
     */
    @Select("SELECT * FROM biz_wrong_question WHERE user_id = #{userId} AND DATE(created_at) BETWEEN #{startDate} AND #{endDate} ORDER BY created_at DESC")
    List<BizWrongQuestion> selectByDateRange(Long userId, LocalDate startDate, LocalDate endDate);

    /**
     * 查询用户的错题（按科目分组统计）
     * @param userId 用户 ID
     * @return 各科目的错题数量
     */
    @Select("SELECT subject, COUNT(*) as count FROM biz_wrong_question WHERE user_id = #{userId} GROUP BY subject")
    List<SubjectCountVO> countBySubject(Long userId);
}

/**
 * 掌握程度统计 VO
 */
class MasteryCountVO {
    private String masteryLevel;
    private Integer count;

    public String getMasteryLevel() {
        return masteryLevel;
    }

    public void setMasteryLevel(String masteryLevel) {
        this.masteryLevel = masteryLevel;
    }

    public Integer getCount() {
        return count;
    }

    public void setCount(Integer count) {
        this.count = count;
    }
}

/**
 * 科目统计 VO
 */
class SubjectCountVO {
    private String subject;
    private Integer count;

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public Integer getCount() {
        return count;
    }

    public void setCount(Integer count) {
        this.count = count;
    }
}

