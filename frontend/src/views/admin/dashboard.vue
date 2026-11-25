<template>
  <div class="dashboard-page">
    <!-- 顶部统计卡片 -->
    <div class="stats-row">
      <div class="stat-card" style="background: linear-gradient(135deg, #2563eb, #3b82f6);">
        <div class="stat-icon">
          <el-icon size="32"><User /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ stats.userCount }}</div>
          <div class="stat-label">用户总数</div>
        </div>
        <div class="stat-extra">今日 +{{ stats.todayUserCount }}</div>
      </div>
      <div class="stat-card" style="background: linear-gradient(135deg, #059669, #10b981);">
        <div class="stat-icon">
          <el-icon size="32"><Reading /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ stats.courseCount }}</div>
          <div class="stat-label">课程总数</div>
        </div>
      </div>
      <div class="stat-card" style="background: linear-gradient(135deg, #0891b2, #06b6d4);">
        <div class="stat-icon">
          <el-icon size="32"><EditPen /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ stats.examCount }}</div>
          <div class="stat-label">考试总数</div>
        </div>
        <div class="stat-extra">今日 {{ stats.todayExamCount }} 次</div>
      </div>
      <div class="stat-card" style="background: linear-gradient(135deg, #7c3aed, #8b5cf6);">
        <div class="stat-icon">
          <el-icon size="32"><Document /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ stats.questionCount }}</div>
          <div class="stat-label">题库总数</div>
        </div>
      </div>
      <div class="stat-card" style="background: linear-gradient(135deg, #dc2626, #ef4444);">
        <div class="stat-icon">
          <el-icon size="32"><ChatDotRound /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ stats.discussionCount }}</div>
          <div class="stat-label">帖子总数</div>
        </div>
      </div>
    </div>

    <!-- 图表区域第一行 -->
    <div class="chart-row">
      <div class="chart-card">
        <div class="chart-header">
          <h3>近7天学习趋势</h3>
        </div>
        <div ref="learnTrendChart" class="chart-container"></div>
      </div>
      <div class="chart-card">
        <div class="chart-header">
          <h3>用户注册趋势</h3>
        </div>
        <div ref="userTrendChart" class="chart-container"></div>
      </div>
    </div>

    <!-- 图表区域第二行 -->
    <div class="chart-row three-cols">
      <div class="chart-card">
        <div class="chart-header">
          <h3>用户角色分布</h3>
        </div>
        <div ref="roleChart" class="chart-container"></div>
      </div>
      <div class="chart-card">
        <div class="chart-header">
          <h3>课程分类统计</h3>
        </div>
        <div ref="categoryChart" class="chart-container"></div>
      </div>
      <div class="chart-card">
        <div class="chart-header">
          <h3>题目类型分布</h3>
        </div>
        <div ref="questionTypeChart" class="chart-container"></div>
      </div>
    </div>

    <!-- 图表区域第三行 -->
    <div class="chart-row">
      <div class="chart-card">
        <div class="chart-header">
          <h3>考试成绩分布</h3>
        </div>
        <div ref="scoreChart" class="chart-container"></div>
      </div>
      <div class="chart-card">
        <div class="chart-header">
          <h3>热门课程TOP10</h3>
        </div>
        <div ref="hotCourseChart" class="chart-container"></div>
      </div>
    </div>

    <!-- 底部信息区域 -->
    <div class="info-row">
      <div class="info-card">
        <div class="card-header">
          <h3>快捷操作</h3>
        </div>
        <div class="quick-actions">
          <el-button type="primary" @click="$router.push('/admin/user')">
            <el-icon><User /></el-icon>用户管理
          </el-button>
          <el-button type="success" @click="$router.push('/admin/course')">
            <el-icon><Reading /></el-icon>课程管理
          </el-button>
          <el-button type="warning" @click="$router.push('/admin/exam')">
            <el-icon><EditPen /></el-icon>考试管理
          </el-button>
          <el-button type="info" @click="$router.push('/admin/question')">
            <el-icon><Document /></el-icon>题库管理
          </el-button>
        </div>
      </div>
      <div class="info-card">
        <div class="card-header">
          <h3>系统信息</h3>
        </div>
        <el-descriptions :column="2" border size="small">
          <el-descriptions-item label="系统名称">在线学习系统</el-descriptions-item>
          <el-descriptions-item label="版本">v1.0.0</el-descriptions-item>
          <el-descriptions-item label="后端技术">Spring Boot + MyBatis-Plus</el-descriptions-item>
          <el-descriptions-item label="前端技术">Vue 3 + Element Plus</el-descriptions-item>
          <el-descriptions-item label="数据库">MySQL 8.0</el-descriptions-item>
          <el-descriptions-item label="JDK版本">JDK 1.8+</el-descriptions-item>
        </el-descriptions>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import * as echarts from 'echarts'
