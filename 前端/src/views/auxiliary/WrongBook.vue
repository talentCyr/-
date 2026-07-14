<template>
  <div class="wrong-book-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>📚 错题本</span>
          <div>
            <el-button type="primary" @click="batchAnalyze" :loading="analyzing" :disabled="selectedQuestions.length === 0">
              <el-icon><MagicStick /></el-icon>
              AI 批量分析 ({{ selectedQuestions.length }})
            </el-button>
            <el-button type="primary" @click="showAddDialog">
              <el-icon><Plus /></el-icon>
              添加错题
            </el-button>
          </div>
        </div>
      </template>

      <!-- 错题列表 -->
      <div class="wrong-list" v-loading="loading">
        <el-card
            v-for="item in wrongQuestions"
            :key="item.questionId"
            class="wrong-card"
            shadow="hover"
        >
          <div class="card-header">
            <el-checkbox v-model="item.selected" @change="handleSelectionChange" />
            <el-tag>{{ item.subject }}</el-tag>
            <el-tag :type="getMasteryType(item.masteryLevel)">
              {{ getMasteryText(item.masteryLevel) }}
            </el-tag>
            <span class="date">{{ formatDate(item.createdAt) }}</span>
          </div>

          <div class="card-content">
            <p class="question"><strong>题目：</strong>{{ item.questionContent }}</p>
            <p class="answer"><strong>我的答案：</strong>{{ item.userAnswer }}</p>
            <p class="correct"><strong>正确答案：</strong>{{ item.correctAnswer }}</p>
            <p class="analysis" v-if="item.analysis"><strong>解析：</strong>{{ item.analysis }}</p>

            <!-- 图片展示 -->
            <div class="image-gallery" v-if="item.imageUrls">
              <el-image
                  v-for="(img, index) in JSON.parse(item.imageUrls)"
                  :key="index"
                  :src="img"
                  :preview-src-list="JSON.parse(item.imageUrls)"
                  fit="cover"
                  class="wrong-image"
              />
            </div>

            <!-- ✅ AI 分析结果 -->
            <div class="ai-analysis" v-if="item.aiAnalysis">
              <el-divider content-position="left">🤖 AI 智能分析</el-divider>
              <el-tag type="primary" style="margin-bottom: 10px">📌 知识点：{{ item.knowledgePoints }}</el-tag>
              <p><strong>分析：</strong>{{ item.aiAnalysis }}</p>
              <p><strong>建议：</strong>{{ item.aiSuggestions }}</p>
            </div>
          </div>

          <div class="card-actions">
            <el-button size="small" @click="analyzeQuestion(item)" :loading="item.analyzing">
              <el-icon><MagicStick /></el-icon>
              AI 分析
            </el-button>
