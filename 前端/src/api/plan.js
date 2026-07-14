import request from '@/utils/request'

// ==================== 计划管理 ====================

// 获取计划列表
export function getPlanList(params) {
    return request({
        url: '/plan/list',
        method: 'get',
        params
    })
}

// 获取计划详情
export function getPlanDetail(id) {
    return request({
        url: `/plan/${id}`,
        method: 'get'
    })
}

// 创建计划
export function createPlan(data) {
    return request({
        url: '/plan',
        method: 'post',
        data
    })
}

// 更新计划
export function updatePlan(id, data) {
    return request({
        url: `/plan/${id}`,
        method: 'put',
        data
    })
}

// 更新计划状态
export function updatePlanStatus(id, status) {
    return request({
        url: `/plan/${id}/status`,
        method: 'put',
        data: { status }
    })
}

// 删除计划
export function deletePlan(id) {
    return request({
        url: `/plan/${id}`,
        method: 'delete'
    })
}

// ==================== 任务管理 ====================

/**
 * ✅ 获取每日任务（新增）
 */
export function getDailyTasks(params) {
    console.log('📤 getDailyTasks 请求:', params)
    return request({
        url: '/plan/tasks',
        method: 'get',
        params
    })
}

// 获取任务详情
export function getTaskDetail(taskId) {
    return request({
        url: `/plan/tasks/${taskId}`,
        method: 'get'
    })
}

// 完成任务
export function completeTask(taskId) {
    return request({
        url: `/plan/tasks/${taskId}/complete`,
        method: 'post'
    })
}

// 取消完成任务
export function uncompleteTask(taskId) {
    return request({
        url: `/plan/tasks/${taskId}/uncomplete`,
        method: 'post'
    })
}

// 更新任务
export function updateTask(taskId, data) {
    return request({
        url: `/plan/tasks/${taskId}`,
        method: 'put',
        data
    })
}

// ✅ 获取任务统计（新增）
export function getTaskStats(params) {
    return request({
        url: '/plan/tasks/stats',
        method: 'get',
        params
    })
}

// ==================== AI 功能 ====================

// AI 生成计划
export function generateAiPlan(data) {
    return request({
        url: '/ai/plan/generate',
        method: 'post',
        data
    })
}

// 保存 AI 生成的计划
export function saveAiPlan(data) {
    return request({
        url: '/ai/plan/save',
        method: 'post',
        data
    })
}

// ==================== 分类管理 ====================

// 获取考试类别
export function getCategories() {
    return request({
        url: '/exam/category/tree',
        method: 'get'
    })
}