import {
  getStats,
  getUserRoleDistribution,
  getCourseCategoryStats,
  getUserRegisterTrend,
  getLearnTrend,
  getQuestionTypeStats,
  getExamScoreDistribution,
  getHotCourses
} from '@/api/dashboard'

// 统计数据
const stats = ref({
  userCount: 0,
  courseCount: 0,
  examCount: 0,
  discussionCount: 0,
  questionCount: 0,
  todayUserCount: 0,
  todayLearnCount: 0,
  todayExamCount: 0
})

// 图表引用
const learnTrendChart = ref(null)
const userTrendChart = ref(null)
const roleChart = ref(null)
const categoryChart = ref(null)
const questionTypeChart = ref(null)
const scoreChart = ref(null)
const hotCourseChart = ref(null)

// 图表实例
let chartInstances = []

// 主题色配置
const colors = ['#2563eb', '#059669', '#0891b2', '#7c3aed', '#dc2626', '#f59e0b', '#10b981']

// 初始化图表
const initCharts = async () => {
  await nextTick()
  
  // 学习趋势图
  initLearnTrendChart()
  
  // 用户注册趋势图
  initUserTrendChart()
  
  // 用户角色分布
  initRoleChart()
  
  // 课程分类统计
  initCategoryChart()
  
  // 题目类型分布
  initQuestionTypeChart()
  
  // 考试成绩分布
  initScoreChart()
  
  // 热门课程
  initHotCourseChart()
}

// 学习趋势图
const initLearnTrendChart = async () => {
  const chart = echarts.init(learnTrendChart.value)
  chartInstances.push(chart)
  
  try {
    const res = await getLearnTrend()
    const data = res.data
    
    chart.setOption({
      tooltip: {
        trigger: 'axis',
        backgroundColor: 'rgba(255,255,255,0.95)',
        borderColor: '#e2e8f0',
        textStyle: { color: '#1e293b' }
      },
      legend: {
        data: ['学习记录', '考试次数'],
        bottom: 0
      },
      grid: {
        left: '3%',
        right: '4%',
        bottom: '15%',
        top: '10%',
        containLabel: true
      },
      xAxis: {
        type: 'category',
        data: data.dates,
        axisLine: { lineStyle: { color: '#e2e8f0' } },
        axisLabel: { color: '#64748b' }
      },
      yAxis: {
        type: 'value',
        axisLine: { show: false },
        splitLine: { lineStyle: { color: '#f1f5f9' } },
        axisLabel: { color: '#64748b' }
      },
      series: [
        {
          name: '学习记录',
          type: 'line',
          smooth: true,
          data: data.learnCounts,
          itemStyle: { color: '#2563eb' },
          areaStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: 'rgba(37, 99, 235, 0.3)' },
              { offset: 1, color: 'rgba(37, 99, 235, 0.05)' }
            ])
          }
        },
        {
          name: '考试次数',
          type: 'line',
          smooth: true,
          data: data.examCounts,
          itemStyle: { color: '#059669' },
          areaStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: 'rgba(5, 150, 105, 0.3)' },
              { offset: 1, color: 'rgba(5, 150, 105, 0.05)' }
            ])
          }
        }
      ]
    })
  } catch (e) {
    console.error('加载学习趋势失败', e)
  }
}

// 用户注册趋势图
const initUserTrendChart = async () => {
  const chart = echarts.init(userTrendChart.value)
  chartInstances.push(chart)
  
  try {
    const res = await getUserRegisterTrend()
    const data = res.data
    
    chart.setOption({
      tooltip: {
        trigger: 'axis',
        backgroundColor: 'rgba(255,255,255,0.95)',
        borderColor: '#e2e8f0',
        textStyle: { color: '#1e293b' }
      },
      grid: {
        left: '3%',
        right: '4%',
        bottom: '10%',
        top: '10%',
        containLabel: true
      },
      xAxis: {
        type: 'category',
        data: data.dates,
        axisLine: { lineStyle: { color: '#e2e8f0' } },
        axisLabel: { color: '#64748b' }
      },
      yAxis: {
        type: 'value',
        minInterval: 1,
        axisLine: { show: false },
        splitLine: { lineStyle: { color: '#f1f5f9' } },
        axisLabel: { color: '#64748b' }
      },
      series: [{
        type: 'bar',
        data: data.counts,
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#3b82f6' },
            { offset: 1, color: '#2563eb' }
          ]),
          borderRadius: [4, 4, 0, 0]
        },
        barWidth: '50%'
      }]
    })
  } catch (e) {
    console.error('加载用户趋势失败', e)
  }
}

