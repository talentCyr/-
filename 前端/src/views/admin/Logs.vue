<template>
  <div class="admin-logs">
    <el-card>
      <template #header>
        <span>📋 操作日志</span>
      </template>

      <el-table :data="logs" v-loading="loading" style="width: 100%">
        <el-table-column prop="logId" label="ID" width="80" />
        <el-table-column prop="username" label="操作人" width="120" />
        <el-table-column prop="action" label="操作" width="150" />
        <el-table-column prop="module" label="模块" width="120" />
        <el-table-column prop="ip" label="IP 地址" width="150" />
        <el-table-column prop="createdAt" label="操作时间" width="180" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.status === 'success' ? 'success' : 'danger'">
              {{ scope.row.status === 'success' ? '成功' : '失败' }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
          v-model:current-page="currentPage"
          :page-size="10"
          :total="total"
          @current-change="loadLogs"
          layout="total, prev, pager, next"
          style="margin-top: 20px; justify-content: center"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'

const loading = ref(false)
const logs = ref([])
const currentPage = ref(1)
const total = ref(0)

onMounted(() => {
  loadLogs()
})

const loadLogs = async () => {
  loading.value = true
  try {
    // TODO: 调用 API 获取日志列表
    logs.value = [
      { logId: 1, username: 'admin', action: '登录', module: '系统', ip: '192.168.1.100', createdAt: '2026-03-18 10:00:00', status: 'success' }
    ]
    total.value = 1
  } catch (error) {
    console.error('加载失败:', error)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.admin-logs {
  padding: 20px;
}
</style>
