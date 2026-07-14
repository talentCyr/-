<template>
  <div class="ai-plan-generate">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>🤖 AI 智能生成学习计划</span>
          <el-button @click="$router.push('/plan')">返回计划列表</el-button>
        </div>
      </template>

      <el-steps :active="currentStep" finish-status="success" align-center class="mb-4">
        <el-step title="目标设置" description="填写学习目标" />
        <el-step title="计划生成" description="AI 智能生成" />
        <el-step title="确认保存" description="保存学习计划" />
      </el-steps>

      <!-- 步骤 1：目标设置 -->
      <div v-show="currentStep === 0" class="step-content">
        <el-form :model="form" :rules="rules" ref="generateFormRef" label-width="120px">
          <el-form-item label="考试类别" prop="categoryId">
            <el-cascader
                v-model="form.categoryId"
                :options="categoryOptions"
                :props="{ value: 'categoryId', label: 'categoryName', children: 'children', checkStrictly: true }"
                placeholder="请选择考试类别"
                style="width: 100%"
                @change="handleCategoryChange"
            />
          </el-form-item>

          <el-form-item label="目标分数/学校" prop="targetScore">
            <el-input v-model="form.targetScore" placeholder="如：考研数学 140 分、浙江大学" />
          </el-form-item>

          <el-form-item label="当前基础" prop="baseLevel">
            <el-select v-model="form.baseLevel" placeholder="请选择当前基础" style="width: 100%">
              <el-option label="零基础" value="beginner" />
              <el-option label="有一定基础" value="intermediate" />
              <el-option label="基础较好" value="advanced" />
            </el-select>
          </el-form-item>

          <el-form-item label="备考周期" prop="dateRange">
            <el-date-picker
                v-model="form.dateRange"
                type="daterange"
                range-separator="至"
                start-placeholder="开始日期"
                end-placeholder="结束日期"
                style="width: 100%"
                @change="handleDateChange"
            />
          </el-form-item>

          <el-form-item label="每日时长" prop="dailyHours">
            <el-slider v-model="form.dailyHours" :min="1" :max="12" :step="0.5" style="width: 80%" />
            <el-input-number v-model="form.dailyHours" :min="1" :max="12" :step="0.5" style="width: 120px; margin-left: 20px" />
            <span class="hint">小时/天</span>
          </el-form-item>

          <el-form-item label="补充说明" prop="prompt">
            <el-input
                v-model="form.prompt"
                type="textarea"
                :rows="4"
                placeholder="请描述你的特殊情况或需求，如：工作日只能晚上学习、周末可以全天学习、需要重点突破某科目等"
                maxlength="500"
                show-word-limit
            />
          </el-form-item>

          <el-form-item>
            <el-button type="primary" size="large" @click="nextStep" :loading="generating" :disabled="!canNext">
              <el-icon><MagicStick /></el-icon>
              下一步：智能生成
            </el-button>
            <el-button size="large" @click="$router.push('/plan/create')">手动创建</el-button>
          </el-form-item>
        </el-form>
      </div>

      <!-- 步骤 2：AI 生成中 -->
      <div v-show="currentStep === 1" class="step-content generating">
        <el-result icon="loading" title="AI 正在生成学习计划" sub-title="请稍候，这可能需要 10-30 秒">
          <template #extra>
            <el-progress :percentage="progress" :format="() => `${progress}%`" />
            <p class="generating-tip">{{ generatingTip }}</p>
          </template>
        </el-result>
      </div>

      <!-- 步骤 3：预览确认 -->
      <div v-show="currentStep === 2" class="step-content">
        <el-tabs v-model="activeTab">
          <!-- ✅ 完整计划 -->
          <el-tab-pane label="📋 完整计划" name="plan">
            <div v-if="previewData?.plan" class="preview-content">
              <el-descriptions title="计划概览" :column="2" border>
                <el-descriptions-item label="计划名称">{{ previewData.plan.planName }}</el-descriptions-item>
                <el-descriptions-item label="目标">{{ previewData.plan.targetScore }}</el-descriptions-item>
                <el-descriptions-item label="开始日期">{{ previewData.plan.startDate }}</el-descriptions-item>
                <el-descriptions-item label="结束日期">{{ previewData.plan.endDate }}</el-descriptions-item>
                <el-descriptions-item label="每日时长">{{ previewData.plan.dailyHours }}小时</el-descriptions-item>
                <el-descriptions-item label="基础水平">{{ getBaseLevelText(previewData.plan.baseLevel) }}</el-descriptions-item>
              </el-descriptions>

              <el-divider content-position="left">学习阶段</el-divider>
              <el-timeline>
                <el-timeline-item
                    v-for="stage in previewData.plan.structure?.stages"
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
            </div>
          </el-tab-pane>

          <!-- ✅ 大模型分析 -->
          <el-tab-pane label="🤖 大模型分析" name="analysis">
            <div v-if="previewData?.analysis" class="analysis-content">
              <el-card class="analysis-card mb-4">
                <template #header>
                  <span>📊 整体分析</span>
                </template>
                <p class="analysis-text">{{ previewData.analysis.summary }}</p>
              </el-card>

              <el-row :gutter="20" class="mb-4">
                <el-col :span="12">
                  <el-card class="analysis-card">
                    <template #header>
                      <span style="color: #67C23A">✅ 优势分析</span>
                    </template>
                    <ul class="analysis-list">
                      <li v-for="(item, index) in previewData.analysis.strengths" :key="index">{{ item }}</li>
                    </ul>
                  </el-card>
                </el-col>
                <el-col :span="12">
                  <el-card class="analysis-card">
                    <template #header>
                      <span style="color: #E6A23C">⚠️ 不足分析</span>
                    </template>
                    <ul class="analysis-list">
                      <li v-for="(item, index) in previewData.analysis.weaknesses" :key="index">{{ item }}</li>
                    </ul>
                  </el-card>
                </el-col>
              </el-row>

              <el-card class="analysis-card mb-4">
                <template #header>
                  <span style="color: #409EFF">💡 备考建议</span>
                </template>
                <ul class="analysis-list">
                  <li v-for="(item, index) in previewData.analysis.suggestions" :key="index">{{ item }}</li>
                </ul>
              </el-card>

              <el-card class="analysis-card">
                <template #header>
                  <span style="color: #F56C6C">📌 备考小贴士</span>
                </template>
                <p class="analysis-text">{{ previewData.analysis.tips }}</p>
              </el-card>
            </div>
          </el-tab-pane>
        </el-tabs>

        <div class="action-buttons" style="margin-top: 20px">
          <el-button @click="currentStep = 0">重新生成</el-button>
          <el-button type="primary" @click="savePlan" :loading="saving">确认保存</el-button>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { MagicStick } from '@element-plus/icons-vue'
