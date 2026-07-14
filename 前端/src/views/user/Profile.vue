<template>
  <div class="profile-page">
    <el-card class="profile-card">
      <template #header>
        <div class="card-header">
          <span>👤 个人资料</span>
          <el-button @click="$router.push('/home')">返回首页</el-button>
        </div>
      </template>

      <el-form :model="form" label-width="100px" style="max-width: 600px">
        <el-form-item label="头像">
          <el-avatar :size="100" :src="form.avatarUrl || defaultAvatar" />
          <el-upload
              class="avatar-uploader"
              action="/api/common/upload"
              :show-file-list="false"
              :on-success="handleAvatarSuccess"
              :before-upload="beforeAvatarUpload"
          >
            <el-button size="small" style="margin-left: 10px">更换头像</el-button>
          </el-upload>
        </el-form-item>

        <el-form-item label="用户名">
          <el-input v-model="form.username" disabled />
        </el-form-item>

        <el-form-item label="昵称">
          <el-input v-model="form.nickname" placeholder="请输入昵称" />
        </el-form-item>

        <el-form-item label="邮箱">
          <el-input v-model="form.email" placeholder="请输入邮箱" />
        </el-form-item>

        <el-form-item label="手机号">
          <el-input v-model="form.phone" placeholder="请输入手机号" />
        </el-form-item>

        <el-form-item label="用户等级">
          <el-tag>LV.{{ form.userLevel || 1 }}</el-tag>
        </el-form-item>

        <el-form-item label="积分">
          <el-tag type="warning">{{ form.totalPoints || 0 }} 分</el-tag>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="submitProfile" :loading="submitting">保存修改</el-button>
          <el-button @click="$router.push('/home')">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { updateProfile } from '@/api/user'

const router = useRouter()
const userStore = useUserStore()
const submitting = ref(false)
const defaultAvatar = 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png'

const form = reactive({
  username: '',
  nickname: '',
  email: '',
  phone: '',
  avatarUrl: '',
  userLevel: 1,
  totalPoints: 0
})

onMounted(() => {
  // 从 Store 加载用户信息
  const info = userStore.userInfo
  if (info) {
    form.username = info.username || ''
    form.nickname = info.nickname || ''
    form.email = info.email || ''
    form.phone = info.phone || ''
    form.avatarUrl = info.avatarUrl || ''
    form.userLevel = info.userLevel || 1
    form.totalPoints = info.totalPoints || 0
  }
})

const handleAvatarSuccess = (response) => {
  if (response.code === 200) {
    form.avatarUrl = response.data.url
    ElMessage.success('头像上传成功')
  }
}

const beforeAvatarUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt2M = file.size / 1024 / 1024 < 2
  if (!isImage) {
    ElMessage.error('只能上传图片文件')
  }
  if (!isLt2M) {
    ElMessage.error('图片大小不能超过 2MB')
  }
  return isImage && isLt2M
}

const submitProfile = async () => {
  submitting.value = true
  try {
    const res = await updateProfile({
      nickname: form.nickname,
      email: form.email,
      phone: form.phone,
      avatarUrl: form.avatarUrl
    })

    if (res.code === 200) {
      ElMessage.success('保存成功')
      // 更新 Store
      userStore.setUserInfo({
        ...userStore.userInfo,
        nickname: form.nickname,
        email: form.email,
        phone: form.phone,
        avatarUrl: form.avatarUrl
      })
      router.push('/home')
    } else {
      ElMessage.error(res.message || '保存失败')
    }
  } catch (error) {
    ElMessage.error('保存失败')
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped>
.profile-page {
  padding: 20px;
  max-width: 800px;
  margin: 0 auto;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.avatar-uploader {
  display: inline-block;
}
</style>
