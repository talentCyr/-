<template>
  <div class="login-page">
    <div class="login-container">
      <!-- 左侧：平台信息 -->
      <div class="login-left">
        <div class="welcome-content">
          <h1 class="welcome-title">🎓 高校大学生备考规划与经验共享平台</h1>
          <p class="welcome-subtitle">Smart Exam Preparation Platform</p>
          <div class="welcome-features">
            <div class="feature-item">
              <el-icon class="feature-icon"><Document /></el-icon>
              <span>AI 智能生成学习计划</span>
            </div>
            <div class="feature-item">
              <el-icon class="feature-icon"><Share /></el-icon>
              <span>海量备考经验共享</span>
            </div>
            <div class="feature-item">
              <el-icon class="feature-icon"><Collection /></el-icon>
              <span>智能错题本管理</span>
            </div>
            <div class="feature-item">
              <el-icon class="feature-icon"><TrendCharts /></el-icon>
              <span>学习进度追踪</span>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧：登录表单 -->
      <div class="login-right">
        <div class="login-box">
          <div class="login-header">
            <h2 class="login-title">欢迎登录</h2>
            <p class="login-subtitle">请选择登录方式</p>
          </div>

          <!-- 登录方式切换 -->
          <el-tabs v-model="loginType" class="login-tabs">
            <el-tab-pane label="👤 用户登录" name="user"></el-tab-pane>
            <el-tab-pane label="🔧 管理员登录" name="admin"></el-tab-pane>
          </el-tabs>

          <!-- 用户登录表单 -->
          <el-form
              v-if="loginType === 'user'"
              :model="userForm"
              :rules="userRules"
              ref="userFormRef"
              class="login-form"
          >
            <el-form-item prop="username">
              <el-input
                  v-model="userForm.username"
                  placeholder="用户名/邮箱/手机号"
                  size="large"
              />
            </el-form-item>

            <el-form-item prop="password">
              <el-input
                  v-model="userForm.password"
                  type="password"
                  placeholder="请输入密码"
                  size="large"
                  show-password
                  @keyup.enter="handleUserLogin"
              />
            </el-form-item>

            <el-form-item>
              <div class="form-options">
                <el-checkbox v-model="userForm.rememberMe">记住我</el-checkbox>
                <el-link type="primary" @click="$router.push('/user/forgot-password')">
                  忘记密码？
                </el-link>
              </div>
            </el-form-item>

            <el-form-item>
              <el-button
                  type="primary"
                  size="large"
                  @click="handleUserLogin"
                  :loading="userLoading"
                  style="width: 100%"
              >
                {{ userLoading ? '登录中...' : '用户登录' }}
              </el-button>
            </el-form-item>

            <div class="register-link">
              还没有账号？
              <el-link type="primary" @click="$router.push('/register')">立即注册</el-link>
            </div>
          </el-form>

          <!-- 管理员登录表单 -->
          <el-form
              v-if="loginType === 'admin'"
              :model="adminForm"
              :rules="adminRules"
              ref="adminFormRef"
              class="login-form"
          >
            <el-form-item prop="username">
              <el-input
                  v-model="adminForm.username"
                  placeholder="管理员用户名"
                  size="large"
              />
            </el-form-item>

            <el-form-item prop="password">
              <el-input
                  v-model="adminForm.password"
                  type="password"
                  placeholder="请输入密码"
                  size="large"
                  show-password
                  @keyup.enter="handleAdminLogin"
              />
            </el-form-item>

            <el-form-item>
              <el-button
                  type="danger"
                  size="large"
                  @click="handleAdminLogin"
                  :loading="adminLoading"
                  style="width: 100%"
              >
                {{ adminLoading ? '登录中...' : '管理员登录' }}
              </el-button>
            </el-form-item>
          </el-form>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Document, Share, Collection, TrendCharts } from '@element-plus/icons-vue'
// ✅ 修复：导入正确的 API 路径
import { userLogin } from '@/api/auth'
import { adminLogin } from '@/api/auth'

const router = useRouter()
const loginType = ref('user')
const userLoading = ref(false)
const adminLoading = ref(false)
const userFormRef = ref(null)
const adminFormRef = ref(null)

// 用户登录表单
const userForm = reactive({
  username: '',
  password: '',
  rememberMe: false
})

// 管理员登录表单
const adminForm = reactive({
  username: '',
  password: ''
})

