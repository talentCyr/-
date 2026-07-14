<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getExperienceList, auditExperience, getAuditStats } from '@/api/admin'

const loading = ref(false)
const experienceList = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const filterStatus = ref('all')

const stats = ref({
  total: 0,
  pending: 0,
  approved: 0,
  rejected: 0
})

onMounted(() => {
  loadExperienceList()
  loadAuditStats()
})

// ✅ 加载经验列表
const loadExperienceList = async () => {
  loading.value = true
  try {
    const params = {
      page: currentPage.value,
      size: pageSize.value
    }

    if (filterStatus.value !== 'all') {
      params.status = filterStatus.value
    }

    const res = await getExperienceList(params)

    if (res.code === 200 && res.data) {
      // ✅ 处理 PageResult 格式
      experienceList.value = res.data.records || res.data.list || []
      total.value = res.data.total || 0
      console.log('📋 经验列表:', experienceList.value)
    }
  } catch (error) {
    console.error('❌ 加载经验列表失败:', error)
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}

// ✅ 加载审核统计
const loadAuditStats = async () => {
  try {
    const res = await getAuditStats()
    if (res.code === 200 && res.data) {
      stats.value = res.data
      console.log('📊 审核统计:', stats.value)
    }
  } catch (error) {
    console.error('❌ 加载审核统计失败:', error)
  }
}

// ✅ 审核经验（修复：正确传递 experienceId）
const handleAuditExperience = async (item, status) => {
  console.log('📝 审核经验:', {
    experienceId: item.experienceId,
    status
  })

  try {
    await ElMessageBox.confirm(
        `确定要${status === 'approved' ? '通过' : '拒绝'}此经验吗？`,
        '提示',
        { type: 'warning' }
    )

    // ✅ 确保传递的是 experienceId（数字），不是整个 item 对象
    const res = await auditExperience(item.experienceId, {
      status,
      reason: status === 'rejected' ? '审核不通过' : ''
    })

    if (res.code === 200) {
      ElMessage.success('审核成功')
      loadExperienceList()
      loadAuditStats()
    } else {
      ElMessage.error(res.message || '审核失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('❌ 审核失败:', error)
      console.error('❌ 错误详情:', error.response?.data)
      ElMessage.error('审核失败')
    }
  }
}

// 获取状态类型
const getStatusType = (status) => {
  const map = { pending: 'warning', approved: 'success', rejected: 'danger' }
  return map[status] || 'info'
}

// 获取状态文本
const getStatusText = (status) => {
  const map = { pending: '待审核', approved: '已通过', rejected: '已拒绝' }
  return map[status] || status
}

// 格式化日期
const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')} ${String(date.getHours()).padStart(2, '0')}:${String(date.getMinutes()).padStart(2, '0')}`
}
</script>

<!-- 审核按钮部分 -->
<template #default="scope">
  <el-button
      size="small"
      @click="viewExperience(scope.row)"
  >
    查看
  </el-button>
  <el-button
      v-if="scope.row.reviewStatus === 'pending'"
      size="small"
      type="success"
      @click="handleAuditExperience(scope.row, 'approved')" >
  通过
  </el-button>
  <el-button
      v-if="scope.row.reviewStatus === 'pending'"
      size="small"
      type="danger"
      @click="handleAuditExperience(scope.row, 'rejected')" >
  拒绝
  </el-button>
</template>

<script setup>
// ✅ 审核经验（修复版）
const handleAuditExperience = async (item, status) => {
  console.log('📝 审核经验:')
  console.log('  - experienceId:', item.experienceId)
  console.log('  - status:', status)
  console.log('  - status 类型:', typeof status)

  // ✅ 验证参数
  if (!item.experienceId) {
    ElMessage.error('经验 ID 不能为空')
    return
  }
  if (!status) {
    ElMessage.error('审核状态不能为空')
    return
  }

  try {
    await ElMessageBox.confirm(
        `确定要${status === 'approved' ? '通过' : '拒绝'}此经验吗？`,
        '提示',
        { type: 'warning' }
    )

    // ✅ 确保传递正确的参数
    const requestData = {
      status: status,  // ✅ 明确赋值
      reason: status === 'rejected' ? '审核不通过' : ''
    }

    console.log('📤 发送审核请求:', {
      id: item.experienceId,
      data: requestData
    })

    const res = await auditExperience(item.experienceId, requestData)

    console.log('📥 审核响应:', res)

    if (res.code === 200) {
      ElMessage.success('审核成功')
      loadExperienceList()
      loadAuditStats()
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
</script>
