import request from '@/utils/request'

// ==================== 经验相关 ====================

// 获取经验列表
export function getExperienceList(params) {
    return request({
        url: '/experience/list',
        method: 'get',
        params
    })
}

// 获取经验详情
export function getExperienceDetail(id) {
    return request({
        url: `/experience/${id}`,
        method: 'get'
    })
}

// 发布经验
export function publishExperience(data) {
    return request({
        url: '/experience',
        method: 'post',
        data
    })
}

// 更新经验
export function updateExperience(id, data) {
    return request({
        url: `/experience/${id}`,
        method: 'put',
        data
    })
}

// 删除经验
export function deleteExperience(id) {
    return request({
        url: `/experience/${id}`,
        method: 'delete'
    })
}

// ✅ 获取推荐经验
export function getRecommendations(params) {
    return request({
        url: '/experience/recommend',
        method: 'get',
        params
    })
}

// ==================== 互动相关 ====================

// 点赞经验
export function likeExperience(id) {
    return request({
        url: `/experience/${id}/like`,
        method: 'post'
    })
}

// 取消点赞
export function unlikeExperience(id) {
    return request({
        url: `/experience/${id}/like`,
        method: 'delete'
    })
}

// 收藏经验
export function collectExperience(id) {
    return request({
        url: `/experience/${id}/collect`,
        method: 'post'
    })
}

// 取消收藏
export function uncollectExperience(id) {
    return request({
        url: `/experience/${id}/collect`,
        method: 'delete'
    })
}

// 获取评论列表
export function getComments(id, params) {
    return request({
        url: `/experience/${id}/comments`,
        method: 'get',
        params
    })
}

// 发布评论
export function addComment(id, data) {
    return request({
        url: `/experience/${id}/comment`,
        method: 'post',
        data
    })
}

// 删除评论
export function deleteComment(commentId) {
    return request({
        url: `/experience/comment/${commentId}`,
        method: 'delete'
    })
}

// 点赞评论
export function likeComment(commentId) {
    return request({
        url: `/experience/comment/${commentId}/like`,
        method: 'post'
    })
}

// 取消点赞评论
export function unlikeComment(commentId) {
    return request({
        url: `/experience/comment/${commentId}/like`,
        method: 'delete'
    })
}

// ==================== 其他 ====================

// 获取考试类别
export function getCategories() {
    return request({
        url: '/exam/category/tree',
        method: 'get'
    })
}