// 用户表单验证规则
const userRules = {
  username: [
    { required: true, message: '请输入用户名/邮箱/手机号', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度至少 6 位', trigger: 'blur' }
  ]
}

// 管理员表单验证规则
const adminRules = {
  username: [
    { required: true, message: '请输入管理员用户名', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度至少 6 位', trigger: 'blur' }
  ]
}

// ✅ 用户登录（修复版）
const handleUserLogin = async () => {
  console.log('========================================')
  console.log('🔑 开始用户登录')
  console.log('📝 表单数据:', { username: userForm.username, password: '***' })

  // 表单验证
  try {
    await userFormRef.value.validate()
    console.log('✅ 表单验证通过')
  } catch (validateError) {
    console.error('❌ 表单验证失败:', validateError)
    return
  }

  userLoading.value = true

  try {
    // 调用登录 API
    console.log('📤 发送登录请求...')
    const res = await userLogin(userForm)
    console.log('📥 登录响应:', res)

    // ✅ 验证响应数据
    if (res.code === 200 && res.data) {
      console.log('✅ 登录成功')

      // ✅ 检查 Token 是否存在
      if (!res.data.token) {
        console.error('❌ 响应中没有 Token')
        ElMessage.error('登录失败：未获取到 Token')
        return
      }

      // ✅ 保存 Token 和用户信息到 localStorage
      localStorage.setItem('token', res.data.token)
      localStorage.setItem('userInfo', JSON.stringify(res.data))
      localStorage.setItem('userType', 'user')

      console.log('💾 Token 已保存:', res.data.token.substring(0, 20) + '...')
      console.log('💾 UserInfo 已保存:', res.data)
      console.log('💾 UserType 已保存：user')

      // ✅ 验证 localStorage
      console.log('🔍 验证 localStorage:')
      console.log('  token:', localStorage.getItem('token') ? '存在' : '不存在')
      console.log('  userInfo:', localStorage.getItem('userInfo') ? '存在' : '不存在')
      console.log('  userType:', localStorage.getItem('userType'))

      ElMessage.success('登录成功')

      // ✅ 跳转到用户首页
      console.log('🔄 跳转到 /home')
      router.push('/home')
    } else {
      console.error('❌ 登录失败:', res)
      ElMessage.error(res.message || '登录失败')
    }
  } catch (error) {
    console.error('❌ 登录异常:', error)
    console.error('❌ 错误详情:', error.response?.data)
    ElMessage.error(error.response?.data?.message || '登录失败')
  } finally {
    userLoading.value = false
    console.log('========================================')
  }
}

// ✅ 管理员登录（修复版）
const handleAdminLogin = async () => {
  console.log('========================================')
  console.log('🔑 开始管理员登录')
  console.log('📝 表单数据:', { username: adminForm.username, password: '***' })

  // 表单验证
  try {
    await adminFormRef.value.validate()
    console.log('✅ 表单验证通过')
  } catch (validateError) {
    console.error('❌ 表单验证失败:', validateError)
    return
  }

  adminLoading.value = true

  try {
    // 调用登录 API
    console.log('📤 发送登录请求...')
    const res = await adminLogin(adminForm)
    console.log('📥 登录响应:', res)

    // ✅ 验证响应数据
    if (res.code === 200 && res.data) {
      console.log('✅ 管理员登录成功')

      // ✅ 检查 Token 是否存在
      if (!res.data.token) {
        console.error('❌ 响应中没有 Token')
        ElMessage.error('登录失败：未获取到 Token')
        return
      }

      // ✅ 保存 Token 和管理员信息到 localStorage
      localStorage.setItem('adminToken', res.data.token)
      localStorage.setItem('adminInfo', JSON.stringify(res.data))
      localStorage.setItem('userType', 'admin')

      console.log('💾 adminToken 已保存:', res.data.token.substring(0, 20) + '...')
      console.log('💾 adminInfo 已保存:', res.data)
      console.log('💾 UserType 已保存：admin')

      // ✅ 验证 localStorage
      console.log('🔍 验证 localStorage:')
      console.log('  adminToken:', localStorage.getItem('adminToken') ? '存在' : '不存在')
      console.log('  adminInfo:', localStorage.getItem('adminInfo') ? '存在' : '不存在')
      console.log('  userType:', localStorage.getItem('userType'))

      ElMessage.success('管理员登录成功')

      // ✅ 跳转到管理员后台
      console.log('🔄 跳转到 /admin/dashboard')
      router.push('/admin/dashboard')
    } else {
      console.error('❌ 管理员登录失败:', res)
      ElMessage.error(res.message || '登录失败')
    }
  } catch (error) {
    console.error('❌ 管理员登录异常:', error)
    console.error('❌ 错误详情:', error.response?.data)
    ElMessage.error(error.response?.data?.message || '登录失败')
  } finally {
    adminLoading.value = false
    console.log('========================================')
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 20px;
}

.login-container {
  display: flex;
  width: 100%;
  max-width: 1200px;
  height: 600px;
  background: #fff;
  border-radius: 20px;
  overflow: hidden;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
}

.login-left {
  flex: 1;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;
  color: #fff;
}

.welcome-content {
  text-align: center;
}

.welcome-title {
  font-size: 32px;
  margin-bottom: 10px;
  font-weight: bold;
}

.welcome-subtitle {
  font-size: 16px;
  opacity: 0.9;
  margin-bottom: 40px;
}

.welcome-features {
  text-align: left;
}

.feature-item {
  display: flex;
  align-items: center;
  gap: 15px;
  margin: 15px 0;
  font-size: 16px;
}

.feature-icon {
  font-size: 24px;
}

.login-right {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;
  background: #fff;
}

.login-box {
  width: 100%;
  max-width: 400px;
}

.login-header {
  text-align: center;
  margin-bottom: 30px;
}

.login-title {
  font-size: 28px;
  color: #333;
  margin-bottom: 10px;
}

.login-subtitle {
  color: #999;
  font-size: 14px;
}

.login-tabs {
  margin-bottom: 20px;
}

.login-tabs :deep(.el-tabs__item) {
  font-size: 16px;
}

.login-form {
  width: 100%;
}

.form-options {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
}

.register-link {
  text-align: center;
  margin-top: 15px;
  color: #666;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .login-container {
    flex-direction: column;
    height: auto;
  }

  .login-left {
    padding: 30px;
  }

  .welcome-title {
    font-size: 24px;
  }

  .login-right {
    padding: 30px;
  }
}
</style>
