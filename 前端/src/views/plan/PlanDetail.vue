<template>
  <div class="plan-detail">
    <el-card v-loading="loading">
      <template #header>
        <div class="card-header">
          <el-button @click="$router.back()">
            <el-icon><ArrowLeft /></el-icon>
            返回
          </el-button>
          <el-button type="danger" @click="deletePlan">删除计划</el-button>
        </div>
      </template>

      <div v-if="plan" class="detail-content">
        <h1 class="title">{{ plan.planName }}</h1>

        <el-descriptions :column="2" border>
          <el-descriptions-item label="计划名称">{{ plan.planName }}</el-descriptions-item>
          <el-descriptions-item label="考试类别">{{ plan.categoryName }}</el-descriptions-item>
          <el-descriptions-item label="目标分数">{{ plan.targetScore }}</el-descriptions-item>
          <el-descriptions-item label="每日时长">{{ plan.dailyHours }}小时</el-descriptions-item>
          <el-descriptions-item label="开始日期">{{ plan.startDate }}</el-descriptions-item>
          <el-descriptions-item label="结束日期">{{ plan.endDate }}</el-descriptions-item>
          <el-descriptions-item label="基础水平">{{ getBaseLevelText(plan.baseLevel) }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="getStatusType(plan.planStatus)">
              {{ getStatusText(plan.planStatus) }}
            </el-tag>
          </el-descriptions-item>
        </el-descriptions>

        <el-divider content-position="left">学习阶段</el-divider>

        <el-timeline v-if="planStructure?.stages">
          <el-timeline-item
              v-for="stage in planStructure.stages"
              :key="stage.stageName"
              :timestamp="`第${stage.startDay}-${stage.endDay}天`"
              placement="top"
          >
            <el-card>
              <h4>{{ stage.stageName }}</h4>
              <p>{{ stage.description }}</p>
              <div class="task-tags">
                <el-tag v-for="task in stage.tasks" :key="task.name" size="small" style="margin: 5px">
                  {{ task.name }} ({{ task.duration }}分钟)
                </el-tag>
              </div>
            </el-card>
          </el-timeline-item>
        </el-timeline>

        <el-empty v-else description="暂无学习阶段" />
      </div>

      <el-empty v-else description="计划不存在或已被删除" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowLeft } from '@element-plus/icons-vue'
import { getPlanDetail, deletePlan as deletePlanApi } from '@/api/plan'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const plan = ref(null)

const planStructure = computed(() => {
  if (!plan.value?.planStructure) return null
  try {
    return JSON.parse(plan.value.planStructure)
  } catch (e) {
    return null
  }
})

onMounted(async () => {
  await loadPlanDetail()
})

const loadPlanDetail = async () => {
  loading.value = true
  try {
    const res = await getPlanDetail(route.params.id)
    plan.value = res.data
  } catch (error) {
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}

const deletePlan = async () => {
  try {
    await ElMessageBox.confirm('确定删除该计划吗？', '提示', { type: 'warning' })
    await deletePlanApi(route.params.id)
    ElMessage.success('删除成功')
    router.push('/plan')
  } catch (error) {
    if (error !== 'cancel') ElMessage.error('删除失败')
  }
}

const getBaseLevelText = (level) => {
  const map = { beginner: '零基础', intermediate: '有一定基础', advanced: '基础较好' }
  return map[level] || level
}

const getStatusType = (status) => {
  const map = { ongoing: 'primary', completed: 'success', paused: 'warning' }
  return map[status] || ''
}

const getStatusText = (status) => {
  const map = { ongoing: '进行中', completed: '已完成', paused: '已暂停' }
  return map[status] || status
}
</script>

<style scoped>
.plan-detail {
  padding: 20px;
  max-width: 900px;
  margin: 0 auto;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.title {
  font-size: 24px;
  color: #333;
  margin-bottom: 20px;
}

.task-tags {
  margin-top: 10px;
}

:deep(.el-timeline-item__timestamp) {
  font-weight: bold;
  color: #409EFF;
}
</style>
