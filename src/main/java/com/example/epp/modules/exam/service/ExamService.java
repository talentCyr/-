package com.example.epp.modules.exam.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.epp.modules.exam.entity.BizExamCategory;

import java.util.List;

public interface ExamService extends IService<BizExamCategory> {
    List<BizExamCategory> getCategoryTree();
    List<BizExamCategory> getCategoriesByParentId(Integer parentId);
}
