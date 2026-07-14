<template>
  <div class="statistics-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <h2>学习统计</h2>
      <div class="header-actions">
        <el-radio-group v-model="timeRange" @change="loadStatistics">
          <el-radio-button label="day">今日</el-radio-button>
          <el-radio-button label="week">本周</el-radio-button>
          <el-radio-button label="month">本月</el-radio-button>
          <el-radio-button label="year">全年</el-radio-button>
        </el-radio-group>
        <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            @change="loadStatistics"
            style="margin-left: 20px"
        />
      </div>
    </div>

    <!-- 数据概览卡片 -->
    <el-row :gutter="20" class="overview-cards">
      <el-col :xs="24" :sm="12" :md="6">
        <el-card shadow="hover" class="stat-card">
          <div class="card-icon" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%)">
            <el-icon><Clock /></el-icon>
          </div>
          <div class="card-content">
            <div class="stat-value">{{ statistics.totalStudyTime }}</div>
            <div class="stat-label">学习时长 (小时)</div>
            <div class="stat-trend" :class="statistics.studyTimeTrend >= 0 ? 'up' : 'down'">
              <el-icon><Top /></el-icon>
              <span>{{ Math.abs(statistics.studyTimeTrend) }}%</span>
              <span>较上期</span>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :xs="24" :sm="12" :md="6">
        <el-card shadow="hover" class="stat-card">
          <div class="card-icon" style="background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%)">
            <el-icon><Document /></el-icon>
          </div>
          <div class="card-content">
            <div class="stat-value">{{ statistics.completedTasks }}</div>
            <div class="stat-label">完成任务 (个)</div>
            <div class="stat-trend" :class="statistics.taskTrend >= 0 ? 'up' : 'down'">
              <el-icon><Top /></el-icon>
              <span>{{ Math.abs(statistics.taskTrend) }}%</span>
              <span>较上期</span>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :xs="24" :sm="12" :md="6">
        <el-card shadow="hover" class="stat-card">
          <div class="card-icon" style="background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)">
            <el-icon><TrendCharts /></el-icon>
          </div>
          <div class="card-content">
            <div class="stat-value">{{ statistics.activeDays }}</div>
            <div class="stat-label">活跃天数 (天)</div>
            <div class="stat-trend" :class="statistics.activeDaysTrend >= 0 ? 'up' : 'down'">
              <el-icon><Top /></el-icon>
              <span>{{ Math.abs(statistics.activeDaysTrend) }}%</span>
              <span>较上期</span>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :xs="24" :sm="12" :md="6">
        <el-card shadow="hover" class="stat-card">
          <div class="card-icon" style="background: linear-gradient(135deg, #fa709a 0%, #fee140 100%)">
            <el-icon><Trophy /></el-icon>
          </div>
          <div class="card-content">
            <div class="stat-value">{{ statistics.continuousDays }}</div>
            <div class="stat-label">连续学习 (天)</div>
            <div class="stat-trend">
              <span v-if="statistics.continuousDays >= 7" style="color: #67c23a">🔥 保持中</span>
              <span v-else style="color: #909399">继续加油</span>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表区域 -->
    <el-row :gutter="20" class="chart-row">
      <!-- 学习时长趋势图 -->
      <el-col :xs="24" :lg="16">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>学习时长趋势</span>
              <el-radio-group v-model="chartType" size="small">
                <el-radio-button label="line">折线图</el-radio-button>
                <el-radio-button label="bar">柱状图</el-radio-button>
              </el-radio-group>
            </div>
          </template>
          <div ref="studyTimeChart" class="chart-container" style="height: 350px"></div>
        </el-card>
      </el-col>

      <!-- 任务完成分布 -->
      <el-col :xs="24" :lg="8">
        <el-card shadow="hover">
          <template #header>
            <span>任务完成分布</span>
          </template>
          <div ref="taskChart" class="chart-container" style="height: 350px"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="chart-row">
      <!-- 错题统计 -->
      <el-col :xs="24" :md="12">
        <el-card shadow="hover">
          <template #header>
            <span>错题掌握情况</span>
          </template>
          <div ref="wrongChart" class="chart-container" style="height: 300px"></div>
        </el-card>
      </el-col>

      <!-- 积分统计 -->
      <el-col :xs="24" :md="12">
        <el-card shadow="hover">
          <template #header>
            <span>积分获取统计</span>
          </template>
          <div ref="pointsChart" class="chart-container" style="height: 300px"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 详细数据表格 -->
    <el-card shadow="hover" class="detail-card">
      <template #header>
        <div class="card-header">
          <span>每日学习详情</span>
          <el-button type="primary" size="small" @click="exportData">
            <el-icon><Download /></el-icon>
            导出数据
          </el-button>
        </div>
      </template>
      <el-table :data="dailyData" style="width: 100%" v-loading="loading">
        <el-table-column prop="date" label="日期" width="120" sortable />
        <el-table-column prop="studyDuration" label="学习时长 (分钟)" width="150" sortable>
          <template #default="scope">
            {{ formatDuration(scope.row.studyDuration) }}
          </template>
        </el-table-column>
        <el-table-column prop="taskCompletedCount" label="完成任务" width="100" sortable />
        <el-table-column prop="wrongQuestionCount" label="新增错题" width="100" sortable />
        <el-table-column prop="activeDaysStreak" label="连续天数" width="100" sortable />
        <el-table-column prop="pointsEarned" label="获得积分" width="100" sortable />
        <el-table-column label="学习状态" width="120">
          <template #default="scope">
            <el-tag :type="getDayStatusType(scope.row.studyDuration)">
              {{ getDayStatus(scope.row.studyDuration) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="scope">
            <el-button size="small" @click="viewDayDetail(scope.row)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination-container" v-if="total > pageSize">
        <el-pagination
            v-model:current-page="currentPage"
            v-model:page-size="pageSize"
            :page-sizes="[10, 20, 50]"
            layout="total, sizes, prev, pager, next"
            :total="total"
            @size-change="loadDailyData"
            @current-change="loadDailyData"
        />
      </div>
    </el-card>

    <!-- 学习建议 -->
    <el-card shadow="hover" class="suggestion-card">
      <template #header>
        <span>💡 学习建议</span>
      </template>
      <el-alert
          v-for="(suggestion, index) in suggestions"
          :key="index"
          :title="suggestion.title"
          :type="suggestion.type"
          :closable="false"
          show-icon
          style="margin-bottom: 10px"
      >
        <template #default>
          {{ suggestion.content }}
        </template>
      </el-alert>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import {
  Clock,
  Document,
  TrendCharts,
  Trophy,
  Top,
  Bottom,
  Download
} from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import { getStatistics, getDailyData } from '@/api/auxiliary'

// 时间范围
const timeRange = ref('week')
const dateRange = ref([])
const chartType = ref('line')

// 统计数据
const statistics = ref({
  totalStudyTime: 0,
  studyTimeTrend: 0,
  completedTasks: 0,
  taskTrend: 0,
  activeDays: 0,
  activeDaysTrend: 0,
  continuousDays: 0,
  totalPoints: 0,
  wrongQuestions: 0,
  masteryRate: 0
})

// 图表实例
const studyTimeChart = ref(null)
const taskChart = ref(null)
const wrongChart = ref(null)
const pointsChart = ref(null)
let charts = []

// 表格数据
const dailyData = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const loading = ref(false)

// 学习建议
const suggestions = ref([])

// 加载统计数据
const loadStatistics = async () => {
  try {
    const res = await getStatistics({
      timeRange: timeRange.value,
      startDate: dateRange.value?.[0],
      endDate: dateRange.value?.[1]
    })
    statistics.value = res.data
    generateSuggestions()
  } catch (error) {
    ElMessage.error('加载统计数据失败')
  }
}

// 加载每日数据
const loadDailyData = async () => {
  loading.value = true
  try {
    const res = await getDailyData({
      page: currentPage.value,
      size: pageSize.value,
      timeRange: timeRange.value
    })
    dailyData.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (error) {
    ElMessage.error('加载每日数据失败')
  } finally {
    loading.value = false
  }
}

// 生成学习建议
const generateSuggestions = () => {
  const list = []
  const stats = statistics.value

  if (stats.continuousDays >= 7) {
    list.push({
      title: '🎉 连续学习达人',
      content: `您已连续学习${stats.continuousDays}天，保持这个节奏，考试一定没问题！`,
      type: 'success'
    })
  } else if (stats.continuousDays < 3) {
    list.push({
      title: '💪 加油坚持',
      content: '连续学习天数较少，建议制定每日学习计划，培养学习习惯。',
      type: 'warning'
    })
  }

  if (stats.totalStudyTime < 10) {
    list.push({
      title: '⏰ 增加学习时长',
      content: '本周学习时长不足，建议每天增加 1-2 小时学习时间。',
      type: 'info'
    })
  }

  if (stats.masteryRate < 50) {
    list.push({
      title: '📚 加强错题复习',
      content: '错题掌握率较低，建议使用艾宾浩斯复习法及时复习错题。',
      type: 'warning'
    })
  }

  if (stats.completedTasks > 50) {
    list.push({
      title: '🌟 任务完成优秀',
      content: '任务完成率很高，继续保持！可以适当增加挑战性任务。',
      type: 'success'
    })
  }

  suggestions.value = list
}

// 初始化图表
const initCharts = () => {
  nextTick(() => {
    // 学习时长趋势图
    if (studyTimeChart.value) {
      const chart = echarts.init(studyTimeChart.value)
      chart.setOption({
        tooltip: {
          trigger: 'axis',
          formatter: '{b}<br />{a}: {c} 分钟'
        },
        grid: {
          left: '3%',
          right: '4%',
          bottom: '3%',
          containLabel: true
        },
        xAxis: {
          type: 'category',
          boundaryGap: false,
          data: ['周一', '周二', '周三', '周四', '周五', '周六', '周日']
        },
        yAxis: {
          type: 'value',
          name: '分钟'
        },
        series: [
          {
            name: '学习时长',
            type: chartType.value,
            data: [120, 132, 101, 134, 90, 230, 210],
            smooth: true,
            areaStyle: {
              color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                { offset: 0, color: 'rgba(64, 158, 255, 0.5)' },
                { offset: 1, color: 'rgba(64, 158, 255, 0.05)' }
              ])
            },
            itemStyle: {
              color: '#409eff'
            }
          }
        ]
      })
      charts.push(chart)
    }

    // 任务完成分布图
    if (taskChart.value) {
      const chart = echarts.init(taskChart.value)
      chart.setOption({
        tooltip: {
          trigger: 'item',
          formatter: '{a} <br/>{b}: {c} ({d}%)'
        },
        legend: {
          orient: 'vertical',
          left: 'left'
        },
        series: [
          {
            name: '任务状态',
            type: 'pie',
            radius: '50%',
            data: [
              { value: 1048, name: '已完成', itemStyle: { color: '#67c23a' } },
              { value: 300, name: '进行中', itemStyle: { color: '#409eff' } },
              { value: 100, name: '待处理', itemStyle: { color: '#e6a23c' } },
              { value: 50, name: '已跳过', itemStyle: { color: '#909399' } }
            ],
            emphasis: {
              itemStyle: {
                shadowBlur: 10,
                shadowOffsetX: 0,
                shadowColor: 'rgba(0, 0, 0, 0.5)'
              }
            }
          }
        ]
      })
      charts.push(chart)
    }

    // 错题掌握情况图
    if (wrongChart.value) {
      const chart = echarts.init(wrongChart.value)
      chart.setOption({
        tooltip: {
          trigger: 'item'
        },
        radar: {
          indicator: [
            { name: '未掌握', max: 100 },
            { name: '部分掌握', max: 100 },
            { name: '已掌握', max: 100 }
          ]
        },
        series: [
          {
            name: '错题掌握',
            type: 'radar',
            data: [
              {
                value: [30, 40, 80],
                name: '掌握情况',
                areaStyle: {
                  color: 'rgba(245, 108, 108, 0.3)'
                },
                itemStyle: {
                  color: '#f56c6c'
                }
              }
            ]
          }
        ]
      })
      charts.push(chart)
    }

    // 积分统计图
    if (pointsChart.value) {
      const chart = echarts.init(pointsChart.value)
      chart.setOption({
        tooltip: {
          trigger: 'axis',
          axisPointer: {
            type: 'shadow'
          }
        },
        grid: {
          left: '3%',
          right: '4%',
          bottom: '3%',
          containLabel: true
        },
        xAxis: {
          type: 'category',
          data: ['任务完成', '错题复习', '经验发布', '连续签到', '其他']
        },
        yAxis: {
          type: 'value',
          name: '积分'
        },
        series: [
          {
            name: '积分来源',
            type: 'bar',
            barWidth: '40%',
            data: [500, 300, 200, 150, 100],
            itemStyle: {
              color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                { offset: 0, color: '#f093fb' },
                { offset: 1, color: '#f5576c' }
              ])
            }
          }
        ]
      })
      charts.push(chart)
    }
  })
}

