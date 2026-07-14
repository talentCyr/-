import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { getUserInfo, getUserStats, logout as logoutApi } from '@/api/user'

export const useUserStore = defineStore('user', () => {
    // ==================== 状态 ====================
    const token = ref(localStorage.getItem('token') || '')
    const userInfo = ref(JSON.parse(localStorage.getItem('userInfo') || '{}'))
    const userType = ref(localStorage.getItem('userType') || '')
    const userStats = ref(JSON.parse(localStorage.getItem('userStats') || '{}'))

    // 加载状态
    const loading = ref({
        userInfo: false,
        userStats: false
    })

    // ==================== 计算属性 ====================
    const isLoggedIn = computed(() => !!token.value)
    const isAdmin = computed(() => userType.value === 'admin')
    const isUser = computed(() => userType.value === 'user')
    const userId = computed(() => userInfo.value?.userId || userInfo.value?.id || null)
    const username = computed(() => userInfo.value?.username || '未知用户')
    const nickname = computed(() => userInfo.value?.nickname || userInfo.value?.username || '用户')
    const avatarUrl = computed(() => userInfo.value?.avatarUrl || 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png')

    // ==================== 方法 ====================

    /**
     * ✅ 设置 Token
     */
    const setToken = (newToken) => {
        console.log('💾 设置 Token:', newToken.substring(0, 20) + '...')
        token.value = newToken
        localStorage.setItem('token', newToken)
    }

    /**
     * ✅ 设置用户信息
     */
    const setUserInfo = (info) => {
        console.log('💾 设置用户信息:', info)
        userInfo.value = info || {}
        localStorage.setItem('userInfo', JSON.stringify(info || {}))
    }

    /**
     * ✅ 设置用户类型
     */
    const setUserType = (type) => {
        console.log('💾 设置用户类型:', type)
        userType.value = type
        localStorage.setItem('userType', type)
    }

    /**
     * ✅ 设置用户统计
     */
    const setUserStats = (stats) => {
        console.log('💾 设置用户统计:', stats)
        userStats.value = stats || {}
        localStorage.setItem('userStats', JSON.stringify(stats || {}))
    }

    /**
     * ✅ 加载用户信息（从后端获取）
     */
    const loadUserInfo = async () => {
        if (!token.value) {
            console.log('❌ 没有 Token，无法加载用户信息')
            return null
        }

        loading.value.userInfo = true
        try {
            console.log('========================================')
            console.log('📤 开始加载用户信息...')
            console.log('🔑 Token:', token.value.substring(0, 20) + '...')

            const res = await getUserInfo()
            console.log('📥 用户信息响应:', res)

            if (res.code === 200 && res.data) {
                setUserInfo(res.data)
                console.log('✅ 用户信息已加载:', res.data)
                console.log('========================================')
                return res.data
            } else {
                console.error('❌ 用户信息响应错误:', res)
                console.log('========================================')
                return null
            }
        } catch (error) {
            console.error('========================================')
            console.error('❌ 加载用户信息失败:', error)
            console.error('❌ 错误详情:', error.response?.data)
            console.log('========================================')

            // 401 错误表示 Token 过期，清除登录状态
            if (error.response?.status === 401) {
                console.log('⚠️ Token 已过期，清除登录状态')
                logout()
            }

            return null
        } finally {
            loading.value.userInfo = false
        }
    }

    /**
     * ✅ 加载用户统计
     */
    const loadUserStats = async () => {
        if (!token.value) {
            console.log('❌ 没有 Token，无法加载用户统计')
            return null
        }

        loading.value.userStats = true
        try {
            console.log('========================================')
            console.log('📊 开始加载用户统计...')

            const res = await getUserStats()
            console.log('📊 统计响应:', res)

            if (res.code === 200 && res.data) {
                setUserStats(res.data)
                console.log('✅ 用户统计已加载:', res.data)
                console.log('========================================')
                return res.data
            } else {
                console.error('❌ 用户统计响应错误:', res)
                console.log('========================================')
                return null
            }
        } catch (error) {
            console.error('========================================')
            console.error('❌ 加载用户统计失败:', error)
            console.error('❌ 错误详情:', error.response?.data)
            console.log('========================================')
            return null
        } finally {
            loading.value.userStats = false
        }
    }

    /**
     * ✅ 初始化用户数据（登录后调用）
     */
    const initUserData = async () => {
        console.log('========================================')
        console.log('🚀 开始初始化用户数据')
        console.log('========================================')

        const [userInfo, userStats] = await Promise.all([
            loadUserInfo(),
            loadUserStats()
        ])

        console.log('========================================')
        console.log('✅ 用户数据初始化完成')
        console.log('👤 用户信息:', userInfo)
        console.log('📊 用户统计:', userStats)
        console.log('========================================')

        return { userInfo, userStats }
    }

    /**
     * ✅ 登出
     */
    const logout = async () => {
        console.log('========================================')
        console.log('🚪 用户登出')
        console.log('========================================')

        try {
            // 调用后端登出接口（可选）
            if (token.value) {
                await logoutApi().catch(() => {})
            }
        } catch (error) {
            console.error('❌ 登出接口调用失败:', error)
        } finally {
            // 清除本地数据
            token.value = ''
            userInfo.value = {}
            userType.value = ''
            userStats.value = {}
            localStorage.removeItem('token')
            localStorage.removeItem('userInfo')
            localStorage.removeItem('userType')
            localStorage.removeItem('userStats')

            console.log('✅ 本地数据已清除')
            console.log('========================================')
        }
    }

    /**
     * ✅ 检查登录状态
     */
    const checkAuth = () => {
        console.log('========================================')
        console.log('🔐 检查登录状态')
        console.log('  - Token:', token.value ? '存在' : '不存在')
        console.log('  - 用户类型:', userType.value || '未设置')
        console.log('  - 用户 ID:', userId.value || '未设置')
        console.log('  - 是否登录:', isLoggedIn.value)
        console.log('  - 是否管理员:', isAdmin.value)
        console.log('========================================')

        return isLoggedIn.value
    }

    /**
     * ✅ 刷新用户信息
     */
    const refreshUserInfo = async () => {
        console.log('🔄 刷新用户信息...')
        return await loadUserInfo()
    }

    // ==================== 返回 ====================
    return {
        // 状态
        token,
        userInfo,
        userType,
        userStats,
        loading,
        // 计算属性
        isLoggedIn,
        isAdmin,
        isUser,
        userId,
        username,
        nickname,
        avatarUrl,
        // 方法
        setToken,
        setUserInfo,
        setUserType,
        setUserStats,
        loadUserInfo,
        loadUserStats,
        initUserData,
        logout,
        checkAuth,
        refreshUserInfo
    }
})
