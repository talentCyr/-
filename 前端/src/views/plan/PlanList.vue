<template>
  <div class="plan-list-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <h2>我的备考计划</h2>
      <el-button type="primary" @click="handleCreate">
        <el-icon><Plus /></el-icon>
        创建新计划
      </el-button>
    </div>

    <!-- 筛选区域 -->
    <el-card class="filter-card">
      <el-form :inline="true" :model="filterForm">
        <el-form-item label="考试类型">
          <el-select v-model="filterForm.categoryId" placeholder="全部" clearable style="width: 150px">
            <el-option label="考研" :value="1" />
            <el-option label="公务员" :value="4" />
            <el-option label="四六级" :value="7" />
            <el-option label="教师资格" :value="10" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="filterForm.status" placeholder="全部" clearable style="width: 120px">
            <el-option label="进行中" value="ongoing" />
            <el-option label="已完成" value="completed" />
            <el-option label="已暂停" value="paused" />
            <el-option label="草稿" value="draft" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadPlans">查询</el-button>
          <el-button @click="resetFilter">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 计划列表 -->
    <el-row :gutter="20" class="plan-grid">
      <el-col :xs="24" :sm="12" :md="8" :lg="6" v-for="plan in planList" :key="plan.planId">
        <el-card shadow="hover" class="plan-card">
          <template #header>
            <div class="card-header">
              <span class="plan-name">{{ plan.planName }}</span>
              <el-tag :type="getStatusType(plan.planStatus)" size="small">
                {{ getStatusText(plan.planStatus) }}
              </el-tag>
            </div>
          </template>

          <div class="card-body">
            <div class="info-row">
              <el-icon><Document /></el-icon>
              <span>{{ plan.categoryName }}</span>
            </div>
            <div class="info-row">
              <el-icon><Calendar /></el-icon>
              <span>{{ plan.startDate }} 至 {{ plan.endDate }}</span>
            </div>
            <div class="info-row">
              <el-icon><Clock /></el-icon>
              <span>每日 {{ plan.dailyHours }} 小时</span>
            </div>

<!--            &lt;!&ndash; 进度条 &ndash;&gt;-->
<!--            <div class="progress-section">-->
<!--              <div class="progress-label">-->
<!--                <span>学习进度</span>-->
<!--                <span>{{ plan.progress }}%</span>-->
<!--              </div>-->
<!--              <el-progress :percentage="plan.progress" :status="plan.progress >= 100 ? 'success' : ''" />-->
<!--            </div>-->

            <!-- 统计信息 -->
            <div class="stats-row">
              <div class="stat-item">
                <span class="stat-value">{{ plan.completedTasks }}</span>
                <span class="stat-label"></span>
              </div>
              <div class="stat-item">
                <span class="stat-value">{{ plan.totalTasks }}</span>
                <span class="stat-label"></span>
              </div>
              <div class="stat-item">
                <span class="stat-value">{{ plan.remainingDays }}</span>
                <span class="stat-label"></span>
              </div>
            </div>
          </div>

          <template #footer>
            <div class="card-footer">
              <el-button size="small" @click="handleView(plan)">查看</el-button>
<!--              <el-button size="small" type="primary" @click="handleEdit(plan)">编辑</el-button>-->
              <el-dropdown trigger="click">
                <el-button size="small">
                  更多<el-icon class="el-icon--right"><ArrowDown /></el-icon>
                </el-button>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item @click="handlePause(plan)" v-if="plan.planStatus === 'ongoing'">
                      暂停计划
                    </el-dropdown-item>
                    <el-dropdown-item @click="handleResume(plan)" v-if="plan.planStatus === 'paused'">
                      恢复计划
                    </el-dropdown-item>
                    <el-dropdown-item @click="handleCopy(plan)">复制计划</el-dropdown-item>
                    <el-dropdown-item divided @click="handleDelete(plan)" style="color: #f56c6c">
                      删除计划
                    </el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </div>
          </template>
        </el-card>
      </el-col>
    </el-row>

    <!-- 空状态 -->
    <el-empty v-if="planList.length === 0" description="暂无备考计划">
      <el-button type="primary" @click="handleCreate">创建第一个计划</el-button>
    </el-empty>

    <!-- 分页 -->
    <div class="pagination-container" v-if="total > pageSize">
      <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
          @size-change="loadPlans"
          @current-change="loadPlans"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Document, Calendar, Clock, ArrowDown } from '@element-plus/icons-vue'
