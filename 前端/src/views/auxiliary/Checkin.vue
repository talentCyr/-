<template>
  <div class="checkin-page">
    <!-- 打卡卡片 -->
    <el-card class="checkin-card">
      <div class="checkin-header">
        <h2>📅 今日打卡</h2>
        <el-tag :type="hasCheckedIn ? 'success' : 'warning'">
          {{ hasCheckedIn ? '已打卡' : '未打卡' }}
        </el-tag>
      </div>

      <div class="checkin-content" v-if="!hasCheckedIn">
        <el-form :model="checkinForm" label-width="100px">
          <el-form-item label="学习时长">
            <el-input-number v-model="checkinForm.studyDuration" :min="0" :max="1440" placeholder="分钟" />
          </el-form-item>
          <el-form-item label="完成任务">
            <el-input-number v-model="checkinForm.taskCompleted" :min="0" placeholder="个" />
          </el-form-item>
          <el-form-item label="今日心情">
            <el-radio-group v-model="checkinForm.mood">
              <el-radio label="happy">😊 开心</el-radio>
              <el-radio label="normal">😐 一般</el-radio>
              <el-radio label="tired">😫 疲惫</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="打卡备注">
            <el-input v-model="checkinForm.note" type="textarea" :rows="3" placeholder="记录今天的学习心得..." />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" size="large" @click="submitCheckin" :loading="loading" class="checkin-btn">
              🎯 立即打卡
            </el-button>
          </el-form-item>
        </el-form>
      </div>

      <div class="checkin-success" v-else>
        <el-result icon="success" title="今日已打卡" sub-title="继续加油，保持好习惯！">
          <template #extra>
            <el-button type="primary" @click="viewHistory">查看打卡记录</el-button>
          </template>
        </el-result>
      </div>
    </el-card>

    <!-- 连续打卡统计 -->
    <el-row :gutter="20" class="mt-4">
      <el-col :span="8">
        <el-card shadow="hover">
          <div class="stat-item">
            <el-icon class="icon" color="#E6A23C"><Star /></el-icon>
            <div class="stat-info">
              <div class="stat-value">{{ streakInfo.currentStreak }}</div>
              <div class="stat-label">连续打卡</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover">
          <div class="stat-item">
            <el-icon class="icon" color="#F56C6C"><Trophy /></el-icon>
            <div class="stat-info">
              <div class="stat-value">{{ streakInfo.maxStreak }}</div>
              <div class="stat-label">最长记录</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover">
          <div class="stat-item">
            <el-icon class="icon" color="#409EFF"><Calendar /></el-icon>
            <div class="stat-info">
              <div class="stat-value">{{ streakInfo.totalCheckins }}</div>
              <div class="stat-label">累计打卡</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 打卡激励 -->
    <el-card class="mt-4">
      <template #header>
        <div class="card-header">
          <span>🎁 打卡激励</span>
          <el-tag type="warning">再坚持 {{ streakInfo.nextRewardDays }} 天获得下次奖励</el-tag>
        </div>
      </template>
      <el-row :gutter="20">
        <el-col :span="6" v-for="reward in rewards" :key="reward.rewardId">
          <el-card shadow="hover" :class="{'reward-locked': streakInfo.currentStreak < reward.streakDays}">
            <div class="reward-item">
              <div class="reward-icon">{{ reward.rewardIcon }}</div>
              <div class="reward-name">{{ reward.rewardName }}</div>
              <div class="reward-days">连续{{ reward.streakDays }}天</div>
              <div class="reward-desc">{{ reward.description }}</div>
              <el-tag v-if="streakInfo.currentStreak >= reward.streakDays" type="success" size="small">已达成</el-tag>
              <el-tag v-else type="info" size="small">未达成</el-tag>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </el-card>

    <!-- 打卡日历 -->
    <el-card class="mt-4">
      <template #header>
        <span>📆 打卡日历</span>
      </template>
      <el-calendar v-model="calendarDate">
        <template #date-cell="{ data }">
          <div class="calendar-cell" :class="{'has-checkin': checkinDays.includes(data.day.split('-').pop())}">
            <p>{{ data.day.split('-').pop() }}</p>
            <el-icon v-if="checkinDays.includes(data.day.split('-').pop())" color="#67C23A"><CircleCheck /></el-icon>
          </div>
        </template>
      </el-calendar>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Star, Trophy, Calendar, CircleCheck } from '@element-plus/icons-vue'
