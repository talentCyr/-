import request from '@/utils/request'

// ==================== 控制台统计 ====================

// 获取控制台统计数据
export function getDashboardStats() {
    return request({
        url: '/admin/dashboard/stats',
        method: 'get'
    })
}

// 获取待审核经验列表
export function getPendingExperiences(params) {
    return request({
        url: '/admin/dashboard/experiences/pending',
        method: 'get',
        params
    })
}

// 获取用户增长趋势
export function getUserGrowth(params) {
    return request({
        url: '/admin/dashboard/user-growth',
        method: 'get',
        params
    })
}

// ==================== 经验审核 ====================

// 获取经验审核列表
export function getExperienceList(params) {
    return request({
        url: '/admin/experiences',
        method: 'get',
        params
    })
}

/**
 * ✅ 审核经验（修复：确保 status 参数正确发送）
 */
export function auditExperience(id, data) {
    console.log('📤 auditExperience 调用:', { id, data })
    console.log('📤 data.status:', data.status)
    console.log('📤 data.reason:', data.reason)

    // ✅ 确保 status 有值
    if (!data.status) {
        console.error('❌ status 参数为空！')
        return Promise.reject(new Error('status 参数不能为空'))
    }

    return request({
        url: `/admin/experiences/${id}/audit`,
        method: 'post',
        params: {
            status: data.status,  // ✅ 确保发送
            reason: data.reason || ''
        }
    })
}


// 获取审核统计
export function getAuditStats() {
    return request({
        url: '/admin/experiences/stats',
        method: 'get'
    })
}

// ==================== 用户管理 ====================

// 获取用户列表
export function getUserList(params) {
    return request({
        url: '/admin/users',
        method: 'get',
        params
    })
}

// 更新用户状态
export function updateUserStatus(id, status) {
    return request({
        url: `/admin/users/${id}/status`,
        method: 'put',
        params: { status }
    })
}

// 获取用户统计
export function getUserStats() {
    return request({
        url: '/admin/users/stats',
        method: 'get'
    })
}
