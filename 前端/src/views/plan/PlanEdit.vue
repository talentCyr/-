<template>
  <div class="plan-edit">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>编辑计划</span>
          <el-button @click="goBack">返回</el-button>
        </div>
      </template>

      <el-form :model="form" label-width="100px" v-loading="loading">
        <el-form-item label="计划名称">
          <el-input v-model="form.planName" placeholder="请输入计划名称" />
        </el-form-item>
        <el-form-item label="目标分数/学校">
          <el-input v-model="form.targetScore" placeholder="如：350 分、浙江大学" />
        </el-form-item>
        <el-form-item label="备考周期">
          <el-date-picker
              v-model="dateRange"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              value-format="YYYY-MM-DD"
              style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="每日时长">
          <el-slider v-model="form.dailyHours" :min="1" :max="10" :step="0.5" show-input />
        </el-form-item>
        <el-form-item label="基础水平">
          <el-select v-model="form.baseLevel" placeholder="请选择基础水平">
            <el-option label="初学者" value="beginner" />
            <el-option label="中级" value="intermediate" />
            <el-option label="高级" value="advanced" />
          </el-select>
        </el-form-item>
        <el-form-item label="计划状态">
          <el-tag :type="getStatusType(form.planStatus)">{{ getStatusText(form.planStatus) }}</el-tag>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="submit" :loading="submitting">保存修改</el-button>
          <el-button @click="goBack">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getPlanDetail, updatePlan } from '@/api/plan'

const router = useRouter()
const route = useRoute()

const loading = ref(false)
const submitting = ref(false)
const dateRange = ref([])

const form = reactive({
  planName: '',
  targetScore: '',
  startDate: '',
  endDate: '',
  dailyHours: 2,
  baseLevel: 'beginner',
  planStatus: 'ongoing'
})

// 获取状态类型
const getStatusType = (status) => {
  const typeMap = {
    ongoing: 'success',
    completed: 'info',
    paused: 'warning',
    draft: 'info'
  }
  return typeMap[status] || 'info'
}

// 获取状态文本
const getStatusText = (status) => {
  const textMap = {
    ongoing: '进行中',
    completed: '已完成',
    paused: '已暂停',
    draft: '草稿'
  }
  return textMap[status] || status
}

// 加载计划详情
onMounted(async () => {
  const planId = route.params.id
  if (!planId) {
    ElMessage.error('计划 ID 不存在')
    router.push('/plan')
    return
  }

  loading.value = true
  try {
    const res = await getPlanDetail(planId)
    const plan = res.data

    form.planName = plan.planName || ''
    form.targetScore = plan.targetScore || ''
    form.startDate = plan.startDate || ''
    form.endDate = plan.endDate || ''
    form.dailyHours = plan.dailyHours || 2
    form.baseLevel = plan.baseLevel || 'beginner'
    form.planStatus = plan.planStatus || 'ongoing'

    if (plan.startDate && plan.endDate) {
      dateRange.value = [plan.startDate, plan.endDate]
    }
  } catch (error) {
    console.error('加载失败:', error)
    ElMessage.error('加载计划详情失败：' + (error.response?.data?.message || error.message))
    router.push('/plan')
  } finally {
    loading.value = false
  }
})

// 提交保存
const submit = async () => {
  if (!dateRange.value || dateRange.value.length !== 2) {
    return ElMessage.warning('请选择备考周期')
  }

  submitting.value = true
  try {
    const payload = {
      planName: form.planName,
      targetScore: form.targetScore,
      startDate: dateRange.value[0],
      endDate: dateRange.value[1],
      dailyHours: parseFloat(form.dailyHours),
      baseLevel: form.baseLevel
    }

    await updatePlan(route.params.id, payload)
    ElMessage.success('保存成功')
    router.push('/plan')
  } catch (error) {
    console.error('保存失败:', error)
    ElMessage.error('保存失败：' + (error.response?.data?.message || error.message))
  } finally {
    submitting.value = false
  }
}

// 返回
const goBack = () => {
  router.push('/plan')
}
</script>

<style scoped>
.plan-edit {
  padding: 20px;
  max-width: 800px;
  margin: 0 auto;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
