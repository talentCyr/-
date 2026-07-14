import request from '@/utils/request'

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
 * ✅ 管理员登录
 */
export function adminLogin(data) {
    console.log('📤 adminLogin 请求:', data.username)
    return request({
        url: '/admin/auth/login',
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
