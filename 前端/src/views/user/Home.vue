<template>
  <div class="user-home">
    <el-row :gutter="20">
      <!-- 左侧：用户信息卡片 -->
      <el-col :xs="24" :lg="8">
        <el-card class="user-card">
          <div class="user-info">
            <el-avatar :size="80" :src="userInfo.avatarUrl || defaultAvatar" />
            <h3 class="nickname">{{ userInfo.nickname || userInfo.username || '用户' }}</h3>
            <p class="username">@{{ userInfo.username || 'unknown' }}</p>

            <div class="stats-row">
              <div class="stat-item">
                <span class="stat-value">{{ userStats.totalPlans || 0 }}</span>
                <span class="stat-label">计划</span>
              </div>
              <div class="stat-item">
                <span class="stat-value">{{ userStats.totalExperiences || 0 }}</span>
                <span class="stat-label">经验</span>
              </div>
              <div class="stat-item">
                <span class="stat-value">{{ userInfo.totalPoints || 0 }}</span>
                <span class="stat-label">积分</span>
              </div>
            </div>

            <el-button type="primary" size="small" @click="$router.push('/user/profile')" style="margin-top: 15px">
              编辑资料
            </el-button>
          </div>
        </el-card>

        <el-card class="mt-4">
          <template #header>
            <span>连续学习</span>
          </template>
          <div class="continuous-days">
            <el-progress
                type="dashboard"
                :percentage="Math.min((userStats.continuousDays || 0) * 3.33, 100)"
                :format="() => (userStats.continuousDays || 0) + '天'"
            />
          </div>
        </el-card>

        <el-card class="mt-4">
          <template #header>
            <span>账号信息</span>
          </template>
          <el-descriptions :column="1" size="small">
            <el-descriptions-item label="用户等级">
              <el-tag size="small">LV.{{ userInfo.userLevel || 1 }}</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="邮箱">
              {{ userInfo.email || '未设置' }}
            </el-descriptions-item>
            <el-descriptions-item label="手机">
              {{ userInfo.phone || '未设置' }}
            </el-descriptions-item>
            <el-descriptions-item label="注册时间">
              {{ formatDate(userInfo.createdAt) }}
            </el-descriptions-item>
          </el-descriptions>
        </el-card>
      </el-col>

      <!-- 右侧：内容区域 -->
      <el-col :xs="24" :lg="16">
        <!-- 快速操作 -->
        <el-card class="quick-actions">
          <el-row :gutter="20">
            <el-col :span="8">
              <el-button class="action-btn" @click="$router.push('/plan/create')">
                <el-icon><Plus /></el-icon>
                创建计划
              </el-button>
            </el-col>
            <el-col :span="8">
              <el-button class="action-btn" type="success" @click="$router.push('/experience/publish')">
                <el-icon><Document /></el-icon>
                发布经验
              </el-button>
            </el-col>
            <el-col :span="8">
              <el-button class="action-btn" type="warning" @click="$router.push('/wrong-book')">
                <el-icon><Collection /></el-icon>
                错题本
              </el-button>
            </el-col>
          </el-row>
        </el-card>

        <!-- 进行中的计划 -->
        <el-card class="mt-4">
          <template #header>
            <div class="card-header">
              <span>进行中的计划</span>
              <el-link type="primary" @click="$router.push('/plan')">查看全部</el-link>
            </div>
          </template>
          <el-timeline v-if="ongoingPlans.length">
            <el-timeline-item
                v-for="plan in ongoingPlans"
                :key="plan.planId"
                :timestamp="formatDate(plan.createdAt)"
            >
              <el-card shadow="hover">
                <h4>{{ plan.planName }}</h4>
                <p>目标：{{ plan.targetScore || '未设置' }}</p>
                <el-progress :percentage="50" :format="() => '进行中'" />
                <div style="margin-top: 10px;">
                  <el-button size="small" @click="$router.push(`/plan/${plan.planId}`)">查看详情</el-button>
                </div>
              </el-card>
            </el-timeline-item>
          </el-timeline>
          <el-empty v-else description="暂无进行中的计划">
            <el-button type="primary" @click="$router.push('/plan/create')">创建第一个计划</el-button>
          </el-empty>
        </el-card>

        <!-- 最近发布的经验 -->
        <el-card class="mt-4">
          <template #header>
            <div class="card-header">
              <span>最近发布的经验</span>
              <el-link type="primary" @click="$router.push('/experience')">查看全部</el-link>
            </div>
          </template>
          <div v-if="recentExperiences.length">
            <ExperienceCard v-for="exp in recentExperiences" :key="exp.experienceId" :data="exp" />
          </div>
          <el-empty v-else description="暂无发布的经验">
            <el-button type="primary" @click="$router.push('/experience/publish')">发布第一个经验</el-button>
          </el-empty>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { Plus, Document, Collection } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import ExperienceCard from '@/components/ExperienceCard.vue'
import { getPlanList } from '@/api/plan'
import { getExperienceList } from '@/api/experience'

const router = useRouter()
const userStore = useUserStore()

// 从 Pinia Store 获取用户信息
const userInfo = computed(() => userStore.userInfo || {})
const defaultAvatar = 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png'

// 用户统计数据
const userStats = ref({
  totalPlans: 0,
  ongoingPlans: 0,
  totalExperiences: 0,
  continuousDays: 0
})

// 进行中的计划
const ongoingPlans = ref([])

// 最近发布的经验
const recentExperiences = ref([])

// 格式化日期
const formatDate = (dateStr) => {
  if (!dateStr) return '未知'
  const date = new Date(dateStr)
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
}

// 加载用户统计数据
const loadUserStats = async () => {
  try {
    // 加载计划统计
    const planRes = await getPlanList({ page: 1, size: 100, status: 'ongoing' })
    userStats.value.totalPlans = planRes.data?.total || 0
    userStats.value.ongoingPlans = planRes.data?.records?.length || 0
    ongoingPlans.value = planRes.data?.records?.slice(0, 3) || []

    // 加载经验统计
    const expRes = await getExperienceList({ page: 1, size: 100 })
    userStats.value.totalExperiences = expRes.data?.total || 0
    recentExperiences.value = expRes.data?.records?.slice(0, 3) || []

    // 连续学习天数（简化，实际应从后端获取）
    userStats.value.continuousDays = 7
  } catch (error) {
    console.error('加载用户统计失败:', error)
  }
}

onMounted(async () => {
  // 检查是否登录
  if (!userStore.token) {
    router.push('/login')
    return
  }

  // 加载用户数据
  await loadUserStats()
})
</script>

<style scoped>
.user-home {
  padding: 20px;
}

.user-card {
  text-align: center;
}

.user-info {
  padding: 20px;
}

.nickname {
  margin: 15px 0 5px;
  font-size: 20px;
  color: #333;
}

.username {
  color: #999;
  margin-bottom: 20px;
}

.stats-row {
  display: flex;
  justify-content: space-around;
  padding: 15px 0;
  border-top: 1px solid #eee;
  border-bottom: 1px solid #eee;
}

.stat-item {
  text-align: center;
}

.stat-value {
  display: block;
  font-size: 24px;
  font-weight: bold;
  color: #409eff;
}

.stat-label {
  font-size: 13px;
  color: #999;
}

.mt-4 {
  margin-top: 20px;
}

.quick-actions {
  padding: 10px 0;
}

.action-btn {
  width: 100%;
  height: 50px;
  font-size: 14px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.continuous-days {
  display: flex;
  justify-content: center;
  padding: 20px;
}
</style>
