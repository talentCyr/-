package com.example.epp.modules.experience.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 经验详情 VO 类（用于前端展示）
 */
@Data
public class ExperienceDetailVO {

    /**
     * 经验 ID
     */
    private Long experienceId;

    /**
     * 用户 ID
     */
    private Long userId;

    /**
     * 用户名
     */
    private String username;

    /**
     * 用户昵称
     */
    private String nickname;

    /**
     * 用户头像
     */
    private String avatarUrl;

    /**
     * 是否匿名
     */
    private Integer isAnonymous;

    /**
     * 类别 ID
     */
    private Integer categoryId;

    /**
     * 类别名称
     */
    private String categoryName;

    /**
     * 标题
     */
    private String title;

    /**
     * 内容（HTML）
     */
    private String content;

    /**
     * 结构化内容（JSON）
     */
    private String contentStructure;

    /**
     * 取得分数
     */
    private String scoreAchieved;

    /**
     * 备考时长
     */
    private String prepDuration;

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
     * 浏览数
     */
    private Integer viewCount;

    /**
     * 标签
     */
    private String tags;

    /**
     * 审核状态
     */
    private String reviewStatus;

    /**
     * 当前用户是否已点赞
     */
    private Boolean liked;

    /**
     * 当前用户是否已收藏
     */
    private Boolean collected;

    /**
     * 发布时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime publishTime;

    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;

    /**
     * 评论列表
     */
    private List<CommentVO> comments;
}

