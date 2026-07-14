package com.example.epp.modules.experience.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.epp.modules.experience.entity.BizComment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface CommentMapper extends BaseMapper<BizComment> {

    @Select("SELECT * FROM biz_comment WHERE experience_id = #{experienceId} AND parent_id = 0 AND status = 'normal' ORDER BY created_at DESC")
    List<BizComment> selectRootComments(Long experienceId);

    @Select("SELECT * FROM biz_comment WHERE parent_id = #{parentId} AND status = 'normal' ORDER BY created_at ASC")
    List<BizComment> selectReplies(Long parentId);

    @Select("SELECT COUNT(*) FROM biz_comment WHERE experience_id = #{experienceId} AND status = 'normal'")
    Integer countByExperienceId(Long experienceId);
}