import { doCheckin, checkTodayCheckin, getStreakInfo, getCheckinRewards, getCheckinCalendar } from '@/api/checkin'

const loading = ref(false)
const hasCheckedIn = ref(false)
const calendarDate = ref(new Date())
const checkinDays = ref([])

const checkinForm = reactive({
  studyDuration: 0,
  taskCompleted: 0,
  mood: 'normal',
  note: ''
})

const streakInfo = ref({
  currentStreak: 0,
  maxStreak: 0,
  totalCheckins: 0,
  nextRewardDays: 7
})

const rewards = ref([])

onMounted(async () => {
  await checkTodayStatus()
  await loadStreakInfo()
  await loadRewards()
  await loadCalendar()
})

const checkTodayStatus = async () => {
  try {
    const res = await checkTodayCheckin()
    hasCheckedIn.value = res.data
  } catch (error) {
    console.error('检查打卡状态失败:', error)
  }
}

const loadStreakInfo = async () => {
  try {
    const res = await getStreakInfo()
    streakInfo.value = res.data
  } catch (error) {
    console.error('加载打卡信息失败:', error)
  }
}

const loadRewards = async () => {
  try {
    const res = await getCheckinRewards()
    rewards.value = res.data
  } catch (error) {
    console.error('加载激励失败:', error)
  }
}

const loadCalendar = async () => {
  try {
    const res = await getCheckinCalendar({})
    checkinDays.value = res.data.map(day => String(day))
  } catch (error) {
    console.error('加载日历失败:', error)
  }
}

const submitCheckin = async () => {
  loading.value = true
  try {
    const res = await doCheckin(checkinForm)
    ElMessage.success(`打卡成功！获得${res.data.pointsEarned}积分`)

    if (res.data.rewards && res.data.rewards.length > 0) {
      ElMessage.success(`恭喜获得奖励：${res.data.rewards.map(r => r.rewardName).join('、')}`)
    }

    hasCheckedIn.value = true
    await loadStreakInfo()
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '打卡失败')
  } finally {
    loading.value = false
  }
}

const viewHistory = () => {
  ElMessage.info('打卡记录功能开发中')
}
</script>

<style scoped>
.checkin-page {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.checkin-card {
  margin-bottom: 20px;
}

.checkin-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.checkin-header h2 {
  margin: 0;
  color: #333;
}

.checkin-content {
  max-width: 500px;
  margin: 0 auto;
}

.checkin-btn {
  width: 100%;
  height: 50px;
  font-size: 16px;
}

.checkin-success {
  text-align: center;
  padding: 40px 0;
}

.mt-4 {
  margin-top: 20px;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 15px;
}

.icon {
  font-size: 40px;
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #333;
}

.stat-label {
  font-size: 13px;
  color: #999;
  margin-top: 5px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.reward-item {
  text-align: center;
  padding: 15px;
}

.reward-icon {
  font-size: 40px;
  margin-bottom: 10px;
}

.reward-name {
  font-weight: bold;
  color: #333;
  margin-bottom: 5px;
}

.reward-days {
  color: #E6A23C;
  font-size: 14px;
  margin-bottom: 5px;
}

.reward-desc {
  color: #999;
  font-size: 12px;
  margin-bottom: 10px;
}

.reward-locked {
  opacity: 0.6;
}

.calendar-cell {
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
}

.calendar-cell.has-checkin {
  background: rgba(103, 194, 58, 0.1);
  border-radius: 4px;
}
</style>