<!--            <el-button size="small" @click="updateMastery(item, 'reviewing')"></el-button>-->
<!--            <el-button size="small" @click="updateMastery(item, 'mastered')"></el-button>-->
            <el-button size="small" type="danger" @click="deleteQuestion(item.questionId)">删除</el-button>
          </div>
        </el-card>
      </div>

      <el-empty v-if="!wrongQuestions.length && !loading" description="暂无错题">
        <el-button type="primary" @click="showAddDialog">添加错题</el-button>
      </el-empty>

      <!-- 分页 -->
      <el-pagination
          v-if="total > 0"
          v-model:current-page="currentPage"
          :page-size="10"
          :total="total"
          @current-change="loadWrongQuestions"
          layout="total, prev, pager, next"
          style="margin-top: 20px; justify-content: center"
      />
    </el-card>

    <!-- 添加错题对话框 -->
    <!-- 添加错题对话框 -->
    <el-dialog v-model="dialogVisible" title="添加错题" width="700px">
      <!-- ✅ 添加 ref 和 :rules -->
      <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          label-width="100px"
          status-icon
      >
        <el-form-item label="科目" prop="subject">  <!-- ✅ 添加 prop -->
          <el-select v-model="form.subject" placeholder="请选择科目" style="width: 100%">
            <el-option label="数学" value="数学" />
            <el-option label="英语" value="英语" />
            <el-option label="政治" value="政治" />
            <el-option label="专业课" value="专业课" />
          </el-select>
        </el-form-item>

        <el-form-item label="题目内容" prop="questionContent">  <!-- ✅ 添加 prop -->
          <el-input v-model="form.questionContent" type="textarea" :rows="4" placeholder="输入题目内容" />
        </el-form-item>

        <el-form-item label="我的答案" prop="userAnswer">
          <el-input v-model="form.userAnswer" type="textarea" :rows="2" placeholder="输入你的答案" />
        </el-form-item>

        <el-form-item label="正确答案" prop="correctAnswer">  <!-- ✅ 添加 prop -->
          <el-input v-model="form.correctAnswer" type="textarea" :rows="2" placeholder="输入正确答案" />
        </el-form-item>

        <el-form-item label="解析" prop="analysis">
          <el-input v-model="form.analysis" type="textarea" :rows="3" placeholder="输入题目解析" />
        </el-form-item>

        <el-form-item label="错误原因" prop="errorReason">
          <el-select v-model="form.errorReason" placeholder="请选择错误原因" style="width: 100%">
            <el-option label="概念不清" value="概念不清" />
            <el-option label="计算错误" value="计算错误" />
            <el-option label="审题错误" value="审题错误" />
            <el-option label="粗心大意" value="粗心大意" />
          </el-select>
        </el-form-item>

        <!-- 图片上传 -->
        <el-form-item label="题目图片">
          <el-upload
              v-model:file-list="imageFileList"
              action="/api/common/upload"
              list-type="picture-card"
              :on-success="handleImageSuccess"
              :on-remove="handleImageRemove"
              :before-upload="beforeImageUpload"
              :limit="5"
          >
            <el-icon><Plus /></el-icon>
          </el-upload>
          <div class="upload-tip">最多上传 5 张图片，支持 JPG/PNG，每张不超过 5MB</div>
        </el-form-item>
      </el-form>

      <template #footer>
        <!-- ✅ 按钮调用 submitQuestion 与函数名匹配 -->
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitQuestion" :loading="submitting">确定</el-button>
      </template>
    </el-dialog>

    <!-- AI 分析结果对话框 -->
    <el-dialog v-model="analysisDialogVisible" title="🤖 AI 智能分析" width="800px">
      <div v-if="currentAnalysis" class="analysis-result">
        <el-tag type="primary" style="margin-bottom: 15px">📌 知识点：{{ currentAnalysis.knowledgePoints }}</el-tag>

        <el-card class="mb-4">
          <template #header>
            <span>📊 详细分析</span>
          </template>
          <p class="analysis-text">{{ currentAnalysis.analysis }}</p>
        </el-card>

        <el-card>
          <template #header>
            <span>💡 学习建议</span>
          </template>
          <p class="analysis-text">{{ currentAnalysis.suggestions }}</p>
        </el-card>
      </div>
      <template #footer>
        <el-button @click="analysisDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, MagicStick } from '@element-plus/icons-vue'
import { getWrongQuestions, addWrongQuestion, updateWrongQuestionMastery, deleteWrongQuestion, analyzeWrongQuestion, batchAnalyzeQuestions } from '@/api/auxiliary'

const loading = ref(false)
const analyzing = ref(false)
const submitting = ref(false)
const wrongQuestions = ref([])
const currentPage = ref(1)
const total = ref(0)
const dialogVisible = ref(false)
const analysisDialogVisible = ref(false)
const currentAnalysis = ref(null)
const imageFileList = ref([])
const imageUrls = ref([])
const selectedQuestions = ref([])
const formRef = ref(null)  // ✅ 添加 formRef

const form = reactive({
  subject: '',
  questionContent: '',
  userAnswer: '',
  correctAnswer: '',
  analysis: '',
  errorReason: '',
  imageUrls: ''  // ✅ 添加 imageUrls 字段
})