import { getPlanList, deletePlan, updatePlanStatus } from '@/api/plan'

const router = useRouter()

// 筛选表单
const filterForm = reactive({
  categoryId: null,
  status: ''
})

// 列表数据
const planList = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const loading = ref(false)

// 加载计划列表
const loadPlans = async () => {
  loading.value = true
  try {
    const res = await getPlanList({
      page: currentPage.value,
      size: pageSize.value,
      ...filterForm
    })
    planList.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (error) {
    ElMessage.error('加载计划列表失败')
  } finally {
    loading.value = false
  }
}

// 重置筛选
const resetFilter = () => {
  filterForm.categoryId = null
  filterForm.status = ''
  currentPage.value = 1
  loadPlans()
}

// 创建计划
const handleCreate = () => {
  router.push('/plan/ai-generate')
}

// 查看详情
const handleView = (plan) => {
  router.push(`/plan/${plan.planId}`)
}

// 编辑计划
const handleEdit = (plan) => {
  router.push(`/plan/edit/${plan.planId}`)
}

// 暂停计划
const handlePause = async (plan) => {
  try {
    await ElMessageBox.confirm('确定要暂停这个计划吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await updatePlanStatus(plan.planId, 'paused')
    ElMessage.success('计划已暂停')
    loadPlans()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('操作失败')
    }
  }
}

// 恢复计划
const handleResume = async (plan) => {
  try {
    await updatePlanStatus(plan.planId, 'ongoing')
    ElMessage.success('计划已恢复')
    loadPlans()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

// 复制计划
const handleCopy = (plan) => {
  ElMessage.info('复制功能开发中')
  // TODO: 实现复制计划逻辑
}

// 删除计划
const handleDelete = async (plan) => {
  try {
    await ElMessageBox.confirm('确定要删除这个计划吗？删除后无法恢复！', '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'error'
    })
    await deletePlan(plan.planId)
    ElMessage.success('计划已删除')
    loadPlans()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

// 获取状态类型
const getStatusType = (status) => {
  const typeMap = {
    ongoing: 'success',
    completed: 'info',
    paused: 'warning',
    draft: 'info',
    archived: 'info'
  }
  return typeMap[status] || 'info'
}

// 获取状态文本
const getStatusText = (status) => {
  const textMap = {
    ongoing: '进行中',
    completed: '已完成',
    paused: '已暂停',
    draft: '草稿',
    archived: '已归档'
  }
  return textMap[status] || status
}

// 生命周期
onMounted(() => {
  loadPlans()
})
</script>

<style scoped>
.plan-list-page {
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0;
  color: #333;
}

.filter-card {
  margin-bottom: 20px;
}

.plan-grid {
  margin-bottom: 20px;
}

.plan-card {
  margin-bottom: 20px;
  transition: transform 0.3s;
}

.plan-card:hover {
  transform: translateY(-5px);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.plan-name {
  font-weight: bold;
  font-size: 16px;
  color: #333;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  max-width: 200px;
}

.card-body {
  padding: 10px 0;
}

.info-row {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 10px;
  color: #666;
  font-size: 14px;
}

.info-row .el-icon {
  color: #409eff;
}

.progress-section {
  margin: 15px 0;
}

.progress-label {
  display: flex;
  justify-content: space-between;
  margin-bottom: 8px;
  font-size: 13px;
  color: #666;
}

.stats-row {
  display: flex;
  justify-content: space-around;
  padding: 10px 0;
  border-top: 1px solid #eee;
  margin-top: 10px;
}

.stat-item {
  text-align: center;
}

.stat-value {
  display: block;
  font-size: 18px;
  font-weight: bold;
  color: #409eff;
}

.stat-label {
  font-size: 12px;
  color: #999;
}

.card-footer {
  display: flex;
  justify-content: space-between;
  gap: 10px;
}

.pagination-container {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}

/* 响应式调整 */
@media (max-width: 768px) {
  .page-header {
    flex-direction: column;
    gap: 15px;
    align-items: flex-start;
  }

  .card-footer {
    flex-direction: column;
  }

  .card-footer .el-button {
    width: 100%;
  }
}
</style>