// 用户角色分布
const initRoleChart = async () => {
  const chart = echarts.init(roleChart.value)
  chartInstances.push(chart)
  
  try {
    const res = await getUserRoleDistribution()
    
    chart.setOption({
      tooltip: {
        trigger: 'item',
        formatter: '{b}: {c} ({d}%)'
      },
      legend: {
        bottom: 0,
        itemWidth: 12,
        itemHeight: 12
      },
      series: [{
        type: 'pie',
        radius: ['45%', '70%'],
        center: ['50%', '45%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 6,
          borderColor: '#fff',
          borderWidth: 2
        },
        label: {
          show: false
        },
        emphasis: {
          label: {
            show: true,
            fontSize: 14,
            fontWeight: 'bold'
          }
        },
        data: res.data,
        color: colors
      }]
    })
  } catch (e) {
    console.error('加载角色分布失败', e)
  }
}

// 课程分类统计
const initCategoryChart = async () => {
  const chart = echarts.init(categoryChart.value)
  chartInstances.push(chart)
  
  try {
    const res = await getCourseCategoryStats()
    
    chart.setOption({
      tooltip: {
        trigger: 'item',
        formatter: '{b}: {c} 门课程'
      },
      legend: {
        bottom: 0,
        itemWidth: 12,
        itemHeight: 12
      },
      series: [{
        type: 'pie',
        radius: '65%',
        center: ['50%', '45%'],
        roseType: 'area',
        itemStyle: {
          borderRadius: 6
        },
        label: {
          show: false
        },
        data: res.data,
        color: colors
      }]
    })
  } catch (e) {
    console.error('加载课程分类失败', e)
  }
}

// 题目类型分布
const initQuestionTypeChart = async () => {
  const chart = echarts.init(questionTypeChart.value)
  chartInstances.push(chart)
  
  try {
    const res = await getQuestionTypeStats()
    
    chart.setOption({
      tooltip: {
        trigger: 'item',
        formatter: '{b}: {c} 题 ({d}%)'
      },
      legend: {
        bottom: 0,
        itemWidth: 12,
        itemHeight: 12
      },
      series: [{
        type: 'pie',
        radius: ['45%', '70%'],
        center: ['50%', '45%'],
        itemStyle: {
          borderRadius: 6,
          borderColor: '#fff',
          borderWidth: 2
        },
        label: {
          show: false
        },
        emphasis: {
          label: {
            show: true,
            fontSize: 14,
            fontWeight: 'bold'
          }
        },
        data: res.data,
        color: ['#2563eb', '#059669', '#f59e0b', '#dc2626']
      }]
    })
  } catch (e) {
    console.error('加载题目类型失败', e)
  }
}

// 考试成绩分布
const initScoreChart = async () => {
  const chart = echarts.init(scoreChart.value)
  chartInstances.push(chart)
  
  try {
    const res = await getExamScoreDistribution()
    const data = res.data
    
    const names = data.map(d => d.name)
    const values = data.map(d => d.value)
    
    chart.setOption({
      tooltip: {
        trigger: 'axis',
        axisPointer: { type: 'shadow' }
      },
      grid: {
        left: '3%',
        right: '4%',
        bottom: '3%',
        top: '10%',
        containLabel: true
      },
      xAxis: {
        type: 'category',
        data: names,
        axisLine: { lineStyle: { color: '#e2e8f0' } },
        axisLabel: { color: '#64748b', fontSize: 11 }
      },
      yAxis: {
        type: 'value',
        minInterval: 1,
        axisLine: { show: false },
        splitLine: { lineStyle: { color: '#f1f5f9' } },
        axisLabel: { color: '#64748b' }
      },
      series: [{
        type: 'bar',
        data: values,
        itemStyle: {
          color: (params) => {
            const colorMap = {
              0: '#ef4444', // 不及格
              1: '#f59e0b', // 及格
              2: '#3b82f6', // 中等
              3: '#10b981', // 良好
              4: '#059669'  // 优秀
            }
            return colorMap[params.dataIndex] || '#2563eb'
          },
          borderRadius: [4, 4, 0, 0]
        },
        barWidth: '60%'
      }]
    })
  } catch (e) {
    console.error('加载成绩分布失败', e)
  }
}

