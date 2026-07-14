<template>
  <div class="experience-list">
    <!-- 页面头部 -->
    <div class="page-header">
      <h2>备考经验</h2>
      <el-button type="primary" @click="$router.push('/experience/publish')">
        <el-icon><Plus /></el-icon>
        发布经验
      </el-button>
    </div>

    <!-- 筛选区域 -->
    <el-card class="filter-card">
      <el-form :inline="true" :model="filterForm">
        <el-form-item label="考试类别">
          <el-select v-model="filterForm.categoryId" placeholder="全部" clearable style="width: 150px">
            <el-option label="考研" :value="1" />
            <el-option label="公务员" :value="4" />
            <el-option label="四六级" :value="7" />
            <el-option label="教师资格" :value="10" />
          </el-select>
        </el-form-item>
        <el-form-item label="标签">
          <el-select v-model="filterForm.tag" placeholder="全部" clearable style="width: 120px">
            <el-option label="高分经验" value="高分经验" />
            <el-option label="避雷指南" value="避雷指南" />
            <el-option label="时间规划" value="时间规划" />
            <el-option label="资料推荐" value="资料推荐" />
          </el-select>
        </el-form-item>
        <el-form-item label="搜索">
          <el-input v-model="filterForm.keyword" placeholder="搜索标题或内容" clearable style="width: 200px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadExperiences">查询</el-button>
          <el-button @click="resetFilter">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 经验列表 -->
    <div class="exp-grid">
      <ExperienceCard v-for="exp in experienceList" :key="exp.experienceId" :data="exp" />
    </div>

    <!-- 空状态 -->
    <el-empty v-if="experienceList.length === 0" description="暂无备考经验">
      <el-button type="primary" @click="$router.push('/experience/publish')">发布第一个经验</el-button>
    </el-empty>

    <!-- 分页 -->
    <div class="pagination-container" v-if="total > pageSize">
      <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
          @size-change="loadExperiences"
          @current-change="loadExperiences"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { Plus } from '@element-plus/icons-vue'
import { getExperienceList } from '@/api/experience'
import ExperienceCard from '@/components/ExperienceCard.vue'

const filterForm = reactive({
  categoryId: null,
  tag: '',
  keyword: ''
})

const experienceList = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const loading = ref(false)

// 加载经验列表
const loadExperiences = async () => {
  loading.value = true
  try {
    const res = await getExperienceList({
      page: currentPage.value,
      size: pageSize.value,
      ...filterForm
    })
    experienceList.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (error) {
    console.error('加载失败:', error)
  } finally {
    loading.value = false
  }
}

// 重置筛选
const resetFilter = () => {
  filterForm.categoryId = null
  filterForm.tag = ''
  filterForm.keyword = ''
  currentPage.value = 1
  loadExperiences()
}

// 生命周期
onMounted(() => {
  loadExperiences()
})
</script>

<style scoped>
.experience-list {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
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

.exp-grid {
  display: grid;
  gap: 20px;
}

.pagination-container {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}

/* 响应式 */
@media (max-width: 768px) {
  .page-header {
    flex-direction: column;
    gap: 15px;
    align-items: flex-start;
  }

  .filter-card :deep(.el-form) {
    display: flex;
    flex-wrap: wrap;
  }
}
</style>
