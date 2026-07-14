<template>
  <div class="admin-plans">
    <el-card>
      <template #header>
        <span>📅 计划管理</span>
      </template>

      <el-table :data="plans" v-loading="loading" style="width: 100%">
        <el-table-column prop="planId" label="ID" width="80" />
        <el-table-column prop="planName" label="计划名称" />
        <el-table-column prop="categoryName" label="分类" width="120" />
        <el-table-column prop="targetScore" label="目标" width="150" />
        <el-table-column prop="planStatus" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.planStatus)">
              {{ getStatusText(scope.row.planStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="180" />
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="scope">
            <el-button size="small" type="danger" @click="deletePlan(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
          v-model:current-page="currentPage"
          :page-size="10"
          :total="total"
          @current-change="loadPlans"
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
const plans = ref([])
const currentPage = ref(1)
const total = ref(0)

onMounted(() => {
  loadPlans()
})

const loadPlans = async () => {
  loading.value = true
  try {
    // TODO: 调用 API 获取计划列表
    plans.value = [
      { planId: 1, planName: '考研数学 90 天计划', categoryName: '考研', targetScore: '140 分', planStatus: 'ongoing', createdAt: '2026-03-18 10:00:00' }
    ]
    total.value = 1
  } catch (error) {
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}

const getStatusType = (status) => {
  const map = { ongoing: 'primary', completed: 'success', paused: 'warning' }
  return map[status] || ''
}

const getStatusText = (status) => {
  const map = { ongoing: '进行中', completed: '已完成', paused: '已暂停' }
  return map[status] || status
}

const deletePlan = async (plan) => {
  try {
    await ElMessageBox.confirm('确定删除该计划吗？', '提示', { type: 'warning' })
    plans.value = plans.value.filter(p => p.planId !== plan.planId)
    ElMessage.success('删除成功')
  } catch (error) {
    if (error !== 'cancel') ElMessage.error('操作失败')
  }
}
</script>

<style scoped>
.admin-plans {
  padding: 20px;
}
</style>
