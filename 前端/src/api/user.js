import request from '@/utils/request'

/**
 * ✅ 获取当前用户信息
 */
export function getUserInfo() {
    console.log('📤 getUserInfo 请求...')
    return request({
        url: '/user/info',
        method: 'get'
    })
}

/**
 * ✅ 获取用户统计信息
 */
export function getUserStats() {
    console.log('📤 getUserStats 请求...')
    return request({
        url: '/user/stats',
        method: 'get'
    })
}

/**
 * ✅ 更新用户资料
 */
export function updateProfile(data) {
    return request({
        url: '/user/profile',
        method: 'put',
        data
    })
}

/**
 * ✅ 用户登录
 */
export function userLogin(data) {
    console.log('📤 userLogin 请求:', data.username)
    return request({
        url: '/user/auth/login',
        method: 'post',
        data
    })
}

/**
 * ✅ 用户注册
 */
export function userRegister(data) {
    return request({
        url: '/user/auth/register',
        method: 'post',
        data
    })
}

/**
 * ✅ 退出登录
 */
export function logout() {
    return request({
        url: '/auth/logout',
        method: 'post'
    })
}
