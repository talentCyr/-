<template>
  <div class="admin-dashboard">
    <!-- 顶部统计卡片 -->
    <el-row :gutter="20" class="mb-4">
      <el-col :xs="24" :sm="12" :md="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #409EFF">
              <el-icon><User /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.userCount }}</div>
              <div class="stat-label">用户总数</div>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :xs="24" :sm="12" :md="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #67C23A">
              <el-icon><Document /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.experienceCount }}</div>
              <div class="stat-label">经验总数</div>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :xs="24" :sm="12" :md="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #E6A23C">
              <el-icon><Calendar /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.planCount }}</div>
              <div class="stat-label">计划总数</div>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :xs="24" :sm="12" :md="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #F56C6C">
              <el-icon><CircleCheck /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.todayCheckIn }}</div>
              <div class="stat-label">今日打卡</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20">
      <!-- 用户增长趋势 -->
      <el-col :xs="24" :lg="16">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>📈 用户增长趋势</span>
              <el-radio-group v-model="growthDays" size="small" @change="loadUserGrowth">
                <el-radio-button :label="7">7 天</el-radio-button>
                <el-radio-button :label="15">15 天</el-radio-button>
                <el-radio-button :label="30">30 天</el-radio-button>
              </el-radio-group>
            </div>
          </template>

          <div v-loading="growthLoading" style="height: 300px">
            <div v-if="growthData.length > 0" class="growth-chart">
              <div v-for="(item, index) in growthData" :key="index" class="growth-bar">
                <div class="bar-label">{{ item.date }}</div>
                <div class="bar-container">
                  <div
                      class="bar"
                      :style="{ height: getBarHeight(item.count) + 'px' }"
                  >
                    <span class="bar-value">{{ item.count }}</span>
                  </div>
                </div>
              </div>
            </div>
            <el-empty v-else description="暂无数据" />
          </div>
        </el-card>
      </el-col>

      <!-- 待审核经验 -->
      <el-col :xs="24" :lg="8">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>⏳ 待审核经验</span>
              <el-link type="primary" @click="loadPendingExperiences">刷新</el-link>
            </div>
          </template>

          <div v-loading="pendingLoading" class="pending-list">
            <div v-if="pendingList.length > 0">
              <div
                  v-for="item in pendingList"
                  :key="item.experienceId"
                  class="pending-item"
              >
                <div class="item-title">{{ item.title }}</div>
                <div class="item-meta">
                  <span class="item-date">{{ formatDate(item.publishTime) }}</span>
                  <el-tag size="small" type="warning">待审核</el-tag>
                </div>
                <div class="item-actions">
                  <!-- ✅ 查看按钮 -->
                  <el-button size="small" @click="viewExperience(item)">
                    查看
                  </el-button>
                  <!-- ✅ 通过按钮 - 直接传递 'approved' -->
                  <el-button size="small" type="success" @click="auditExperience(item, 'approved')">
                    通过
                  </el-button>
                  <!-- ✅ 拒绝按钮 - 直接传递 'rejected' -->
                  <el-button size="small" type="danger" @click="auditExperience(item, 'rejected')">
                    拒绝
                  </el-button>
                </div>
              </div>
            </div>
            <el-empty v-else description="暂无待审核经验" />
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- ✅ 查看详情对话框 -->
    <el-dialog v-model="viewDialogVisible" title="📄 经验详情" width="800px">
      <div v-if="currentExperience" class="experience-detail">
        <div class="detail-header">
          <h3>{{ currentExperience.title }}</h3>
          <div class="detail-meta">
            <el-tag>{{ currentExperience.categoryName }}</el-tag>
            <span>作者：{{ currentExperience.username || '未知' }}</span>
            <span>发布时间：{{ formatDate(currentExperience.publishTime) }}</span>
          </div>
        </div>
        <el-divider />
        <div class="detail-content">
          <p><strong>内容：</strong></p>
          <div class="content-text">{{ currentExperience.content }}</div>
        </div>
        <div v-if="currentExperience.tags" class="detail-tags">
          <strong>标签：</strong>
          <el-tag v-for="(tag, index) in currentExperience.tags.split(',')" :key="index" size="small" style="margin-right: 5px">
            {{ tag.trim() }}
          </el-tag>
        </div>
      </div>
      <template #footer>
        <el-button @click="viewDialogVisible = false">关闭</el-button>
        <el-button type="success" @click="auditExperience(currentExperience, 'approved')">通过</el-button>
        <el-button type="danger" @click="auditExperience(currentExperience, 'rejected')">拒绝</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { User, Document, Calendar, CircleCheck } from '@element-plus/icons-vue'
import { getDashboardStats, getPendingExperiences, getUserGrowth, auditExperience as auditExperienceApi } from '@/api/admin'

// 统计数据
const stats = ref({
  userCount: 0,
  experienceCount: 0,
  planCount: 0,
  todayCheckIn: 0
})

// 用户增长
const growthLoading = ref(false)
const growthDays = ref(7)
const growthData = ref([])

// 待审核经验
const pendingLoading = ref(false)
const pendingList = ref([])

// 查看详情
const viewDialogVisible = ref(false)
const currentExperience = ref(null)

onMounted(() => {
  loadDashboardStats()
  loadUserGrowth()
  loadPendingExperiences()
})

