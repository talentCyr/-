package com.example.epp.modules.auxiliary.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

@Data
@TableName("biz_exam_category")
public class BizExamCategory {
    @TableId(type = IdType.AUTO)
    private Integer categoryId;
    private String categoryName;
    private Integer parentId;
    private Integer level;
    private Integer sortOrder;
    private Integer isHot;
}