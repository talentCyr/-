package com.example.epp.modules.experience.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 经验分享实体类
 * 对应数据库表：biz_experience
 */
@Data
@TableName("biz_experience")
public class BizExperience {

    /**
     * 经验 ID（主键）
     */
    @TableId(type = IdType.AUTO)
    private Long experienceId;

    /**
     * 用户 ID（外键）
     */
    private Long userId;

    /**
     * 经验标题
     */
    private String title;

    /**
     * 经验内容（支持 Markdown）
     */
    private String content;

    /**
     * 分类 ID
     */
    private Long categoryId;

    /**
     * 分类名称（冗余字段，方便查询）
     */
    private String categoryName;

    /**
     * 标签（逗号分隔）
     */
    private String tags;

    /**
     * 封面图片 URL
     */
    private String coverUrl;

    /**
     * 浏览量
     */
    private Integer viewCount;

    /**
     * 点赞数
     */
    private Integer likeCount;

    /**
     * 收藏数
     */
    private Integer collectCount;

    /**
     * 评论数
     */
    private Integer commentCount;

    /**
     * 审核状态（pending/approved/rejected）
     */
    private String reviewStatus;

    /**
     * 审核意见（拒绝时填写）
     */
    private String reviewComment;

    /**
     * 发布时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime publishTime;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;

    /**
     * 是否置顶（0=否 1=是）
     */
    private Integer isTop;

    /**
     * 是否精华（0=否 1=是）
     */
    private Integer isEssence;

    /**
     * 作者昵称（冗余字段，方便查询）
     */
    @TableField(exist = false)
    private String nickname;

    /**
     * 作者头像（冗余字段，方便查询）
     */
    @TableField(exist = false)
    private String avatarUrl;

    /**
     * 作者用户名（冗余字段，方便查询）
     */
    @TableField(exist = false)
    private String username;

    /**
     * 是否已点赞（前端展示用，非数据库字段）
     */
    @TableField(exist = false)
    private Boolean isLiked;

    /**
     * 是否已收藏（前端展示用，非数据库字段）
     */
    @TableField(exist = false)
    private Boolean isCollected;
}
