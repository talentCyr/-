import request from '@/utils/request'

// 今日打卡
export function doCheckin(data) {
    return request({
        url: '/auxiliary/checkin',
        method: 'post',
        data
    })
}

// 检查今日是否已打卡
export function checkTodayCheckin() {
    return request({
        url: '/auxiliary/checkin/today',
        method: 'get'
    })
}

// 获取连续打卡信息
export function getStreakInfo() {
    return request({
        url: '/auxiliary/checkin/streak',
        method: 'get'
    })
}

// 获取打卡激励列表
export function getCheckinRewards() {
    return request({
        url: '/auxiliary/checkin/rewards',
        method: 'get'
    })
}

// 获取打卡历史
export function getCheckinHistory(params) {
    return request({
        url: '/auxiliary/checkin/history',
        method: 'get',
        params
    })
}

// 获取打卡统计
export function getCheckinStats() {
    return request({
        url: '/auxiliary/checkin/stats',
        method: 'get'
    })
}

// 获取本月打卡日历
export function getCheckinCalendar(params) {
    return request({
        url: '/auxiliary/checkin/calendar',
        method: 'get',
        params
    })
}
