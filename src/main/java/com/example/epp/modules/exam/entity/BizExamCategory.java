package com.example.epp.modules.exam.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.util.List;

/**
 * 考试类别实体类
 * 对应数据库表：biz_exam_category
 */
@Data
@TableName("biz_exam_category")
public class BizExamCategory implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 类别 ID（主键）
     */
    @TableId(type = IdType.AUTO)
    private Integer categoryId;

    /**
     * 类别名称
     */
    private String categoryName;

    /**
     * 父类别 ID（0 为根节点）
     */
    private Integer parentId;

    /**
     * 层级深度（1 为一级分类，2 为二级分类）
     */
    private Integer level;

    /**
     * 排序权重（数值越小越靠前）
     */
    private Integer sortOrder;

    /**
     * 是否热门（0-否，1-是）
     */
    private Integer isHot;

    /**
     * 子类别列表（非数据库字段，用于树形结构展示）
     */
    @TableField(exist = false)
    private List<BizExamCategory> children;
}
