import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'

// 创建 axios 实例
const request = axios.create({
    baseURL: '/api',  // ✅ 确保基础路径正确
    timeout: 30000
})

// ✅ 请求拦截器 - 添加 Token
request.interceptors.request.use(
    config => {
        console.log('📤 请求:', config.url, config.method)

        // ✅ 从 localStorage 获取 Token
        const token = localStorage.getItem('token')
        const adminToken = localStorage.getItem('adminToken')

        console.log('🔑 用户 Token:', token ? token.substring(0, 20) + '...' : 'null')
        console.log('🔑 管理员 Token:', adminToken ? adminToken.substring(0, 20) + '...' : 'null')

        // ✅ 添加 Authorization 头
        if (token) {
            config.headers['Authorization'] = `Bearer ${token}`
            console.log('✅ 已添加用户 Token')
        } else if (adminToken) {
            config.headers['Authorization'] = `Bearer ${adminToken}`
            console.log('✅ 已添加管理员 Token')
        } else {
            console.warn('⚠️ 未找到 Token，请求将不带认证信息')
        }

        console.log('📤 请求头 Authorization:', config.headers['Authorization'])

        return config
    },
    error => {
        console.error('❌ 请求拦截器错误:', error)
        return Promise.reject(error)
    }
)

// ✅ 响应拦截器 - 处理错误
request.interceptors.response.use(
    response => {
        console.log('📥 响应:', response.config.url, response.data)

        const res = response.data

        // 如果返回的状态码不是 200，则是错误
        if (res.code !== 200) {
            ElMessage.error(res.message || '请求失败')

            // 401: 未授权，跳转到登录页
            if (res.code === 401) {
                localStorage.removeItem('token')
                localStorage.removeItem('adminToken')
                localStorage.removeItem('userInfo')
                router.push('/login')
            }

            return Promise.reject(new Error(res.message || '请求失败'))
        }

        return res
    },
    error => {
        console.error('❌ 响应拦截器错误:', error)
        console.error('❌ 错误响应:', error.response?.data)

        // 401: 未授权
        if (error.response?.status === 401) {
            ElMessage.error('登录已过期，请重新登录')
            localStorage.removeItem('token')
            localStorage.removeItem('adminToken')
            localStorage.removeItem('userInfo')
            router.push('/login')
        } else {
            ElMessage.error(error.response?.data?.message || '网络错误')
        }

        return Promise.reject(error)
    }
)

export default request