import { generateAiPlan, saveAiPlan, getCategories } from '@/api/plan'

const router = useRouter()
const currentStep = ref(0)
const activeTab = ref('plan')
const generating = ref(false)
const saving = ref(false)
const progress = ref(0)
const generatingTip = ref('正在分析您的学习目标...')
const generateFormRef = ref(null)
const categoryOptions = ref([])

const form = reactive({
  categoryId: null,
  categoryName: '',
  targetScore: '',
  baseLevel: 'beginner',
  dateRange: [],
  startDate: '',
  endDate: '',
  days: 90,
  dailyHours: 3,
  prompt: ''
})

const rules = {
  categoryId: [{ required: true, message: '请选择考试类别', trigger: 'change' }],
  targetScore: [{ required: true, message: '请输入目标分数/学校', trigger: 'blur' }],
  baseLevel: [{ required: true, message: '请选择当前基础', trigger: 'change' }],
  dateRange: [{ required: true, message: '请选择备考周期', trigger: 'change' }],
  dailyHours: [{ required: true, message: '请输入每日学习时长', trigger: 'blur' }]
}

const previewData = ref(null)

const canNext = computed(() => {
  return form.categoryId && form.targetScore && form.baseLevel && form.dateRange.length === 2 && form.dailyHours
})

onMounted(async () => {
  await loadCategories()
})

