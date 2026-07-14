package com.example.epp.modules.experience.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.epp.modules.experience.entity.BizCollectRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface CollectRecordMapper extends BaseMapper<BizCollectRecord> {

    @Select("SELECT * FROM biz_collect_record WHERE experience_id = #{experienceId} AND user_id = #{userId}")
    BizCollectRecord selectByUserAndExperience(Long experienceId, Long userId);

    @Select("SELECT COUNT(*) FROM biz_collect_record WHERE experience_id = #{experienceId}")
    Integer countByExperienceId(Long experienceId);
}
