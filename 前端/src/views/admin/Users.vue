<template>
  <div class="admin-users">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>👥 用户管理</span>
          <el-input v-model="searchKeyword" placeholder="搜索用户名" style="width: 200px" @keyup.enter="loadUsers" />
        </div>
      </template>

      <el-table :data="users" v-loading="loading" style="width: 100%">
        <el-table-column prop="userId" label="ID" width="80" />
        <el-table-column prop="username" label="用户名" />
        <el-table-column prop="nickname" label="昵称" />
        <el-table-column prop="email" label="邮箱" />
        <el-table-column prop="phone" label="手机号" />
        <el-table-column prop="userLevel" label="等级" width="80" />
        <el-table-column prop="accountStatus" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.accountStatus === 1 ? 'success' : 'danger'">
              {{ scope.row.accountStatus === 1 ? '正常' : '冻结' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="注册时间" width="180" />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="scope">
            <el-button size="small" type="danger" @click="toggleStatus(scope.row)">
              {{ scope.row.accountStatus === 1 ? '冻结' : '解冻' }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
          v-model:current-page="currentPage"
          :page-size="10"
          :total="total"
          @current-change="loadUsers"
          layout="total, prev, pager, next"
          style="margin-top: 20px; justify-content: center"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const users = ref([])
const currentPage = ref(1)
const total = ref(0)
const searchKeyword = ref('')

onMounted(() => {
  loadUsers()
})

const loadUsers = async () => {
  loading.value = true
  try {
    // TODO: 调用 API 获取用户列表
    users.value = [
      { userId: 1, username: 'test', nickname: '测试用户', email: 'test@example.com', phone: '13800138000', userLevel: 1, accountStatus: 1, createdAt: '2026-03-18 10:00:00' }
    ]
    total.value = 1
  } catch (error) {
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}

const toggleStatus = async (user) => {
  try {
    await ElMessageBox.confirm(`确定要${user.accountStatus === 1 ? '冻结' : '解冻'}该用户吗？`, '提示', { type: 'warning' })
    user.accountStatus = user.accountStatus === 1 ? 0 : 1
    ElMessage.success('操作成功')
  } catch (error) {
    if (error !== 'cancel') ElMessage.error('操作失败')
  }
}
</script>

<style scoped>
.admin-users {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