const loadCategories = async () => {
  try {
    const res = await getCategories()
    categoryOptions.value = res.data
  } catch (error) {
    ElMessage.error('加载分类失败')
  }
}

const handleCategoryChange = (value) => {
  if (Array.isArray(value)) {
    form.categoryId = value[value.length - 1]
  }
  const findCategory = (options, id) => {
    for (const opt of options) {
      if (opt.categoryId === id) return opt.categoryName
      if (opt.children) {
        const found = findCategory(opt.children, id)
        if (found) return found
      }
    }
    return null
  }
  form.categoryName = findCategory(categoryOptions.value, form.categoryId) || ''
}

const handleDateChange = (value) => {
  if (value && value.length === 2) {
    const start = new Date(value[0])
    const end = new Date(value[1])
    const days = Math.ceil((end - start) / (1000 * 60 * 60 * 24)) + 1
    form.startDate = formatDate(start)
    form.endDate = formatDate(end)
    form.days = days
  }
}

const formatDate = (date) => {
  const d = new Date(date)
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
}

const nextStep = async () => {
  await generateFormRef.value.validate()
  currentStep.value = 1
  generating.value = true
  progress.value = 0

  const progressInterval = setInterval(() => {
    progress.value = Math.min(progress.value + 5, 90)
    const tips = [
      '正在分析您的学习目标...',
      '正在检索相关备考经验...',
      '正在生成学习阶段...',
      '正在拆解每日任务...',
      '正在优化时间安排...',
      '正在生成大模型分析...'
    ]
    generatingTip.value = tips[Math.floor(progress.value / 15) % tips.length]
  }, 500)

  try {
    const payload = {
      categoryId: form.categoryId,
      categoryName: form.categoryName,
      targetScore: form.targetScore,
      baseLevel: form.baseLevel,
      days: form.days,
      dailyHours: form.dailyHours,
      prompt: form.prompt
    }

    const res = await generateAiPlan(payload)

    clearInterval(progressInterval)
    progress.value = 100

    if (res.data.success) {
      previewData.value = res.data.planData
      currentStep.value = 2
      ElMessage.success('AI 生成成功，请预览计划和分析')
    } else {
      ElMessage.error('AI 生成失败：' + res.data.errorMsg)
      currentStep.value = 0
    }
  } catch (error) {
    clearInterval(progressInterval)
    console.error('AI 生成失败:', error)
    ElMessage.error('AI 生成失败：' + (error.response?.data?.message || error.message))
    currentStep.value = 0
  } finally {
    generating.value = false
  }
}

const savePlan = async () => {
  if (!previewData.value) return

  saving.value = true
  try {
    await saveAiPlan(previewData.value)
    ElMessage.success('计划保存成功，已生成每日任务')
    router.push('/plan')
  } catch (error) {
    ElMessage.error('保存失败：' + (error.response?.data?.message || error.message))
  } finally {
    saving.value = false
  }
}

const getBaseLevelText = (level) => {
  const map = { beginner: '零基础', intermediate: '有一定基础', advanced: '基础较好' }
  return map[level] || level
}
</script>

<style scoped>
.ai-plan-generate {
  padding: 20px;
  max-width: 1200px;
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

.step-content {
  margin-top: 30px;
}

.hint {
  margin-left: 10px;
  color: #999;
  font-size: 13px;
}

.generating {
  text-align: center;
  padding: 40px 0;
}

.generating-tip {
  margin-top: 20px;
  color: #666;
  font-size: 14px;
}

.preview-content {
  max-height: 600px;
  overflow-y: auto;
}

.task-tags {
  margin-top: 10px;
}

.analysis-content {
  max-height: 600px;
  overflow-y: auto;
}

.analysis-card {
  margin-bottom: 20px;
}

.analysis-text {
  line-height: 1.8;
  color: #666;
}

.analysis-list {
  line-height: 2;
  color: #666;
  padding-left: 20px;
}

.analysis-list li {
  margin: 5px 0;
}

.action-buttons {
  text-align: center;
}

:deep(.el-timeline-item__timestamp) {
  font-weight: bold;
  color: #409EFF;
}
</style>
