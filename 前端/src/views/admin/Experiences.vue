<template>
  <div class="admin-experiences">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>📝 经验审核</span>
          <el-radio-group v-model="statusFilter" @change="loadExperiences">
            <el-radio-button label="all">全部</el-radio-button>
            <el-radio-button label="pending">待审核</el-radio-button>
            <el-radio-button label="approved">已通过</el-radio-button>
            <el-radio-button label="rejected">已拒绝</el-radio-button>
          </el-radio-group>
        </div>
      </template>

      <el-table :data="experiences" v-loading="loading" style="width: 100%">
        <el-table-column prop="experienceId" label="ID" width="80" />
        <el-table-column prop="title" label="标题" />
        <el-table-column prop="categoryName" label="分类" width="120" />
        <el-table-column prop="nickname" label="作者" width="120" />
        <el-table-column prop="reviewStatus" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.reviewStatus)">
              {{ getStatusText(scope.row.reviewStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="publishTime" label="发布时间" width="180" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <el-button size="small" @click="viewDetail(scope.row)">查看</el-button>
            <el-button v-if="scope.row.reviewStatus === 'pending'" size="small" type="success" @click="approve(scope.row)">通过</el-button>
            <el-button v-if="scope.row.reviewStatus === 'pending'" size="small" type="danger" @click="reject(scope.row)">拒绝</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
          v-model:current-page="currentPage"
          :page-size="10"
          :total="total"
          @current-change="loadExperiences"
          layout="total, prev, pager, next"
          style="margin-top: 20px; justify-content: center"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const experiences = ref([])
const currentPage = ref(1)
const total = ref(0)
const statusFilter = ref('all')

onMounted(() => {
  loadExperiences()
})

const loadExperiences = async () => {
  loading.value = true
  try {
    // TODO: 调用 API 获取经验列表
    experiences.value = [
      { experienceId: 1, title: '考研数学备考经验', categoryName: '考研', nickname: '张三', reviewStatus: 'pending', publishTime: '2026-03-18 10:00:00' }
    ]
    total.value = 1
  } catch (error) {
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}

const getStatusType = (status) => {
  const map = { pending: 'warning', approved: 'success', rejected: 'danger' }
  return map[status] || ''
}

const getStatusText = (status) => {
  const map = { pending: '待审核', approved: '已通过', rejected: '已拒绝' }
  return map[status] || status
}

const viewDetail = (exp) => {
  ElMessage.info('查看功能开发中')
}

const approve = async (exp) => {
  try {
    await ElMessageBox.confirm('确定通过该经验吗？', '提示', { type: 'warning' })
    exp.reviewStatus = 'approved'
    ElMessage.success('已通过')
  } catch (error) {
    if (error !== 'cancel') ElMessage.error('操作失败')
  }
}

const reject = async (exp) => {
  try {
    await ElMessageBox.confirm('确定拒绝该经验吗？', '提示', { type: 'warning' })
    exp.reviewStatus = 'rejected'
    ElMessage.success('已拒绝')
  } catch (error) {
    if (error !== 'cancel') ElMessage.error('操作失败')
  }
}
</script>

<style scoped>
.admin-experiences {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>

