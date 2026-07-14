package com.example.epp.modules.experience.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

@Data
@TableName("biz_experience_tag")
public class BizExperienceTag {
    @TableId(type = IdType.AUTO)
    private Integer tagId;
    private String tagName;
    private String tagType;
    private Integer isSystem;
    private Integer useCount;
}
