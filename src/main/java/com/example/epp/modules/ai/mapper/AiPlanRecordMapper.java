package com.example.epp.modules.ai.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.epp.modules.ai.entity.BizAiPlanRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDateTime;
import java.util.List;

/**
 * AI 生成记录 Mapper 接口
 */
@Mapper
public interface AiPlanRecordMapper extends BaseMapper<BizAiPlanRecord> {

    /**
     * 根据用户 ID 查询 AI 生成记录列表
     * @param userId 用户 ID
     * @return AI 生成记录列表
     */
    @Select("SELECT * FROM biz_ai_plan_record WHERE user_id = #{userId} ORDER BY created_at DESC")
    List<BizAiPlanRecord> selectByUserId(Long userId);

    /**
     * 根据用户 ID 查询最近的 AI 生成记录
     * @param userId 用户 ID
     * @param limit 限制条数
     * @return AI 生成记录列表
     */
    @Select("SELECT * FROM biz_ai_plan_record WHERE user_id = #{userId} ORDER BY created_at DESC LIMIT #{limit}")
    List<BizAiPlanRecord> selectRecentByUserId(Long userId, Integer limit);

    /**
     * 根据计划 ID 查询 AI 生成记录
     * @param planId 计划 ID
     * @return AI 生成记录
     */
    @Select("SELECT * FROM biz_ai_plan_record WHERE plan_id = #{planId}")
    BizAiPlanRecord selectByPlanId(Long planId);

    /**
     * 统计用户 AI 生成次数
     * @param userId 用户 ID
     * @return 生成次数
     */
    @Select("SELECT COUNT(*) FROM biz_ai_plan_record WHERE user_id = #{userId}")
    Integer countByUserId(Long userId);

    /**
     * 统计用户成功生成次数
     * @param userId 用户 ID
     * @return 成功次数
     */
    @Select("SELECT COUNT(*) FROM biz_ai_plan_record WHERE user_id = #{userId} AND status = 'success'")
    Integer countSuccessByUserId(Long userId);

    /**
     * 统计用户失败生成次数
     * @param userId 用户 ID
     * @return 失败次数
     */
    @Select("SELECT COUNT(*) FROM biz_ai_plan_record WHERE user_id = #{userId} AND status = 'failed'")
    Integer countFailedByUserId(Long userId);

    /**
     * 更新关联的计划 ID
     * @param recordId 记录 ID
     * @param planId 计划 ID
     * @return 影响行数
     */
    @Update("UPDATE biz_ai_plan_record SET plan_id = #{planId} WHERE record_id = #{recordId}")
    int updatePlanId(Long recordId, Long planId);

    /**
     * 查询指定日期范围内的 AI 生成记录
     * @param userId 用户 ID
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return AI 生成记录列表
     */
    @Select("SELECT * FROM biz_ai_plan_record WHERE user_id = #{userId} AND created_at BETWEEN #{startTime} AND #{endTime} ORDER BY created_at DESC")
    List<BizAiPlanRecord> selectByDateRange(Long userId, LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 统计消耗的 Token 总数
     * @param userId 用户 ID
     * @return Token 总数
     */
    @Select("SELECT COALESCE(SUM(token_used), 0) FROM biz_ai_plan_record WHERE user_id = #{userId}")
    Integer sumTokenUsed(Long userId);

    /**
     * 查询使用最多的模型
     * @param userId 用户 ID
     * @return 模型名称
     */
    @Select("SELECT model_name, COUNT(*) as count FROM biz_ai_plan_record WHERE user_id = #{userId} GROUP BY model_name ORDER BY count DESC LIMIT 1")
    String selectMostUsedModel(Long userId);
}