// 格式化时长
const formatDuration = (minutes) => {
  if (!minutes) return '0 分钟'
  const hours = Math.floor(minutes / 60)
  const mins = minutes % 60
  if (hours > 0) {
    return `${hours}小时${mins}分钟`
  }
  return `${mins}分钟`
}

// 获取日状态类型
const getDayStatusType = (duration) => {
  if (duration >= 180) return 'success'
  if (duration >= 60) return 'warning'
  return 'info'
}

// 获取日状态文本
const getDayStatus = (duration) => {
  if (duration >= 180) return '优秀'
  if (duration >= 60) return '良好'
  return '待加强'
}

// 查看详情
const viewDayDetail = (row) => {
  ElMessage.info(`查看 ${row.date} 的学习详情`)
  // TODO: 跳转到详情页或打开对话框
}

// 导出数据
const exportData = () => {
  ElMessage.success('数据导出功能开发中')
  // TODO: 实现 Excel 导出
}

// 窗口大小变化时重新渲染图表
const handleResize = () => {
  charts.forEach(chart => chart.resize())
}

// 生命周期
onMounted(() => {
  loadStatistics()
  loadDailyData()
  initCharts()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  charts.forEach(chart => chart.dispose())
})
</script>

<style scoped>
.statistics-page {
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  flex-wrap: wrap;
  gap: 15px;
}

