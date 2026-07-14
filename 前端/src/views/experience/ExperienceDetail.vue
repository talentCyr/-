<template>
  <div class="experience-detail" v-loading="loading">
    <el-card>
      <!-- 头部信息 -->
      <div class="detail-header">
        <h1>{{ experience.title }}</h1>
        <div class="meta-info">
          <el-avatar :size="40" :src="experience.avatarUrl || defaultAvatar" />
          <div class="user-info">
            <span class="nickname">{{ experience.isAnonymous ? '匿名用户' : (experience.nickname || '用户') }}</span>
            <span class="time">{{ formatDate(experience.publishTime) }}</span>
          </div>
          <el-tag v-if="experience.categoryName">{{ experience.categoryName }}</el-tag>
        </div>
      </div>

      <!-- 互动按钮 -->
      <div class="interaction-bar">
        <el-button :type="liked ? 'primary' : ''" @click="toggleLike" :loading="interacting">
          ⭐ {{ experience.likeCount || 0 }}
        </el-button>
        <el-button :type="collected ? 'warning' : ''" @click="toggleCollect" :loading="interacting">
          📌 {{ experience.collectCount || 0 }}
        </el-button>
        <el-button>
          💬 {{ experience.commentCount || 0 }}
        </el-button>
        <el-button @click="shareExperience">
          🔗 分享
        </el-button>
      </div>

      <!-- 正文内容 -->
      <div class="content-body" v-html="experience.content"></div>

      <!-- 标签 -->
      <div class="tags" v-if="experience.tags">
        <el-tag v-for="tag in experience.tags.split(',')" :key="tag" size="small" style="margin-right: 10px">
          {{ tag }}
        </el-tag>
      </div>
    </el-card>

    <!-- 评论区域 -->
    <el-card class="mt-4">
      <template #header>
        <span>评论 ({{ comments.length }})</span>
      </template>

      <!-- 发表评论 -->
      <div class="comment-input">
        <el-input
            v-model="newComment"
            type="textarea"
            :rows="3"
            placeholder="写下你的评论..."
            maxlength="500"
            show-word-limit
        />
        <div class="comment-actions">
          <el-button type="primary" @click="submitComment" :loading="commenting">发表评论</el-button>
        </div>
      </div>

      <!-- 评论列表 -->
      <div class="comment-list">
        <CommentItem
            v-for="comment in comments"
            :key="comment.commentId"
            :comment="comment"
            @reply="handleReply"
            @like="handleLikeComment"
            @delete="handleDeleteComment"
        />
        <el-empty v-if="!comments.length" description="暂无评论，快来抢沙发吧" />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
// ✅ 删除所有图标导入
// import { Star, Collection, ChatDotRound, Share, ThumbUp } from '@element-plus/icons-vue'
import {
  getExperienceDetail,
  likeExperience,
  collectExperience,
  getComments,
  addComment,
  likeComment,
  deleteComment
} from '@/api/experience'
import CommentItem from '@/components/CommentItem.vue'

// ✅ 使用在线 URL
const defaultAvatar = 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png'

const route = useRoute()
const loading = ref(false)
const interacting = ref(false)
const commenting = ref(false)
const experience = ref({})
const comments = ref([])
const newComment = ref('')
const liked = ref(false)
const collected = ref(false)
const replyToComment = ref(null)

onMounted(async () => {
  await loadExperienceDetail()
  await loadComments()
})

