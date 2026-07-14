<template>
  <el-card shadow="hover" class="exp-card" @click="goToDetail">
    <template #header>
      <div class="card-header">
        <span class="title">{{ data.title }}</span>
        <el-tag :type="getCategoryType(data.categoryId)" size="small">
          {{ data.categoryName || '考试' }}
        </el-tag>
      </div>
    </template>

    <div class="card-body">
      <!-- 用户信息 -->
      <div class="user-info">
        <el-avatar :size="30" :src="data.avatarUrl || defaultAvatar" />
        <span class="nickname">{{ data.isAnonymous ? '匿名用户' : (data.nickname || '用户') }}</span>
        <span class="time">{{ formatDate(data.publishTime) }}</span>
      </div>

      <!-- 内容摘要 -->
      <p class="excerpt">{{ excerpt }}</p>

      <!-- 标签 -->
      <div class="tags" v-if="data.tags">
        <el-tag
            v-for="tag in data.tags.split(',').slice(0, 3)"
            :key="tag"
            size="small"
            type="info"
            style="margin-right: 5px"
            @click.stop="filterByTag(tag)"
        >
          {{ tag }}
        </el-tag>
      </div>

      <!-- 互动数据 -->
      <div class="interaction">
        <span class="item">
          <el-icon><Star /></el-icon>
          {{ data.likeCount || 0 }}
        </span>
        <span class="item">
          <el-icon><Collection /></el-icon>
          {{ data.collectCount || 0 }}
        </span>
        <span class="item">
          <el-icon><ChatDotRound /></el-icon>
          {{ data.commentCount || 0 }}
        </span>
        <span class="item">
          <el-icon><View /></el-icon>
          {{ data.viewCount || 0 }}
        </span>
      </div>
    </div>
  </el-card>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { Star, Collection, ChatDotRound, View } from '@element-plus/icons-vue'
const defaultAvatar = 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png'

const props = defineProps({
  data: {
    type: Object,
    required: true
  }
})

const router = useRouter()

// 内容摘要（去除 HTML 标签）
const excerpt = computed(() => {
  const content = props.data.content || ''
  const text = content.replace(/<[^>]*>/g, '')
  return text.substring(0, 150) + (text.length > 150 ? '...' : '')
})

// 格式化日期
const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  const now = new Date()
  const diff = now - date

  if (diff < 60000) return '刚刚'
  if (diff < 3600000) return Math.floor(diff / 60000) + '分钟前'
  if (diff < 86400000) return Math.floor(diff / 3600000) + '小时前'
  if (diff < 604800000) return Math.floor(diff / 86400000) + '天前'

  return `${date.getMonth() + 1}/${date.getDate()}`
}

// 获取类别标签类型
const getCategoryType = (categoryId) => {
  const typeMap = {
    1: 'warning',    // 考研
    4: 'success',    // 公务员
    7: 'primary',    // 英语
    10: 'info'       // 教师资格
  }
  return typeMap[categoryId] || ''
}

// 跳转到详情页
const goToDetail = () => {
  router.push(`/experience/${props.data.experienceId}`)
}

// 按标签筛选
const filterByTag = (tag) => {
  router.push(`/experience?tag=${tag}`)
}
</script>

<style scoped>
.exp-card {
  margin-bottom: 20px;
  cursor: pointer;
  transition: transform 0.3s, box-shadow 0.3s;
}

.exp-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.title {
  font-weight: bold;
  font-size: 16px;
  color: #333;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  max-width: 400px;
}

.card-body {
  padding: 5px 0;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 10px;
  font-size: 13px;
  color: #999;
}

.nickname {
  color: #666;
  font-weight: 500;
}

.time {
  margin-left: auto;
}

.excerpt {
  color: #666;
  font-size: 14px;
  line-height: 1.6;
  margin-bottom: 10px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.tags {
  margin-bottom: 10px;
}

.interaction {
  display: flex;
  gap: 15px;
  color: #999;
  font-size: 13px;
  padding-top: 10px;
  border-top: 1px solid #eee;
}

.interaction .item {
  display: flex;
  align-items: center;
  gap: 4px;
}

.interaction .item:hover {
  color: #409eff;
}
</style>
