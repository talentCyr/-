<template>
  <div class="collect-list-page">
    <el-card>
      <template #header>
        <span>⭐ 我的收藏</span>
      </template>

      <div class="collect-grid" v-loading="loading">
        <el-card
            v-for="exp in collects"
            :key="exp.experienceId"
            class="collect-card"
            shadow="hover"
            @click="$router.push(`/experience/${exp.experienceId}`)"
        >
          <div class="card-content">
            <h4 class="title">{{ exp.title }}</h4>
            <p class="desc">{{ exp.content?.substring(0, 100) }}...</p>
            <div class="meta">
              <el-tag size="small">{{ exp.categoryName }}</el-tag>
              <span>👍 {{ exp.likeCount }}</span>
              <span>👁 {{ exp.viewCount }}</span>
              <span>📅 {{ formatDate(exp.publishTime) }}</span>
            </div>
          </div>
          <div class="card-actions">
            <el-button size="small" type="danger" @click.stop="uncollect(exp.experienceId)">
              取消收藏
            </el-button>
          </div>
        </el-card>
      </div>

      <el-empty v-if="!collects.length && !loading" description="暂无收藏">
        <el-button type="primary" @click="$router.push('/experience')">去浏览经验</el-button>
      </el-empty>

      <!-- 分页 -->
      <el-pagination
          v-if="total > 0"
          v-model:current-page="currentPage"
          :page-size="10"
          :total="total"
          @current-change="loadCollects"
          layout="total, prev, pager, next"
          style="margin-top: 20px; justify-content: center"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getMyCollects, uncollectExperience } from '@/api/experience'

const router = useRouter()
const loading = ref(false)
const collects = ref([])
const currentPage = ref(1)
const total = ref(0)

onMounted(() => {
  loadCollects()
})

const loadCollects = async () => {
  loading.value = true
  try {
    const res = await getMyCollects({ page: currentPage.value, size: 10 })
    collects.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (error) {
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}

const uncollect = async (experienceId) => {
  try {
    await uncollectExperience(experienceId)
    ElMessage.success('已取消收藏')
    loadCollects()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
}
</script>

<style scoped>
.collect-list-page {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.collect-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 20px;
}

.collect-card {
  cursor: pointer;
  transition: transform 0.3s;
}

.collect-card:hover {
  transform: translateY(-3px);
}

.card-content {
  min-height: 150px;
}

.title {
  font-size: 16px;
  color: #333;
  margin-bottom: 10px;
}

.desc {
  color: #666;
  font-size: 14px;
  line-height: 1.6;
  margin-bottom: 15px;
}

.meta {
  display: flex;
  gap: 15px;
  font-size: 13px;
  color: #999;
  align-items: center;
}

.card-actions {
  margin-top: 15px;
  padding-top: 15px;
  border-top: 1px solid #eee;
  text-align: right;
}
</style>
