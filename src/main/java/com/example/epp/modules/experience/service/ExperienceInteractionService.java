package com.example.epp.modules.experience.service;

import com.example.epp.modules.experience.vo.CommentVO;
import java.util.List;
import java.util.Map;

public interface ExperienceInteractionService {
    Map<String, Object> likeExperience(Long experienceId, Long userId);
    Map<String, Object> unlikeExperience(Long experienceId, Long userId);
    Map<String, Object> collectExperience(Long experienceId, Long userId);
    Map<String, Object> uncollectExperience(Long experienceId, Long userId);
    List<CommentVO> getComments(Long experienceId, Integer page, Integer size);
    Map<String, Object> addComment(Long experienceId, Long userId, String content, Long parentId, Long replyToUserId);
    void deleteComment(Long commentId, Long userId);
    Map<String, Object> likeComment(Long commentId, Long userId);
    Map<String, Object> unlikeComment(Long commentId, Long userId);
}

