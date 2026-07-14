<template>
  <div class="plan-create">
    <el-steps :active="activeStep" finish-status="success" align-center>
      <el-step title="目标设置" />
      <el-step title="计划生成" />
      <el-step title="确认保存" />
    </el-steps>

    <el-card class="mt-4">
      <!-- 步骤 1: 表单 -->
      <div v-if="activeStep === 0">
        <el-form :model="form" label-width="100px">
          <el-form-item label="考试类型">
            <el-cascader
                v-model="form.categoryId"
                :options="categoryOptions"
                :props="{ value: 'categoryId', label: 'categoryName', children: 'children' }"
                @change="handleCategoryChange"
            />
          </el-form-item>
          <el-form-item label="目标分数/学校">
            <el-input v-model="form.targetScore" />
          </el-form-item>
          <el-form-item label="备考周期">
            <el-date-picker
                v-model="dateRange"
                type="daterange"
                range-separator="至"
                start-placeholder="开始日期"
                end-placeholder="结束日期"
                value-format="YYYY-MM-DD"
            />
          </el-form-item>
          <el-form-item label="每日时长">
            <el-slider v-model="form.dailyHours" :min="1" :max="10" :step="0.5" show-input />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="nextStep">下一步：智能生成</el-button>
          </el-form-item>
        </el-form>
      </div>

      <!-- 步骤 2: 预览 -->
      <div v-if="activeStep === 1">
        <h3>智能生成预览</h3>
        <el-timeline>
          <el-timeline-item
              v-for="stage in generatedPlan.stages"
              :key="stage.stageName"
              :timestamp="stage.description"
          >
            {{ stage.stageName }} (第{{ stage.startDay }}-{{ stage.endDay }}天)
          </el-timeline-item>
        </el-timeline>
        <el-button @click="activeStep = 0">返回修改</el-button>
        <el-button type="primary" @click="submitPlan">确认保存</el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { createPlan, getCategories } from '@/api/plan'

const router = useRouter()
const activeStep = ref(0)
const categoryOptions = ref([])
const dateRange = ref([])

const form = reactive({
  categoryId: null,
  targetScore: '',
  dailyHours: 2,
  startDate: '',
  endDate: '',
  baseLevel: 'beginner',
  planName: ''
})

const generatedPlan = ref({ stages: [] })

// 加载分类
onMounted(async () => {
  try {
    const res = await getCategories()
    categoryOptions.value = res.data
  } catch (error) {
    ElMessage.error('加载分类失败')
  }
})

// 处理分类选择
const handleCategoryChange = (value) => {
  form.categoryId = value[value.length - 1]
}

const nextStep = () => {
  if (!form.categoryId) {
    return ElMessage.warning('请选择考试类型')
  }
  if (!dateRange.value || dateRange.value.length !== 2) {
    return ElMessage.warning('请选择备考周期')
  }

  // 生成模拟计划
  generatedPlan.value.stages = [
    { stageName: '基础阶段', startDay: 1, endDay: 30, description: '全面复习知识点' },
    { stageName: '强化阶段', startDay: 31, endDay: 60, description: '刷题巩固' },
    { stageName: '冲刺阶段', startDay: 61, endDay: 90, description: '真题模拟' }
  ]
  activeStep.value = 1
}

const submitPlan = async () => {
  // ✅ 修复：正确格式化数据
  const payload = {
    categoryId: form.categoryId,
    planName: form.planName || `备考计划-${new Date().toLocaleDateString()}`,
    targetScore: form.targetScore,
    startDate: dateRange.value[0],  // ✅ 日期格式 YYYY-MM-DD
    endDate: dateRange.value[1],
    dailyHours: form.dailyHours,
    baseLevel: form.baseLevel,
    planStatus: 'ongoing',
    planStructure: JSON.stringify(generatedPlan.value)  // ✅ 转为 JSON 字符串
  }

  console.log('提交数据:', payload)

  try {
    await createPlan(payload)
    ElMessage.success('计划创建成功')
    router.push('/plan')
  } catch (error) {
    console.error('创建失败:', error)
    ElMessage.error('创建失败：' + (error.response?.data?.message || error.message))
  }
}
</script>

<style scoped>
.plan-create {
  padding: 20px;
}
.mt-4 {
  margin-top: 20px;
}
</style>
