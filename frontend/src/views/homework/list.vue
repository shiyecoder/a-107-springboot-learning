<template>
  <div class="homework-list-page">
    <div class="page-container">
      <h2>课后作业</h2>

      <div class="homework-grid" v-loading="loading">
        <div v-for="homework in homeworks" :key="homework.id" class="homework-card">
          <div class="homework-header">
            <el-tag type="warning">课后作业</el-tag>
            <el-tag :type="statusType(homework.status)">{{ statusText(homework.status) }}</el-tag>
          </div>
          <h3 class="homework-title">{{ homework.title }}</h3>
          <p class="homework-desc">{{ homework.description }}</p>
          <div class="homework-info">
            <span><el-icon><Reading /></el-icon>{{ homework.courseName || '未关联课程' }}</span>
            <span><el-icon><Document /></el-icon>{{ homework.questionCount || 0 }}题</span>
            <span><el-icon><Clock /></el-icon>{{ homework.duration }}分钟</span>
            <span><el-icon><Calendar /></el-icon>{{ homework.endTime || '未设置截止时间' }}</span>
          </div>
          <div class="homework-footer">
            <div class="score-block">
              <span class="score-text">满分 {{ homework.totalScore }} 分，达标 {{ homework.passScore }} 分</span>
              <span class="deadline-text" :class="deadlineClass(homework)">{{ deadlineText(homework) }}</span>
            </div>
            <el-button :type="isOverdue(homework) ? 'info' : 'warning'" size="small" @click="startHomework(homework)" :disabled="homework.status !== 1 || isOverdue(homework)">
              {{ isOverdue(homework) ? '已逾期' : '去完成' }}
            </el-button>
          </div>
        </div>
      </div>

      <el-empty v-if="!loading && homeworks.length === 0" description="暂无课后作业" />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getExamList, startExam } from '@/api/exam'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Calendar } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const homeworks = ref([])

const statusText = (status) => ({ 0: '未发布', 1: '进行中', 2: '已结束' }[status] || '未知')
const statusType = (status) => ({ 0: 'info', 1: 'success', 2: 'danger' }[status] || 'info')

const isOverdue = (homework) => {
  if (!homework?.endTime) return false
  return new Date(homework.endTime).getTime() < Date.now()
}

const deadlineText = (homework) => {
  if (!homework?.endTime) return '未设置截止时间'
  const diff = new Date(homework.endTime).getTime() - Date.now()
  if (diff <= 0) return '已逾期'
  const hours = Math.floor(diff / (1000 * 60 * 60))
  const days = Math.floor(hours / 24)
  if (days > 0) return `剩余 ${days} 天`
  return `剩余 ${Math.max(hours, 1)} 小时`
}

const deadlineClass = (homework) => {
  if (isOverdue(homework)) return 'overdue'
  if (!homework?.endTime) return ''
  return new Date(homework.endTime).getTime() - Date.now() < 1000 * 60 * 60 * 24 ? 'urgent' : ''
}

const loadHomeworks = async () => {
  loading.value = true
  try {
    const res = await getExamList({ pageNum: 1, pageSize: 100, status: 1, examType: 4, courseId: route.query.courseId })
    homeworks.value = res.data.list || []
  } finally {
    loading.value = false
  }
}

const startHomework = async (homework) => {
  try {
    await ElMessageBox.confirm(
      `确定开始完成作业【${homework.title}】吗？\n作业时长：${homework.duration}分钟\n满分：${homework.totalScore}分`,
      '开始作业',
      { confirmButtonText: '开始', cancelButtonText: '取消', type: 'info' }
    )
    const res = await startExam(homework.id)
    router.push({ path: `/exam/${homework.id}`, query: { recordId: res.data.id } })
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error(e.message || '开始作业失败')
    }
  }
}

onMounted(() => {
  loadHomeworks()
})
</script>

<style lang="scss" scoped>
.homework-list-page {
  background: var(--bg-color);
  min-height: calc(100vh - 124px);
}

.page-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 24px 20px;

  h2 {
    font-size: 22px;
    color: #1f2937;
    margin-bottom: 24px;
  }
}

.homework-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;

  .homework-card {
    background: #fff;
    padding: 20px;
    border-radius: 8px;

    .homework-header {
      display: flex;
      justify-content: space-between;
      gap: 8px;
      margin-bottom: 12px;
    }

    .homework-title {
      font-size: 17px;
      font-weight: 600;
      color: #1f2937;
      margin-bottom: 8px;
    }

    .homework-desc {
      font-size: 13px;
      color: #6b7280;
      margin-bottom: 12px;
      display: -webkit-box;
      -webkit-line-clamp: 2;
      -webkit-box-orient: vertical;
      overflow: hidden;
    }

    .homework-info {
      display: flex;
      flex-direction: column;
      gap: 10px;
      font-size: 13px;
      color: #6b7280;
      margin-bottom: 16px;

      span {
        display: flex;
        align-items: center;
        gap: 6px;
      }
    }

    .homework-footer {
      display: flex;
      justify-content: space-between;
      align-items: center;
      gap: 12px;
      padding-top: 12px;
      border-top: 1px solid #f1f5f9;

      .score-block {
        display: flex;
        flex-direction: column;
        gap: 6px;

        .score-text {
          font-size: 12px;
          color: #9ca3af;
        }

        .deadline-text {
          font-size: 12px;
          color: #6b7280;

          &.urgent {
            color: #d97706;
          }

          &.overdue {
            color: #dc2626;
          }
        }
      }
    }
  }
}

@media (max-width: 1024px) {
  .homework-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .homework-grid {
    grid-template-columns: 1fr;
  }
}
</style>