// 热门课程TOP10
const initHotCourseChart = async () => {
  const chart = echarts.init(hotCourseChart.value)
  chartInstances.push(chart)
  
  try {
    const res = await getHotCourses()
    const data = res.data.slice(0, 10).reverse()
    
    const names = data.map(d => d.name.length > 10 ? d.name.substring(0, 10) + '...' : d.name)
    const learnCounts = data.map(d => d.learnCount || 0)
    const collectCounts = data.map(d => d.collectCount || 0)
    
    chart.setOption({
      tooltip: {
        trigger: 'axis',
        axisPointer: { type: 'shadow' }
      },
      legend: {
        data: ['学习人数', '收藏数'],
        bottom: 0
      },
      grid: {
        left: '3%',
        right: '4%',
        bottom: '15%',
        top: '5%',
        containLabel: true
      },
      xAxis: {
        type: 'value',
        axisLine: { show: false },
        splitLine: { lineStyle: { color: '#f1f5f9' } },
        axisLabel: { color: '#64748b' }
      },
      yAxis: {
        type: 'category',
        data: names,
        axisLine: { lineStyle: { color: '#e2e8f0' } },
        axisLabel: { color: '#64748b', fontSize: 11 }
      },
      series: [
        {
          name: '学习人数',
          type: 'bar',
          stack: 'total',
          data: learnCounts,
          itemStyle: { color: '#2563eb', borderRadius: [0, 0, 0, 0] }
        },
        {
          name: '收藏数',
          type: 'bar',
          stack: 'total',
          data: collectCounts,
          itemStyle: { color: '#f59e0b', borderRadius: [0, 4, 4, 0] }
        }
      ]
    })
  } catch (e) {
    console.error('加载热门课程失败', e)
  }
}

// 加载统计数据
const loadStats = async () => {
  try {
    const res = await getStats()
    stats.value = res.data
  } catch (e) {
    console.error('加载统计数据失败', e)
  }
}

// 监听窗口大小变化
const handleResize = () => {
  chartInstances.forEach(chart => chart.resize())
}

onMounted(async () => {
  await loadStats()
  await initCharts()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  chartInstances.forEach(chart => chart.dispose())
})
</script>

<style lang="scss" scoped>
.dashboard-page {
  .stats-row {
    display: grid;
    grid-template-columns: repeat(5, 1fr);
    gap: 16px;
    margin-bottom: 20px;
    
    .stat-card {
      display: flex;
      align-items: center;
      padding: 20px;
      border-radius: 12px;
      color: #fff;
      position: relative;
      overflow: hidden;
      transition: transform 0.2s, box-shadow 0.2s;
      
      &:hover {
        transform: translateY(-2px);
        box-shadow: 0 8px 25px rgba(0, 0, 0, 0.15);
      }
      
      .stat-icon {
        width: 56px;
        height: 56px;
        background: rgba(255, 255, 255, 0.2);
        border-radius: 12px;
        display: flex;
        align-items: center;
        justify-content: center;
        margin-right: 16px;
      }
      
      .stat-info {
        flex: 1;
        
        .stat-value {
          font-size: 28px;
          font-weight: 700;
          line-height: 1.2;
        }
        
        .stat-label {
          font-size: 13px;
          opacity: 0.9;
          margin-top: 4px;
        }
      }
      
      .stat-extra {
        position: absolute;
        top: 12px;
        right: 12px;
        font-size: 11px;
        background: rgba(255, 255, 255, 0.2);
        padding: 3px 8px;
        border-radius: 10px;
      }
    }
  }
  
  .chart-row {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 16px;
    margin-bottom: 20px;
    
    &.three-cols {
      grid-template-columns: repeat(3, 1fr);
    }
    
    .chart-card {
      background: #fff;
      border-radius: 12px;
      padding: 20px;
      box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
      
      .chart-header {
        display: flex;
        align-items: center;
        justify-content: space-between;
        margin-bottom: 16px;
        padding-bottom: 12px;
        border-bottom: 1px solid #f1f5f9;
        
        h3 {
          font-size: 15px;
          font-weight: 600;
          color: #1e293b;
          margin: 0;
        }
      }
      
      .chart-container {
        height: 280px;
      }
    }
  }
  
  .info-row {
    display: grid;
    grid-template-columns: 1fr 2fr;
    gap: 16px;
    
    .info-card {
      background: #fff;
      border-radius: 12px;
      padding: 20px;
      box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
      
      .card-header {
        margin-bottom: 16px;
        padding-bottom: 12px;
        border-bottom: 1px solid #f1f5f9;
        
        h3 {
          font-size: 15px;
          font-weight: 600;
          color: #1e293b;
          margin: 0;
        }
      }
      
      .quick-actions {
        display: flex;
        flex-wrap: wrap;
        gap: 12px;
        
        .el-button {
          display: flex;
          align-items: center;
          gap: 6px;
        }
      }
    }
  }
}

@media (max-width: 1400px) {
  .dashboard-page {
    .stats-row {
      grid-template-columns: repeat(3, 1fr);
    }
    
    .chart-row.three-cols {
      grid-template-columns: repeat(2, 1fr);
    }
  }
}

@media (max-width: 1024px) {
  .dashboard-page {
    .stats-row {
      grid-template-columns: repeat(2, 1fr);
    }
    
    .chart-row,
    .chart-row.three-cols {
      grid-template-columns: 1fr;
    }
    
    .info-row {
      grid-template-columns: 1fr;
    }
  }
}
</style>
