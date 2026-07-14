package com.example.epp.modules.experience.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.epp.modules.experience.entity.BizExperience;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ExperienceMapper extends BaseMapper<BizExperience> {
    // ✅ 使用 Page 参数，让 MyBatis-Plus 处理分页
    @Select("<script>" +
            "SELECT e.* FROM biz_experience e " +
            "INNER JOIN biz_collect_record c ON e.experience_id = c.experience_id " +
            "WHERE c.user_id = #{userId} AND e.review_status = 'approved' " +
            "ORDER BY c.created_at DESC" +
            "</script>")
    List<BizExperience> selectCollectsByPage(@Param("userId") Long userId, Page<BizExperience> page);

    @Select("SELECT COUNT(*) FROM biz_collect_record c " +
            "INNER JOIN biz_experience e ON e.experience_id = c.experience_id " +
            "WHERE c.user_id = #{userId} AND e.review_status = 'approved'")
    Long countCollects(@Param("userId") Long userId);

}
