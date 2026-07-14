<template>
  <div class="daily-tasks">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>📋 今日任务</span>
          <el-date-picker v-model="selectedDate" type="date" placeholder="选择日期" @change="loadTasks" style="width: 200px" />
        </div>
      </template>

      <!-- 任务统计 -->
      <el-row :gutter="20" class="mb-4">
        <el-col :span="6">
          <el-card shadow="hover">
            <div class="stat-item">
              <div class="stat-value">{{ stats.total || 0 }}</div>
              <div class="stat-label">总任务</div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover">
            <div class="stat-item">
              <div class="stat-value" style="color: #67C23A">{{ stats.completed || 0 }}</div>
              <div class="stat-label">已完成</div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover">
            <div class="stat-item">
              <div class="stat-value" style="color: #E6A23C">{{ stats.pending || 0 }}</div>
              <div class="stat-label">待完成</div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover">
            <div class="stat-item">
              <div class="stat-value" style="color: #409EFF">{{ stats.completionRate || 0 }}%</div>
              <div class="stat-label">完成率</div>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <!-- 任务列表 -->
      <el-timeline v-if="tasks.length">
        <el-timeline-item
            v-for="task in tasks"
            :key="task.taskId"
            :timestamp="formatTime(task.estimatedMinutes)"
            placement="top"
        >
          <el-card :class="['task-card', task.status]">
            <div class="task-header">
              <el-tag :type="getTaskTypeColor(task.taskType)">{{ getTaskTypeText(task.taskType) }}</el-tag>
              <el-tag v-if="task.status === 'completed'" type="success">已完成</el-tag>
              <el-tag v-else-if="task.status === 'pending'" type="warning">待完成</el-tag>
              <el-tag v-else type="info">已跳过</el-tag>
            </div>
            <h4>{{ task.taskName }}</h4>
            <p>{{ task.taskDescription }}</p>
            <div class="task-actions" v-if="task.status === 'pending'">
              <el-button type="success" size="small" @click="completeTask(task)">完成</el-button>
              <el-button type="info" size="small" @click="skipTask(task)">跳过</el-button>
            </div>
            <div class="task-completed" v-if="task.status === 'completed'">
              <el-icon color="#67C23A"><CircleCheck /></el-icon>
              <span>已完成于 {{ formatDate(task.completedAt) }}</span>
            </div>
          </el-card>
        </el-timeline-item>
      </el-timeline>

      <el-empty v-else description="今日暂无任务" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { CircleCheck } from '@element-plus/icons-vue'
import { getDailyTasks, completeTask as apiCompleteTask, getTaskStats } from '@/api/plan'

const selectedDate = ref(new Date())
const tasks = ref([])
const stats = ref({})

onMounted(() => {
  loadTasks()
  loadStats()
})

const loadTasks = async () => {
  try {
    const dateStr = formatDateForApi(selectedDate.value)
    const res = await getDailyTasks({ date: dateStr })
    tasks.value = res.data
  } catch (error) {
    ElMessage.error('加载任务失败')
  }
}

const loadStats = async () => {
  try {
    const res = await getTaskStats({})
    stats.value = res.data
  } catch (error) {
    console.error('加载统计失败:', error)
  }
}

const completeTask = async (task) => {
  try {
    await apiCompleteTask(task.taskId)
    task.status = 'completed'
    task.completedAt = new Date().toISOString()
    ElMessage.success('任务已完成')
    loadStats()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const skipTask = async (task) => {
  try {
    await apiCompleteTask(task.taskId) // 实际应该调用 skipTask 接口
    task.status = 'skipped'
    ElMessage.info('任务已跳过')
    loadStats()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const getTaskTypeText = (type) => {
  const map = {
    study: '学习',
    exercise: '练习',
    review: '复习'
  }
  return map[type] || type
}

const getTaskTypeColor = (type) => {
  const map = {
    study: 'primary',
    exercise: 'success',
    review: 'warning'
  }
  return map[type] || ''
}

const formatTime = (minutes) => {
  if (minutes >= 60) {
    return `${Math.floor(minutes / 60)}小时${minutes % 60}分钟`
  }
  return `${minutes}分钟`
}

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return `${date.getMonth() + 1}/${date.getDate()} ${String(date.getHours()).padStart(2, '0')}:${String(date.getMinutes()).padStart(2, '0')}`
}

const formatDateForApi = (date) => {
  const d = new Date(date)
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
}
</script>

<style scoped>
.daily-tasks {
  padding: 20px;
  max-width: 900px;
  margin: 0 auto;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.mb-4 {
  margin-bottom: 20px;
}

.stat-item {
  text-align: center;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #333;
}

.stat-label {
  font-size: 13px;
  color: #999;
  margin-top: 5px;
}

.task-card {
  transition: all 0.3s;
}

.task-card.completed {
  opacity: 0.7;
  background: #f0f9ff;
}

.task-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.task-card h4 {
  margin: 10px 0;
  color: #333;
}

.task-card p {
  color: #666;
  line-height: 1.6;
}

.task-actions {
  margin-top: 15px;
  display: flex;
  gap: 10px;
}

.task-completed {
  margin-top: 15px;
  color: #67C23A;
  display: flex;
  align-items: center;
  gap: 5px;
}
</style>
