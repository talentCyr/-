import request from '@/utils/request'

// 获取评论列表
export function getComments(experienceId, params) {
    return request({
        url: `/experience/${experienceId}/comments`,
        method: 'get',
        params
    })
}

// 发布评论
export function createComment(data) {
    return request({
        url: '/comment',
        method: 'post',
        data
    })
}

// 删除评论
export function deleteComment(id) {
    return request({
        url: `/comment/${id}`,
        method: 'delete'
    })
}

// 点赞评论
export function likeComment(id) {
    return request({
        url: `/comment/${id}/like`,
        method: 'post'
    })
}

// 获取用户关注列表
export function getFollowList(userId, params) {
    return request({
        url: `/user/${userId}/follow`,
        method: 'get',
        params
    })
}

// 关注用户
export function followUser(userId) {
    return request({
        url: `/user/${userId}/follow`,
        method: 'post'
    })
}

// 取消关注
export function unfollowUser(userId) {
    return request({
        url: `/user/${userId}/follow`,
        method: 'delete'
    })
}
