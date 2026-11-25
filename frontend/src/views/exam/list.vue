<template>
  <div class="exam-list-page">
    <div class="page-container">
      <h2>在线测试</h2>
      
      <div class="exam-grid" v-loading="loading">
        <div v-for="exam in exams" :key="exam.id" class="exam-card">
          <div class="exam-header">
            <el-tag :type="statusType(exam.status)">{{ statusText(exam.status) }}</el-tag>
            <el-tag>{{ examTypeText(exam.examType) }}</el-tag>
          </div>
          <h3 class="exam-title">{{ exam.title }}</h3>
          <p class="exam-desc">{{ exam.description }}</p>
          <div class="exam-info">
            <span><el-icon><Document /></el-icon>{{ exam.questionCount || 0 }}题</span>
            <span><el-icon><Clock /></el-icon>{{ exam.duration }}分钟</span>
            <span><el-icon><Trophy /></el-icon>{{ exam.totalScore }}分</span>
          </div>
          <div class="exam-footer">
            <span v-if="exam.startTime" class="time-range">
              {{ exam.startTime }} ~ {{ exam.endTime }}
            </span>
            <el-button type="primary" size="small" @click="takeExam(exam)" :disabled="exam.status !== 1">
              {{ exam.examType === 4 ? '去完成' : '参加考试' }}
            </el-button>
          </div>
        </div>
      </div>
      
      <el-empty v-if="!loading && exams.length === 0" description="暂无在线测试" />
      
      <div class="pagination-container" v-if="total > 0">
        <el-pagination v-model:current-page="pageNum" :total="total" :page-size="12"
                       layout="prev, pager, next" @current-change="loadExams" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getExamList, startExam } from '@/api/exam'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()

const loading = ref(false)
const exams = ref([])
const total = ref(0)
const pageNum = ref(1)

const statusText = (status) => ({ 0: '未发布', 1: '进行中', 2: '已结束' }[status] || '未知')
const statusType = (status) => ({ 0: 'info', 1: 'success', 2: 'danger' }[status] || 'info')
const examTypeText = (type) => ({ 1: '章节测试', 2: '期末考试', 3: '模拟考试', 4: '课后作业' }[type] || '测试')

const loadExams = async () => {
  loading.value = true
  try {
    const res = await getExamList({ pageNum: pageNum.value, pageSize: 12, status: 1 })
    const list = res.data.list || []
    exams.value = list.filter(item => item.examType !== 4)
    total.value = exams.value.length
  } finally {
    loading.value = false
  }
}

const takeExam = async (exam) => {
  try {
    await ElMessageBox.confirm(
      `确定要参加考试【${exam.title}】吗？\n考试时长：${exam.duration}分钟\n满分：${exam.totalScore}分`,
      exam.examType === 4 ? `开始完成作业` : '开始考试',
      { confirmButtonText: '开始', cancelButtonText: '取消', type: 'info' }
    )
    const res = await startExam(exam.id)
    router.push({ path: `/exam/${exam.id}`, query: { recordId: res.data.id } })
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error(e.message || '开始考试失败')
    }
  }
}

onMounted(() => {
  loadExams()
})
</script>

<style lang="scss" scoped>
.exam-list-page {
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

.exam-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
  
  .exam-card {
    background: #fff;
    padding: 20px;
    border-radius: 8px;
    
    .exam-header {
      display: flex;
      gap: 8px;
      margin-bottom: 12px;
    }
    
    .exam-title {
      font-size: 17px;
      font-weight: 600;
      color: #1f2937;
      margin-bottom: 8px;
    }
    
    .exam-desc {
      font-size: 13px;
      color: #6b7280;
      margin-bottom: 12px;
      display: -webkit-box;
      -webkit-line-clamp: 2;
      -webkit-box-orient: vertical;
      overflow: hidden;
    }
    
    .exam-info {
      display: flex;
      gap: 16px;
      font-size: 13px;
      color: #6b7280;
      margin-bottom: 16px;
      
      span {
        display: flex;
        align-items: center;
        gap: 4px;
      }
    }
    
    .exam-footer {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding-top: 12px;
      border-top: 1px solid #f1f5f9;
      
      .time-range {
        font-size: 12px;
        color: #9ca3af;
      }
    }
  }
}

@media (max-width: 1024px) {
  .exam-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .exam-grid {
    grid-template-columns: 1fr;
  }
}
</style>








