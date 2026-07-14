import request from '@/utils/request'

// 获取学习统计
export function getStatistics(params) {
    return request({
        url: '/auxiliary/statistics',
        method: 'get',
        params
    })
}

// 获取每日数据
export function getDailyData(params) {
    return request({
        url: '/auxiliary/daily-data',
        method: 'get',
        params
    })
}

// ✅ 新增：获取错题列表
export function getWrongQuestions(params) {
    return request({
        url: '/auxiliary/wrong-questions',
        method: 'get',
        params
    })
}

// 添加错题
export function addWrongQuestion(data) {
    return request({
        url: '/auxiliary/wrong-questions',
        method: 'post',
        data
    })
}

// 更新掌握程度
export function updateWrongQuestionMastery(questionId, level) {
    return request({
        url: `/auxiliary/wrong-questions/${questionId}/mastery`,
        method: 'put',
        data: { level }
    })
}

// 删除错题
export function deleteWrongQuestion(questionId) {
    return request({
        url: `/auxiliary/wrong-questions/${questionId}`,
        method: 'delete'
    })
}

// ✅ 新增：获取复习计划
export function getReviewSchedule(params) {
    return request({
        url: '/auxiliary/review-schedule',
        method: 'get',
        params
    })
}

// ✅ 新增：完成复习
export function completeReview(scheduleId) {
    return request({
        url: `/auxiliary/review-schedule/${scheduleId}/complete`,
        method: 'post'
    })
}

// 导出学习数据
export function exportStudyData(params) {
    return request({
        url: '/auxiliary/export',
        method: 'get',
        params,
        responseType: 'blob'
    })
}

// ✅ AI 分析单道错题
export function analyzeWrongQuestion(questionId) {
    return request({
        url: `/auxiliary/wrong-questions/${questionId}/analyze`,
        method: 'post'
    })
}

// ✅ 批量分析错题
export function batchAnalyzeQuestions(questionIds) {
    return request({
        url: '/auxiliary/wrong-questions/batch-analyze',
        method: 'post',
        data: questionIds
    })
}
