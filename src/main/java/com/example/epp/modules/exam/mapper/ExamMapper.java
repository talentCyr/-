package com.example.epp.modules.exam.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.epp.modules.exam.entity.BizExamCategory;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ExamMapper extends BaseMapper<BizExamCategory> {
}