// ✅ 添加验证规则
const rules = {
  subject: [
    { required: true, message: '请选择科目', trigger: 'change' }
  ],
  questionContent: [
    { required: true, message: '请输入题目内容', trigger: 'blur' },
    { min: 5, message: '题目内容至少 5 个字符', trigger: 'blur' }
  ],
  correctAnswer: [
    { required: true, message: '请输入正确答案', trigger: 'blur' }
  ]
}

onMounted(() => {
  loadWrongQuestions()
})

// ✅ 加载错题列表
const loadWrongQuestions = async () => {
  loading.value = true
  try {
    const res = await getWrongQuestions({ page: currentPage.value, size: 10 })
    console.log('📋 错题列表响应:', res)

    if (res.code === 200) {
      wrongQuestions.value = res.data?.records || res.data?.list || res.data || []
      total.value = res.data?.total || 0
      console.log('📊 错题数量:', wrongQuestions.value.length)
    } else {
      wrongQuestions.value = []
    }
  } catch (error) {
    console.error('❌ 加载失败:', error)
    ElMessage.error('加载错题失败')
    wrongQuestions.value = []
  } finally {
    loading.value = false
  }
}

const handleSelectionChange = () => {
  selectedQuestions.value = wrongQuestions.value.filter(item => item.selected).map(item => item.questionId)
}

const showAddDialog = () => {
  console.log('📝 打开添加对话框')
  form.subject = ''
  form.questionContent = ''
  form.userAnswer = ''
  form.correctAnswer = ''
  form.analysis = ''
  form.errorReason = ''
  form.imageUrls = ''
  imageFileList.value = []
  imageUrls.value = []
  dialogVisible.value = true
}

const beforeImageUpload = (file) => {
  const isValidType = ['image/jpeg', 'image/png', 'image/jpg'].includes(file.type)
  const isValidSize = file.size / 1024 / 1024 < 5

  if (!isValidType) {
    ElMessage.error('只能上传 JPG/PNG 图片')
    return false
  }
  if (!isValidSize) {
    ElMessage.error('图片大小不能超过 5MB')
    return false
  }
  return true
}

const handleImageSuccess = (response, file) => {
  if (response.code === 200) {
    imageUrls.value.push(response.data.url)
    console.log('✅ 图片上传成功:', response.data.url)
  }
}

const handleImageRemove = (file) => {
  const url = file.response?.data?.url
  if (url) {
    imageUrls.value = imageUrls.value.filter(u => u !== url)
  }
}

// ✅ 修复：函数名改为 submitQuestion 与按钮匹配
const submitQuestion = async () => {
  console.log('========================================')
  console.log('📝 点击确认按钮')
  console.log('📋 formRef:', formRef.value)

  // ✅ 检查 formRef
  if (!formRef.value) {
    console.error('❌ formRef 为空')
    ElMessage.error('表单初始化失败，请刷新页面')
    return
  }

  // ✅ 表单验证
  console.log('🔍 开始表单验证...')
  try {
    await formRef.value.validate()
    console.log('✅ 表单验证通过')
  } catch (validateError) {
    console.error('❌ 表单验证失败:', validateError)
    ElMessage.error('请完善必填项')
    return
  }

  // ✅ 准备提交数据
  const submitData = {
    ...form,
    imageUrls: imageUrls.value.length > 0 ? JSON.stringify(imageUrls.value) : ''
  }

  console.log('📤 提交数据:', submitData)
  submitting.value = true

  try {
    const res = await addWrongQuestion(submitData)
    console.log('📥 添加响应:', res)

    if (res.code === 200 || res.data?.code === 200) {
      console.log('✅ 添加成功')
      ElMessage.success('添加成功')
      dialogVisible.value = false

      // ✅ 刷新列表
      console.log('🔄 刷新错题列表...')
      await loadWrongQuestions()

      // 重置表单
      form.subject = ''
      form.questionContent = ''
      form.userAnswer = ''
      form.correctAnswer = ''
      form.analysis = ''
      form.errorReason = ''
      form.imageUrls = ''
      imageFileList.value = []
      imageUrls.value = []
    } else {
      console.error('❌ 添加失败:', res)
      ElMessage.error(res.message || '添加失败')
    }
  } catch (error) {
    console.error('❌ 添加异常:', error)
    console.error('❌ 错误详情:', error.response?.data)
    ElMessage.error(error.response?.data?.message || '添加失败')
  } finally {
    submitting.value = false
    console.log('========================================')
  }
}

