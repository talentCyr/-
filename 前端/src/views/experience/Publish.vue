<template>
  <div class="publish-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>发布备考经验</span>
          <el-button @click="$router.push('/experience')">返回</el-button>
        </div>
      </template>

      <el-form :model="form" :rules="rules" ref="publishFormRef" label-width="100px">
        <!-- 标题 -->
        <el-form-item label="标题" prop="title">
          <el-input
              v-model="form.title"
              maxlength="50"
              show-word-limit
              placeholder="请输入经验标题（如：考研数学 140+ 备考经验）"
          />
        </el-form-item>

        <!-- 考试类别 -->
        <el-form-item label="考试类别" prop="categoryId">
          <el-cascader
              v-model="form.categoryId"
              :options="categoryOptions"
              :props="{ value: 'categoryId', label: 'categoryName', children: 'children', checkStrictly: true }"
              placeholder="请选择考试类别"
              style="width: 100%"
          />
        </el-form-item>

        <!-- 结构化信息 -->
        <el-form-item label="备考信息">
          <el-row :gutter="20">
            <el-col :span="12">
              <el-input
                  v-model="form.contentStructure.basic.score"
                  placeholder="取得分数（如：总分 350）"
                  prefix-icon="Trophy"
              />
            </el-col>
            <el-col :span="12">
              <el-input
                  v-model="form.contentStructure.basic.duration"
                  placeholder="备考时长（如：6 个月）"
                  prefix-icon="Clock"
              />
            </el-col>
          </el-row>
        </el-form-item>

        <!-- 正文内容 -->
        <el-form-item label="正文详情" prop="content">
          <RichEditor
              v-model="form.content"
              placeholder="请详细分享你的备考经验（至少 200 字）"
          />
          <div class="word-count">
            正文字数：{{ form.content.replace(/<[^>]*>/g, '').length }} / 至少 200 字
          </div>
        </el-form-item>

        <!-- 标签 -->
        <el-form-item label="标签">
          <el-select
              v-model="form.tags"
              multiple
              placeholder="请选择标签"
              allow-create
              filterable
              default-first-option
              style="width: 100%"
          >
            <el-option label="高分经验" value="高分经验" />
            <el-option label="避雷指南" value="避雷指南" />
            <el-option label="时间规划" value="时间规划" />
            <el-option label="资料推荐" value="资料推荐" />
            <el-option label="心态调整" value="心态调整" />
            <el-option label="复习方法" value="复习方法" />
          </el-select>
        </el-form-item>

        <!-- 发布方式 -->
        <el-form-item label="发布方式">
          <el-radio-group v-model="form.isAnonymous">
            <el-radio :label="0">实名发布</el-radio>
            <el-radio :label="1">匿名发布</el-radio>
          </el-radio-group>
          <div class="hint">匿名发布将不显示您的个人信息</div>
        </el-form-item>

        <!-- 提交按钮 -->
        <el-form-item>
          <el-button
              type="primary"
              @click="submit"
              :loading="submitting"
              :disabled="getContentLength() < 200"
              size="large"
          >
            提交审核
          </el-button>
          <el-button @click="$router.push('/experience')" size="large">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Trophy, Clock } from '@element-plus/icons-vue'
import { publishExperience, getCategories } from '@/api/experience'
import RichEditor from '@/components/RichEditor.vue'

const router = useRouter()
const submitting = ref(false)
const publishFormRef = ref(null)
const categoryOptions = ref([])

const form = reactive({
  title: '',
  categoryId: null,
  content: '',
  contentStructure: {
    basic: { score: '', duration: '' },
    method: '',
    resource: ''
  },
  tags: [],
  isAnonymous: 0
})

const rules = {
  title: [
    { required: true, message: '请输入标题', trigger: 'blur' },
    { min: 5, max: 50, message: '长度在 5 到 50 个字符', trigger: 'blur' }
  ],
  categoryId: [
    { required: true, message: '请选择考试类别', trigger: 'change' }
  ],
  content: [
    { required: true, message: '请输入正文内容', trigger: 'blur' }
  ]
}

// 获取内容长度（去除 HTML 标签）
const getContentLength = () => {
  return form.content.replace(/<[^>]*>/g, '').length
}

// 加载分类
onMounted(async () => {
  try {
    const res = await getCategories()
    categoryOptions.value = res.data
  } catch (error) {
    ElMessage.error('加载分类失败')
  }
})

// 提交发布
const submit = async () => {
  await publishFormRef.value.validate()

  if (getContentLength() < 200) {
    return ElMessage.warning('正文至少 200 字')
  }

  submitting.value = true
  try {
    const payload = {
      title: form.title,
      categoryId: Array.isArray(form.categoryId)
          ? form.categoryId[form.categoryId.length - 1]
          : form.categoryId,
      content: form.content,
      contentStructure: JSON.stringify(form.contentStructure),
      scoreAchieved: form.contentStructure.basic.score,
      prepDuration: form.contentStructure.basic.duration,
      isAnonymous: form.isAnonymous,
      tags: form.tags.join(','),
      reviewStatus: 'pending'
    }

    await publishExperience(payload)
    ElMessage.success('发布成功，等待审核通过后显示')
    router.push('/experience')
  } catch (error) {
    console.error('发布失败:', error)
    ElMessage.error('发布失败：' + (error.response?.data?.message || error.message))
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped>
.publish-page {
  padding: 20px;
  max-width: 900px;
  margin: 0 auto;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.word-count {
  margin-top: 5px;
  font-size: 13px;
  color: #999;
}

.hint {
  margin-top: 5px;
  font-size: 13px;
  color: #999;
}

:deep(.el-form-item__label) {
  font-weight: bold;
}
</style>
