package com.example.epp.modules.experience.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.epp.modules.experience.entity.*;
import com.example.epp.modules.experience.mapper.*;
import com.example.epp.modules.experience.service.ExperienceInteractionService;
import com.example.epp.modules.experience.vo.CommentVO;
import com.example.epp.modules.user.entity.SysUser;
import com.example.epp.modules.user.mapper.UserMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ExperienceInteractionServiceImpl implements ExperienceInteractionService {

    @Autowired
    private ExperienceMapper experienceMapper;

    @Autowired
    private CommentMapper commentMapper;

    @Autowired
    private LikeRecordMapper likeRecordMapper;

    @Autowired
    private CollectRecordMapper collectRecordMapper;

    @Autowired
    private UserMapper userMapper;

    @Override
    @Transactional
    public Map<String, Object> likeExperience(Long experienceId, Long userId) {
        // 检查是否已点赞
        BizLikeRecord existing = likeRecordMapper.selectByUserAndTarget("experience", experienceId, userId);

        if (existing != null) {
            // 已点赞 → 取消点赞（不抛异常）
            likeRecordMapper.delete(new LambdaQueryWrapper<BizLikeRecord>()
                    .eq(BizLikeRecord::getTargetType, "experience")
                    .eq(BizLikeRecord::getTargetId, experienceId)
                    .eq(BizLikeRecord::getUserId, userId));

            experienceMapper.update(null, new LambdaUpdateWrapper<BizExperience>()
                    .eq(BizExperience::getExperienceId, experienceId)
                    .setSql("like_count = GREATEST(like_count - 1, 0)"));

            Map<String, Object> result = new HashMap<>();
            result.put("liked", false);  //  现在是未点赞状态
            result.put("likeCount", getExperienceLikeCount(experienceId));
            return result;
        } else {
            //  未点赞 → 点赞
            BizLikeRecord likeRecord = new BizLikeRecord();
            likeRecord.setTargetType("experience");
            likeRecord.setTargetId(experienceId);
            likeRecord.setUserId(userId);
            likeRecordMapper.insert(likeRecord);

            experienceMapper.update(null, new LambdaUpdateWrapper<BizExperience>()
                    .eq(BizExperience::getExperienceId, experienceId)
                    .setSql("like_count = like_count + 1"));

            Map<String, Object> result = new HashMap<>();
            result.put("liked", true);  //  现在是已点赞状态
            result.put("likeCount", getExperienceLikeCount(experienceId));
            return result;
        }
    }


    @Override
    @Transactional
    public Map<String, Object> unlikeExperience(Long experienceId, Long userId) {
        LambdaQueryWrapper<BizLikeRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BizLikeRecord::getTargetType, "experience")
                .eq(BizLikeRecord::getTargetId, experienceId)
                .eq(BizLikeRecord::getUserId, userId);

        likeRecordMapper.delete(wrapper);

        experienceMapper.update(null, new LambdaUpdateWrapper<BizExperience>()
                .eq(BizExperience::getExperienceId, experienceId)
                .setSql("like_count = GREATEST(like_count - 1, 0)"));

        Map<String, Object> result = new HashMap<>();
        result.put("liked", false);
        result.put("likeCount", getExperienceLikeCount(experienceId));
        return result;
    }

    @Override
    @Transactional
    public Map<String, Object> collectExperience(Long experienceId, Long userId) {
        System.out.println("   收藏服务：经验 ID=" + experienceId + ", 用户 ID=" + userId);

        // ✅ 检查经验是否存在
        BizExperience exp = experienceMapper.selectById(experienceId);
        if (exp == null) {
            throw new RuntimeException("经验不存在");
        }

        // ✅ 检查是否已收藏
        BizCollectRecord existing = collectRecordMapper.selectByUserAndExperience(experienceId, userId);

        if (existing != null) {
            // ✅ 已收藏 → 取消收藏（不抛异常）
            collectRecordMapper.delete(new LambdaQueryWrapper<BizCollectRecord>()
                    .eq(BizCollectRecord::getExperienceId, experienceId)
                    .eq(BizCollectRecord::getUserId, userId));

            experienceMapper.update(null, new LambdaUpdateWrapper<BizExperience>()
                    .eq(BizExperience::getExperienceId, experienceId)
                    .setSql("collect_count = GREATEST(collect_count - 1, 0)"));

            Map<String, Object> result = new HashMap<>();
            result.put("collected", false);
            result.put("collectCount", getExperienceCollectCount(experienceId));
            System.out.println("   取消收藏成功");
            return result;
        } else {
            // ✅ 未收藏 → 收藏
            BizCollectRecord collectRecord = new BizCollectRecord();
            collectRecord.setExperienceId(experienceId);
            collectRecord.setUserId(userId);
            collectRecordMapper.insert(collectRecord);

            experienceMapper.update(null, new LambdaUpdateWrapper<BizExperience>()
                    .eq(BizExperience::getExperienceId, experienceId)
                    .setSql("collect_count = collect_count + 1"));

            Map<String, Object> result = new HashMap<>();
            result.put("collected", true);
            result.put("collectCount", getExperienceCollectCount(experienceId));
            System.out.println("   收藏成功");
            return result;
        }
    }

    @Override
    @Transactional
    public Map<String, Object> uncollectExperience(Long experienceId, Long userId) {
        System.out.println("   取消收藏服务：经验 ID=" + experienceId + ", 用户 ID=" + userId);

        // ✅ 删除收藏记录
        collectRecordMapper.delete(new LambdaQueryWrapper<BizCollectRecord>()
                .eq(BizCollectRecord::getExperienceId, experienceId)
                .eq(BizCollectRecord::getUserId, userId));

        experienceMapper.update(null, new LambdaUpdateWrapper<BizExperience>()
                .eq(BizExperience::getExperienceId, experienceId)
                .setSql("collect_count = GREATEST(collect_count - 1, 0)"));

        Map<String, Object> result = new HashMap<>();
        result.put("collected", false);
        result.put("collectCount", getExperienceCollectCount(experienceId));
        System.out.println("   取消收藏成功");
        return result;
    }

    // 辅助方法
    private Integer getExperienceCollectCount(Long experienceId) {
        return collectRecordMapper.countByExperienceId(experienceId);
    }

    @Override
    public List<CommentVO> getComments(Long experienceId, Integer page, Integer size) {
        // 查询一级评论
        List<BizComment> rootComments = commentMapper.selectRootComments(experienceId);

        // 转换为 VO 并加载回复
        return rootComments.stream().map(comment -> {
            CommentVO vo = convertToVO(comment);
            // 加载回复
            List<BizComment> replies = commentMapper.selectReplies(comment.getCommentId());
            vo.setReplies(replies.stream().map(this::convertToVO).collect(Collectors.toList()));
            vo.setReplyCount(replies.size());
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public Map<String, Object> addComment(Long experienceId, Long userId, String content, Long parentId, Long replyToUserId) {
        BizComment comment = new BizComment();
        comment.setExperienceId(experienceId);
        comment.setUserId(userId);
        comment.setContent(content);
        comment.setParentId(parentId != null ? parentId : 0L);
        comment.setReplyToUserId(replyToUserId);
        comment.setLikeCount(0);
        comment.setStatus("normal");
        comment.setCreatedAt(LocalDateTime.now());

        commentMapper.insert(comment);

        // 更新经验评论数
        experienceMapper.update(null, new LambdaUpdateWrapper<BizExperience>()
                .eq(BizExperience::getExperienceId, experienceId)
                .setSql("comment_count = comment_count + 1"));

        Map<String, Object> result = new HashMap<>();
        result.put("commentId", comment.getCommentId());
        result.put("content", content);
        result.put("createdAt", comment.getCreatedAt());
        return result;
    }

    @Override
    @Transactional
    public void deleteComment(Long commentId, Long userId) {
        BizComment comment = commentMapper.selectById(commentId);
        if (comment == null) {
            throw new RuntimeException("评论不存在");
        }
        if (!comment.getUserId().equals(userId)) {
            throw new RuntimeException("无权删除此评论");
        }

        // 软删除
        comment.setStatus("deleted");
        commentMapper.updateById(comment);

        experienceMapper.update(null, new LambdaUpdateWrapper<BizExperience>()
                .eq(BizExperience::getExperienceId, comment.getExperienceId())
                .setSql("comment_count = GREATEST(comment_count - 1, 0)"));
    }

    @Override
    @Transactional
    public Map<String, Object> likeComment(Long commentId, Long userId) {
        BizLikeRecord existing = likeRecordMapper.selectByUserAndTarget("comment", commentId, userId);
        if (existing != null) {
            throw new RuntimeException("已点赞");
        }

        BizLikeRecord likeRecord = new BizLikeRecord();
        likeRecord.setTargetType("comment");
        likeRecord.setTargetId(commentId);
        likeRecord.setUserId(userId);
        likeRecordMapper.insert(likeRecord);

        commentMapper.update(null, new LambdaUpdateWrapper<BizComment>()
                .eq(BizComment::getCommentId, commentId)
                .setSql("like_count = like_count + 1"));

        Map<String, Object> result = new HashMap<>();
        result.put("liked", true);
        result.put("likeCount", getCommentLikeCount(commentId));
        return result;
    }

    @Override
    @Transactional
    public Map<String, Object> unlikeComment(Long commentId, Long userId) {
        LambdaQueryWrapper<BizLikeRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BizLikeRecord::getTargetType, "comment")
                .eq(BizLikeRecord::getTargetId, commentId)
                .eq(BizLikeRecord::getUserId, userId);

        likeRecordMapper.delete(wrapper);

        commentMapper.update(null, new LambdaUpdateWrapper<BizComment>()
                .eq(BizComment::getCommentId, commentId)
                .setSql("like_count = GREATEST(like_count - 1, 0)"));

        Map<String, Object> result = new HashMap<>();
        result.put("liked", false);
        result.put("likeCount", getCommentLikeCount(commentId));
        return result;
    }

    // 辅助方法
    private CommentVO convertToVO(BizComment comment) {
        CommentVO vo = new CommentVO();
        BeanUtils.copyProperties(comment, vo);

        // 加载用户信息
        SysUser user = userMapper.selectById(comment.getUserId());
        if (user != null) {
            vo.setUsername(user.getUsername());
            vo.setNickname(user.getNickname());
            vo.setAvatarUrl(user.getAvatarUrl());
        }

        // 加载被回复用户信息
        if (comment.getReplyToUserId() != null) {
            SysUser replyToUser = userMapper.selectById(comment.getReplyToUserId());
            if (replyToUser != null) {
                vo.setReplyToUsername(replyToUser.getUsername());
            }
        }

        return vo;
    }

    private Integer getExperienceLikeCount(Long experienceId) {
        return likeRecordMapper.countByTarget("experience", experienceId);
    }


    private Integer getCommentLikeCount(Long commentId) {
        return likeRecordMapper.countByTarget("comment", commentId);
    }
}