const loadExperienceDetail = async () => {
  loading.value = true
  try {
    const res = await getExperienceDetail(route.params.id)

    // ✅ 后端返回的是 { experience: {...}, isLiked: true, isCollected: false }
    experience.value = res.data.experience
    liked.value = res.data.isLiked || false      // ✅ 获取初始状态
    collected.value = res.data.isCollected || false  // ✅ 获取初始状态

    console.log('✅ 经验详情:', experience.value)
    console.log('✅ 点赞状态:', liked.value)
    console.log('✅ 收藏状态:', collected.value)
  } catch (error) {
    console.error('❌ 加载失败:', error)
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}


const loadComments = async () => {
  try {
    const res = await getComments(route.params.id)
    comments.value = res.data
  } catch (error) {
    console.error('加载评论失败:', error)
  }
}

const toggleLike = async () => {
  interacting.value = true
  try {
    const res = liked.value
        ? await unlikeExperience(route.params.id)
        : await likeExperience(route.params.id)
    liked.value = res.data.liked
    experience.value.likeCount = res.data.likeCount
    ElMessage.success(liked.value ? '点赞成功' : '已取消点赞')
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '操作失败')
  } finally {
    interacting.value = false
  }
}

const toggleCollect = async () => {
  interacting.value = true
  try {
    const res = collected
        ? await uncollectExperience(route.params.id)
        : await collectExperience(route.params.id)
    collected.value = res.data.collected
    experience.value.collectCount = res.data.collectCount
    ElMessage.success(collected.value ? '收藏成功' : '已取消收藏')
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '操作失败')
  } finally {
    interacting.value = false
  }
}

const submitComment = async () => {
  if (!newComment.value.trim()) {
    return ElMessage.warning('请输入评论内容')
  }

  commenting.value = true
  try {
    const payload = {
      content: newComment.value,
      parentId: replyToComment.value ? replyToComment.value.commentId : 0,
      replyToUserId: replyToComment.value ? replyToComment.value.userId : null
    }

    await addComment(route.params.id, payload)
    ElMessage.success('评论成功')
    newComment.value = ''
    replyToComment.value = null
    await loadComments()
  } catch (error) {
    ElMessage.error('评论失败')
  } finally {
    commenting.value = false
  }
}

const handleReply = (comment) => {
  replyToComment.value = comment
  newComment.value = `@${comment.nickname || comment.username} `
}

const handleLikeComment = async (comment) => {
  try {
    await likeComment(comment.commentId)
    comment.likeCount = (comment.likeCount || 0) + 1
    comment.liked = true
    ElMessage.success('点赞成功')
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const handleDeleteComment = async (comment) => {
  try {
    await ElMessageBox.confirm('确定删除此评论？', '提示', { type: 'warning' })
    await deleteComment(comment.commentId)
    ElMessage.success('删除成功')
    await loadComments()
  } catch (error) {
    if (error !== 'cancel') ElMessage.error('删除失败')
  }
}

const shareExperience = () => {
  ElMessage.info('分享功能开发中')
}

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
}
</script>

<style scoped>
.experience-detail {
  padding: 20px;
  max-width: 900px;
  margin: 0 auto;
}

.detail-header {
  margin-bottom: 20px;
}

.detail-header h1 {
  font-size: 24px;
  margin-bottom: 15px;
  color: #333;
}

.meta-info {
  display: flex;
  align-items: center;
  gap: 15px;
}

.user-info {
  flex: 1;
}

.nickname {
  display: block;
  font-weight: bold;
  color: #333;
}

.time {
  font-size: 13px;
  color: #999;
}

.interaction-bar {
  display: flex;
  gap: 15px;
  padding: 15px 0;
  border-top: 1px solid #eee;
  border-bottom: 1px solid #eee;
  margin: 20px 0;
}

.content-body {
  line-height: 1.8;
  color: #333;
  min-height: 200px;
}

.content-body :deep(img) {
  max-width: 100%;
  height: auto;
}

.content-body :deep(p) {
  margin: 15px 0;
}

.tags {
  margin-top: 20px;
  padding-top: 15px;
  border-top: 1px solid #eee;
}

.mt-4 {
  margin-top: 20px;
}

.comment-input {
  margin-bottom: 20px;
}

.comment-actions {
  display: flex;
  justify-content: flex-end;
  margin-top: 10px;
}

.comment-list {
  clear: both;
}
</style>
