<template>
  <div class="comment-item">
    <el-avatar :size="40" :src="comment.avatarUrl || defaultAvatar" />
    <div class="comment-content">
      <div class="comment-header">
        <span class="username">{{ comment.nickname || comment.username }}</span>
        <span class="time">{{ formatDate(comment.createdAt) }}</span>
        <span v-if="comment.replyToUsername" class="reply-to">回复 @{{ comment.replyToUsername }}</span>
      </div>
      <p class="comment-text">{{ comment.content }}</p>
      <div class="comment-actions">
        <el-button size="small" text @click="handleLike">
          👍 {{ comment.likeCount || 0 }}
        </el-button>
        <el-button size="small" text @click="handleReply">回复</el-button>
        <el-button
            v-if="canDelete"
            size="small"
            text
            type="danger"
            @click="handleDelete"
        >
          删除
        </el-button>
      </div>

      <div class="replies" v-if="comment.replies && comment.replies.length">
        <CommentItem
            v-for="reply in comment.replies"
            :key="reply.commentId"
            :comment="reply"
            @reply="$emit('reply', $event)"
            @like="$emit('like', $event)"
            @delete="$emit('delete', $event)"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const defaultAvatar = 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png'

const props = defineProps({
  comment: {
    type: Object,
    required: true
  }
})

const emit = defineEmits(['reply', 'like', 'delete'])

const currentUserId = 1

const canDelete = computed(() => {
  return props.comment.userId === currentUserId
})

const handleLike = () => {
  emit('like', props.comment)
}

const handleReply = () => {
  emit('reply', props.comment)
}

const handleDelete = () => {
  emit('delete', props.comment)
}

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  const now = new Date()
  const diff = now - date

  if (diff < 60000) return '刚刚'
  if (diff < 3600000) return Math.floor(diff / 60000) + '分钟前'
  if (diff < 86400000) return Math.floor(diff / 3600000) + '小时前'
  return `${date.getMonth() + 1}/${date.getDate()}`
}
</script>

<style scoped>
.comment-item {
  display: flex;
  gap: 15px;
  padding: 15px 0;
  border-bottom: 1px solid #eee;
}

.comment-content {
  flex: 1;
}

.comment-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 8px;
}

.username {
  font-weight: bold;
  color: #333;
}

.time {
  font-size: 13px;
  color: #999;
}

.reply-to {
  font-size: 13px;
  color: #409EFF;
}

.comment-text {
  color: #666;
  line-height: 1.6;
  margin-bottom: 10px;
  white-space: pre-wrap;
}

.comment-actions {
  display: flex;
  gap: 10px;
}

.replies {
  margin-top: 15px;
  padding-left: 55px;
  border-left: 2px solid #f0f0f0;
}
</style>
