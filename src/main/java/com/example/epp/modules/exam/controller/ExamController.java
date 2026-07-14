package com.example.epp.modules.exam.controller;

import com.example.epp.common.result.Result;
import com.example.epp.modules.exam.entity.BizExamCategory;
import com.example.epp.modules.exam.service.ExamService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/exam/category")
public class ExamController {

    @Autowired
    private ExamService examService;

    @GetMapping("/tree")
    public Result<List<BizExamCategory>> getCategoryTree() {
        List<BizExamCategory> list = examService.getCategoryTree();
        return Result.success(list);
    }
}
