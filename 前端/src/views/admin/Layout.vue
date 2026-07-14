<template>
  <el-container class="admin-layout">
    <el-aside width="200px">
      <div class="logo">管理后台</div>
      <el-menu :default-active="activeMenu" router background-color="#304156" text-color="#bfcbd9" active-text-color="#409EFF">
        <el-menu-item index="/admin/dashboard">
          <el-icon><HomeFilled /></el-icon>
          <span>控制台</span>
        </el-menu-item>
<!--        <el-menu-item index="/admin/experiences">-->
<!--          <el-icon><Document /></el-icon>-->
<!--          <span>经验审核</span>-->
<!--        </el-menu-item>-->
<!--        <el-menu-item index="/admin/users">-->
<!--          <el-icon><User /></el-icon>-->
<!--          <span>用户管理</span>-->
<!--        </el-menu-item>-->
<!--        <el-menu-item index="/admin/logs">-->
<!--          <el-icon><List /></el-icon>-->
<!--          <span>操作日志</span>-->
<!--        </el-menu-item>-->
      </el-menu>
    </el-aside>
    <el-container>
      <el-header>
        <div class="header-content">
          <span>欢迎，{{ adminInfo.nickname || adminInfo.username }}</span>
          <el-button size="small" @click="logout">退出登录</el-button>
        </div>
      </el-header>
      <el-main>
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { HomeFilled, Document, User, List } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()

const adminInfo = computed(() => JSON.parse(localStorage.getItem('adminInfo') || '{}'))
const activeMenu = computed(() => route.path)

const logout = () => {
  localStorage.removeItem('adminToken')
  localStorage.removeItem('adminInfo')
  router.push('/admin/login')
}
</script>

<style scoped>
.admin-layout {
  height: 100vh;
}
.el-aside {
  background-color: #304156;
  color: #fff;
}
.logo {
  height: 60px;
  line-height: 60px;
  text-align: center;
  font-size: 20px;
  font-weight: bold;
  color: #fff;
  background-color: #263445;
}
.el-header {
  background-color: #fff;
  border-bottom: 1px solid #e6e6e6;
  display: flex;
  align-items: center;
}
.header-content {
  flex: 1;
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