// ✅ AI 分析单道错题
const analyzeQuestion = async (item) => {
  item.analyzing = true
  try {
    const res = await analyzeWrongQuestion(item.questionId)
    if (res.data?.success) {
      item.aiAnalysis = res.data.analysis.analysis
      item.aiSuggestions = res.data.analysis.suggestions
      item.knowledgePoints = res.data.analysis.knowledgePoints

      currentAnalysis.value = res.data.analysis
      analysisDialogVisible.value = true

      ElMessage.success('分析成功')
    } else {
      ElMessage.error('分析失败')
    }
  } catch (error) {
    ElMessage.error('分析失败：' + (error.response?.data?.message || error.message))
  } finally {
    item.analyzing = false
  }
}

// ✅ 批量分析错题
const batchAnalyze = async () => {
  if (selectedQuestions.value.length === 0) {
    return ElMessage.warning('请选择要分析的错题')
  }

  analyzing.value = true
  try {
    const res = await batchAnalyzeQuestions(selectedQuestions.value)
    const successCount = res.data?.success || 0
    const failCount = res.data?.failed || 0

    ElMessage.success(`分析完成：成功${successCount}道，失败${failCount}道`)
    loadWrongQuestions()
  } catch (error) {
    ElMessage.error('批量分析失败')
  } finally {
    analyzing.value = false
    selectedQuestions.value = []
    wrongQuestions.value.forEach(item => item.selected = false)
  }
}

const updateMastery = async (item, level) => {
  try {
    await updateWrongQuestionMastery(item.questionId, level)
    item.masteryLevel = level
    ElMessage.success('已更新')
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const deleteQuestion = async (questionId) => {
  try {
    await ElMessageBox.confirm('确定删除此错题？', '提示', { type: 'warning' })
    await deleteWrongQuestion(questionId)
    ElMessage.success('删除成功')
    loadWrongQuestions()
  } catch (error) {
    if (error !== 'cancel') ElMessage.error('删除失败')
  }
}

const getMasteryType = (level) => {
  const map = { unmastered: 'danger', reviewing: 'warning', mastered: 'success' }
  return map[level] || ''
}

const getMasteryText = (level) => {
  const map = { unmastered: '未掌握', reviewing: '复习中', mastered: '已掌握' }
  return map[level] || level
}

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
}
</script>


<style scoped>
.wrong-book-page {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.wrong-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.wrong-card {
  transition: transform 0.3s;
}

.wrong-card:hover {
  transform: translateY(-3px);
}

.wrong-card .card-header {
  display: flex;
  gap: 10px;
  align-items: center;
  margin-bottom: 15px;
}

.wrong-card .date {
  margin-left: auto;
  color: #999;
  font-size: 13px;
}

.card-content p {
  margin: 10px 0;
  line-height: 1.6;
}

.image-gallery {
  display: flex;
  gap: 10px;
  margin-top: 15px;
  flex-wrap: wrap;
}

.wrong-image {
  width: 100px;
  height: 100px;
  border-radius: 4px;
  cursor: pointer;
}

.ai-analysis {
  margin-top: 20px;
  padding: 15px;
  background: #f0f9ff;
  border-radius: 4px;
  border-left: 4px solid #409EFF;
}

.card-actions {
  margin-top: 15px;
  padding-top: 15px;
  border-top: 1px solid #eee;
  display: flex;
  gap: 10px;
}

.upload-tip {
  font-size: 12px;
  color: #999;
  margin-top: 5px;
}

.analysis-result {
  max-height: 500px;
  overflow-y: auto;
}

.analysis-text {
  line-height: 1.8;
  color: #666;
}

.mb-4 {
  margin-bottom: 20px;
}
</style>
