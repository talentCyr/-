package com.example.epp.modules.exam.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.epp.modules.exam.entity.BizExamCategory;
import com.example.epp.modules.exam.mapper.ExamMapper;
import com.example.epp.modules.exam.service.ExamService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ExamServiceImpl extends ServiceImpl<ExamMapper, BizExamCategory> implements ExamService {

    @Override
    public List<BizExamCategory> getCategoryTree() {
        LambdaQueryWrapper<BizExamCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(BizExamCategory::getSortOrder);
        return this.list(wrapper);
    }

    @Override
    public List<BizExamCategory> getCategoriesByParentId(Integer parentId) {
        LambdaQueryWrapper<BizExamCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BizExamCategory::getParentId, parentId);
        wrapper.orderByAsc(BizExamCategory::getSortOrder);
        return this.list(wrapper);
    }
}
