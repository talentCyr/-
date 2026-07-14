package com.example.epp.modules.experience.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.epp.modules.experience.entity.BizLikeRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface LikeRecordMapper extends BaseMapper<BizLikeRecord> {

    @Select("SELECT * FROM biz_like_record WHERE target_type = #{targetType} AND target_id = #{targetId} AND user_id = #{userId}")
    BizLikeRecord selectByUserAndTarget(String targetType, Long targetId, Long userId);

    @Select("SELECT COUNT(*) FROM biz_like_record WHERE target_type = #{targetType} AND target_id = #{targetId}")
    Integer countByTarget(String targetType, Long targetId);
}

