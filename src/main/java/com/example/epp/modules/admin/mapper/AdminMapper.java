package com.example.epp.modules.admin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.epp.modules.admin.entity.SysAdmin;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface AdminMapper extends BaseMapper<SysAdmin> {
    @Select("SELECT * FROM sys_admin WHERE username = #{username}")
    SysAdmin selectByUsername(String username);
}