.page-header h2 {
  margin: 0;
  color: #333;
}

.header-actions {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
}

.overview-cards {
  margin-bottom: 20px;
}

.stat-card {
  display: flex;
  align-items: center;
  padding: 10px;
}

.card-icon {
  width: 60px;
  height: 60px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 15px;
  flex-shrink: 0;
}

.card-icon .el-icon {
  font-size: 30px;
  color: #fff;
}

.card-content {
  flex: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #333;
  line-height: 1.2;
}

.stat-label {
  font-size: 14px;
  color: #999;
  margin: 5px 0;
}

.stat-trend {
  font-size: 12px;
  display: flex;
  align-items: center;
  gap: 3px;
}

.stat-trend.up {
  color: #67c23a;
}

.stat-trend.down {
  color: #f56c6c;
}

.chart-row {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.chart-container {
  width: 100%;
}

.detail-card {
  margin-bottom: 20px;
}

.pagination-container {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}

.suggestion-card {
  margin-bottom: 20px;
}

/* 响应式调整 */
@media (max-width: 768px) {
  .page-header {
    flex-direction: column;
    align-items: flex-start;
  }

  .header-actions {
    width: 100%;
    flex-direction: column;
    gap: 10px;
  }

  .stat-card {
    flex-direction: column;
    text-align: center;
  }

  .card-icon {
    margin-right: 0;
    margin-bottom: 10px;
  }
}
</style>
