import { createRouter, createWebHistory } from 'vue-router'
import Layout from '@/layout/index.vue'
import AdminLayout from '@/views/admin/Layout.vue'
import { ElMessage } from 'element-plus'

const routes = [
    // 登录注册
    {
        path: '/login',
        name: 'Login',
        component: () => import('@/views/user/Login.vue'),
        meta: { title: '登录', requiresAuth: false }
    },
    {
        path: '/register',
        name: 'Register',
        component: () => import('@/views/user/Register.vue'),
        meta: { title: '注册', requiresAuth: false }
    },

    // 用户路由
    {
        path: '/',
        component: Layout,
        // ❌ 不要写 redirect: '/' （会导致无限循环）
        meta: { requiresAuth: true, userType: 'user' },
        children: [
            {
                path: 'home',
                name: 'Home',
                component: () => import('@/views/home/Index.vue'),
                meta: { title: '首页', requiresAuth: true }
            },
            {
                // ✅ 新增：用户资料页
                path: 'user/profile',
                name: 'UserProfile',
                component: () => import('@/views/user/Profile.vue'),
                meta: { title: '个人资料', requiresAuth: true }
            },
            {
                path: 'plan',
                name: 'Plan',
                component: () => import('@/views/plan/PlanList.vue'),
                meta: { title: '备考计划', requiresAuth: true }
            },
            {
                // ✅ 计划创建页（必须放在 plan/:id 之前）
                path: 'plan/create',
                name: 'PlanCreate',
                component: () => import('@/views/plan/PlanCreate.vue'),
                meta: { title: '创建计划', requiresAuth: true }
            },
            {
                // ✅ 计划编辑页（必须放在 plan/:id 之前）
                path: 'plan/edit/:id',
                name: 'PlanEdit',
                component: () => import('@/views/plan/PlanEdit.vue'),
                meta: { title: '编辑计划', requiresAuth: true }
            },
            {
                // ✅ 计划详情页
                path: 'plan/:id',
                name: 'PlanDetail',
                component: () => import('@/views/plan/PlanDetail.vue'),
                meta: { title: '计划详情', requiresAuth: true }
            },
            {
                path: 'plan/ai-generate',
                name: 'AiPlanGenerate',
                component: () => import('@/views/plan/AiPlanGenerate.vue'),
                meta: { title: 'AI 智能生成', requiresAuth: true }
            },
            {
                path: 'plan/daily-tasks',
                name: 'DailyTasks',
                component: () => import('@/views/plan/DailyTasks.vue'),
                meta: { title: '每日任务', requiresAuth: true }
            },
            {
                path: 'experience',
                name: 'Experience',
                component: () => import('@/views/experience/ExperienceList.vue'),
                meta: { title: '经验共享', requiresAuth: true }
            },
            {
                // ✅ 发布经验页（必须放在 experience/:id 之前）
                path: 'experience/publish',
                name: 'Publish',
                component: () => import('@/views/experience/Publish.vue'),
                meta: { title: '发布经验', requiresAuth: true }
            },
            {
                // ✅ 经验详情页（动态路由，放在最后）
                path: 'experience/:id',
                name: 'ExperienceDetail',
                component: () => import('@/views/experience/ExperienceDetail.vue'),
                meta: { title: '经验详情', requiresAuth: true }
            },
            {
                path: 'experience/collects',
                name: 'CollectList',
                component: () => import('@/views/experience/CollectList.vue'),
                meta: { title: '我的收藏', requiresAuth: true }
            },
            {
                path: 'wrong-book',
                name: 'WrongBook',
                component: () => import('@/views/auxiliary/WrongBook.vue'),
                meta: { title: '错题本', requiresAuth: true }
            },
            {
                path: 'checkin',
                name: 'Checkin',
                component: () => import('@/views/auxiliary/Checkin.vue'),
                meta: { title: '每日打卡', requiresAuth: true }
            }
        ]
    },

    // 管理员路由
    {
        path: '/admin',
        component: AdminLayout,
        redirect: '/admin/dashboard',
        meta: { requiresAuth: true, userType: 'admin' },
        children: [
            {
                path: 'dashboard',
                name: 'AdminDashboard',
                component: () => import('@/views/admin/Dashboard.vue'),
                meta: { title: '控制台' }
            },
            {
                path: 'users',
                name: 'AdminUsers',
                component: () => import('@/views/admin/Users.vue'),
                meta: { title: '用户管理' }
            },
            {
                path: 'experiences',
                name: 'AdminExperiences',
                component: () => import('@/views/admin/Experiences.vue'),
                meta: { title: '经验审核' }
            },
            {
                path: 'plans',
                name: 'AdminPlans',
                component: () => import('@/views/admin/Plans.vue'),
                meta: { title: '计划管理' }
            },
            {
                path: 'logs',
                name: 'AdminLogs',
                component: () => import('@/views/admin/Logs.vue'),
                meta: { title: '操作日志' }
            }
        ]
    },

    // 404 页面（必须放在最后）
    {
        path: '/:pathMatch(.*)*',
        name: 'NotFound',
        component: () => import('@/views/error/404.vue'),
        meta: { title: '404' }
    }
]

const router = createRouter({
    history: createWebHistory(),
    routes
})

// ✅ 路由守卫
router.beforeEach((to, from, next) => {
    document.title = to.meta.title ? `${to.meta.title} - 备考平台` : '备考平台'

    const token = localStorage.getItem('token')
    const adminToken = localStorage.getItem('adminToken')

    console.log('🔒 路由守卫:', {
        path: to.path,
        from: from.path,
        hasToken: !!token,
        hasAdminToken: !!adminToken,
        requiresAuth: to.meta.requiresAuth
    })

    // 1. 根路径处理
    if (to.path === '/') {
        if (adminToken) {
            next('/admin/dashboard')
            return
        }
        if (token) {
            next('/home')
            return
        }
        next('/login')
        return
    }

    // 2. 需要登录的路由（明确判断 === true）
    if (to.meta.requiresAuth === true) {
        if (to.meta.userType === 'admin') {
            if (!adminToken) {
                ElMessage.error('请先登录管理员账号')
                next('/login')
                return
            }
        }
        else if (to.meta.userType === 'user') {
            if (!token) {
                ElMessage.error('请先登录用户账号')
                next('/login')
                return
            }
        }
        else {
            if (!token && !adminToken) {
                ElMessage.error('请先登录')
                next('/login')
                return
            }
        }
    }

    // 3. 已登录用户访问登录页
    if (to.path === '/login') {
        if (adminToken) {
            next('/admin/dashboard')
            return
        }
        if (token) {
            next('/home')
            return
        }
    }

    // 4. 防止用户访问管理员页面
    if (to.path.startsWith('/admin') && !adminToken) {
        ElMessage.error('无权访问管理员页面')
        next('/login')
        return
    }

    next()
})

export default router
