package com.example.epp.modules.experience.controller;

import com.example.epp.common.result.Result;
import com.example.epp.modules.experience.service.ExperienceInteractionService;
import com.example.epp.modules.experience.vo.CommentVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/experience")
public class ExperienceInteractionController {

    @Autowired
    private ExperienceInteractionService interactionService;

    // 点赞经验
    @PostMapping("/{id}/like")
    public Result<Map<String, Object>> likeExperience(@PathVariable Long id,
                                                      @AuthenticationPrincipal Long userId) {
        Long finalUserId = userId != null ? userId : 1L;
        Map<String, Object> result = interactionService.likeExperience(id, finalUserId);
        return Result.success(result);
    }

    // 取消点赞
    @DeleteMapping("/{id}/like")
    public Result<Map<String, Object>> unlikeExperience(@PathVariable Long id,
                                                        @AuthenticationPrincipal Long userId) {
        Long finalUserId = userId != null ? userId : 1L;
        Map<String, Object> result = interactionService.unlikeExperience(id, finalUserId);
        return Result.success(result);
    }

    // 收藏经验
    // ✅ 收藏经验
    @PostMapping("/{id}/collect")
    public Result<Map<String, Object>> collectExperience(@PathVariable Long id,
                                                         @AuthenticationPrincipal Long userId) {
        System.out.println("⭐ 收藏请求：经验 ID=" + id + ", 用户 ID=" + userId);

        // ✅ 确保用户 ID 有效
        Long finalUserId = userId != null ? userId : 1L;

        try {
            Map<String, Object> result = interactionService.collectExperience(id, finalUserId);
            System.out.println("   收藏成功：" + result);
            return Result.success(result);
        } catch (Exception e) {
            System.err.println("   收藏失败：" + e.getMessage());
            e.printStackTrace();
            return Result.error(500, e.getMessage());
        }
    }

    // ✅ 取消收藏
    @DeleteMapping("/{id}/collect")
    public Result<Map<String, Object>> uncollectExperience(@PathVariable Long id,
                                                           @AuthenticationPrincipal Long userId) {
        System.out.println("❌ 取消收藏：经验 ID=" + id + ", 用户 ID=" + userId);

        Long finalUserId = userId != null ? userId : 1L;

        try {
            Map<String, Object> result = interactionService.uncollectExperience(id, finalUserId);
            System.out.println("   取消收藏成功：" + result);
            return Result.success(result);
        } catch (Exception e) {
            System.err.println("   取消收藏失败：" + e.getMessage());
            e.printStackTrace();
            return Result.error(500, e.getMessage());
        }
    }

    // 获取评论列表
    @GetMapping("/{id}/comments")
    public Result<List<CommentVO>> getComments(@PathVariable Long id,
                                               @RequestParam(defaultValue = "1") Integer page,
                                               @RequestParam(defaultValue = "20") Integer size) {
        List<CommentVO> comments = interactionService.getComments(id, page, size);
        return Result.success(comments);
    }

    // 发布评论
    @PostMapping("/{id}/comment")
    public Result<Map<String, Object>> addComment(@PathVariable Long id,
                                                  @RequestBody Map<String, Object> body,
                                                  @AuthenticationPrincipal Long userId) {
        Long finalUserId = userId != null ? userId : 1L;
        String content = (String) body.get("content");
        Long parentId = body.get("parentId") != null ? Long.parseLong(body.get("parentId").toString()) : 0L;
        Long replyToUserId = body.get("replyToUserId") != null ? Long.parseLong(body.get("replyToUserId").toString()) : null;
        Map<String, Object> result = interactionService.addComment(id, finalUserId, content, parentId, replyToUserId);
        return Result.success(result);
    }

    // 删除评论
    @DeleteMapping("/comment/{commentId}")
    public Result<Void> deleteComment(@PathVariable Long commentId,
                                      @AuthenticationPrincipal Long userId) {
        Long finalUserId = userId != null ? userId : 1L;
        interactionService.deleteComment(commentId, finalUserId);
        return Result.success();
    }

    // 点赞评论
    @PostMapping("/comment/{commentId}/like")
    public Result<Map<String, Object>> likeComment(@PathVariable Long commentId,
                                                   @AuthenticationPrincipal Long userId) {
        Long finalUserId = userId != null ? userId : 1L;
        Map<String, Object> result = interactionService.likeComment(commentId, finalUserId);
        return Result.success(result);
    }

    // 取消点赞评论
    @DeleteMapping("/comment/{commentId}/like")
    public Result<Map<String, Object>> unlikeComment(@PathVariable Long commentId,
                                                     @AuthenticationPrincipal Long userId) {
        Long finalUserId = userId != null ? userId : 1L;
        Map<String, Object> result = interactionService.unlikeComment(commentId, finalUserId);
        return Result.success(result);
    }
}