// ✅ 加载统计数据
const loadDashboardStats = async () => {
  try {
    const res = await getDashboardStats()
    if (res.code === 200 && res.data) {
      stats.value = {
        userCount: res.data.userCount || 0,
        experienceCount: res.data.experienceCount || 0,
        planCount: res.data.planCount || 0,
        todayCheckIn: res.data.todayCheckIn || 0
      }
    }
  } catch (error) {
    console.error('获取统计数据失败:', error)
  }
}

// ✅ 加载用户增长趋势
const loadUserGrowth = async () => {
  growthLoading.value = true
  try {
    const res = await getUserGrowth({ days: growthDays.value })
    if (res.code === 200 && res.data?.list) {
      growthData.value = res.data.list
    }
  } catch (error) {
    console.error('获取增长趋势失败:', error)
  } finally {
    growthLoading.value = false
  }
}

// ✅ 加载待审核经验
const loadPendingExperiences = async () => {
  pendingLoading.value = true
  try {
    const res = await getPendingExperiences({ page: 1, size: 10 })
    if (res.code === 200 && res.data?.list) {
      pendingList.value = res.data.list
      console.log('📋 待审核经验:', pendingList.value)
    }
  } catch (error) {
    console.error('获取待审核经验失败:', error)
  } finally {
    pendingLoading.value = false
  }
}

// ✅ 查看详情
const viewExperience = (item) => {
  console.log('👁️ 查看经验详情:', item)
  currentExperience.value = item
  viewDialogVisible.value = true
}

// ✅ 审核经验（修复版）
const auditExperience = async (item, status) => {
  console.log('========================================')
  console.log('📝 审核经验')
  console.log('  - item:', item)
  console.log('  - experienceId:', item?.experienceId)
  console.log('  - status:', status)
  console.log('  - status 类型:', typeof status)
  console.log('========================================')

  // ✅ 验证参数
  if (!item || !item.experienceId) {
    ElMessage.error('经验 ID 不能为空')
    return
  }

  if (!status || (status !== 'approved' && status !== 'rejected')) {
    ElMessage.error('审核状态必须为 approved 或 rejected')
    return
  }

  try {
    // 如果是在对话框中操作，先关闭对话框
    if (viewDialogVisible.value) {
      await ElMessageBox.confirm(
          `确定要${status === 'approved' ? '通过' : '拒绝'}此经验吗？`,
          '提示',
          { type: 'warning' }
      )
    }

    // ✅ 确保传递正确的参数
    const requestData = {
      status: status  // ✅ 直接传递字符串 'approved' 或 'rejected'
    }

    console.log('📤 发送审核请求:', {
      id: item.experienceId,
      data: requestData
    })

    const res = await auditExperienceApi(item.experienceId, requestData)

    console.log('📥 审核响应:', res)

    if (res.code === 200) {
      ElMessage.success('审核成功')
      viewDialogVisible.value = false
      currentExperience.value = null
      loadPendingExperiences()
      loadDashboardStats()
    } else {
      ElMessage.error(res.message || '审核失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('❌ 审核失败:', error)
      console.error('❌ 错误详情:', error.response?.data)
      ElMessage.error('审核失败：' + (error.response?.data?.message || error.message))
    }
  }
}

// 计算柱状图高度
const getBarHeight = (count) => {
  const maxCount = Math.max(...growthData.value.map(item => item.count), 1)
  return (count / maxCount) * 200 + 20
}

// 格式化日期
const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
}
</script>

<style scoped>
.admin-dashboard {
  padding: 20px;
}

.mb-4 {
  margin-bottom: 20px;
}

.stat-card {
  margin-bottom: 20px;
}

.stat-content {
  display: flex;
  align-items: center;
  gap: 15px;
}

.stat-icon {
  width: 50px;
  height: 50px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 24px;
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #333;
}

.stat-label {
  font-size: 14px;
  color: #999;
  margin-top: 5px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.growth-chart {
  display: flex;
  align-items: flex-end;
  justify-content: space-around;
  height: 250px;
  padding: 20px 10px;
}

.growth-bar {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 5px;
}

.bar-label {
  font-size: 12px;
  color: #999;
}

.bar-container {
  height: 220px;
  display: flex;
  align-items: flex-end;
}

.bar {
  width: 30px;
  background: linear-gradient(180deg, #409EFF 0%, #67C23A 100%);
  border-radius: 4px 4px 0 0;
  display: flex;
  align-items: flex-start;
  justify-content: center;
  padding-top: 5px;
  transition: height 0.3s;
}

.bar-value {
  color: white;
  font-size: 12px;
  font-weight: bold;
}

.pending-list {
  max-height: 400px;
  overflow-y: auto;
}

.pending-item {
  padding: 15px 0;
  border-bottom: 1px solid #eee;
}

.pending-item:last-child {
  border-bottom: none;
}

.item-title {
  font-size: 14px;
  color: #333;
  margin-bottom: 8px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.item-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.item-date {
  font-size: 12px;
  color: #999;
}

.item-actions {
  display: flex;
  gap: 10px;
}

.experience-detail h3 {
  margin-bottom: 15px;
  color: #333;
}

.detail-meta {
  display: flex;
  gap: 15px;
  color: #666;
  font-size: 14px;
  margin-bottom: 15px;
}

.content-text {
  line-height: 1.8;
  color: #333;
  white-space: pre-wrap;
  max-height: 300px;
  overflow-y: auto;
}

.detail-tags {
  margin-top: 15px;
}
</style>
