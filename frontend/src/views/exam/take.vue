<template>
  <div class="take-exam-page" v-loading="loading">
    <template v-if="exam">
      <div class="exam-header">
        <h2>{{ exam.title }}</h2>
        <div class="timer" :class="{ warning: remainTime < 300 }">
          <el-icon><Clock /></el-icon>
          剩余时间：{{ formatTime(remainTime) }}
        </div>
      </div>
      
      <div class="exam-content">
        <div class="question-list">
          <div v-for="(q, index) in exam.questions" :key="q.id" :id="`q-${index}`" class="question-item">
            <div class="question-header">
              <span class="question-num">{{ index + 1 }}.</span>
              <el-tag size="small">{{ questionTypeText(q.questionType) }}</el-tag>
              <span class="question-score">({{ q.score }}分)</span>
            </div>
            <div class="question-title">{{ q.title }}</div>
            
            <!-- 单选 -->
            <el-radio-group v-if="q.questionType === 1" 
                            v-model="answers[q.id]" class="option-group">
              <el-radio v-for="(opt, i) in parseOptions(q.options)" :key="i" :label="opt.key">
                {{ opt.value }}
              </el-radio>
            </el-radio-group>
            
            <!-- 多选 -->
            <el-checkbox-group v-else-if="q.questionType === 2" v-model="answers[q.id]" class="option-group">
              <el-checkbox v-for="(opt, i) in parseOptions(q.options)" :key="i" :label="opt.key">
                {{ opt.value }}
              </el-checkbox>
            </el-checkbox-group>
            
            <!-- 判断 -->
            <el-radio-group v-else-if="q.questionType === 3" 
                            v-model="answers[q.id]" class="option-group judge-options">
              <el-radio v-for="(opt, i) in parseOptions(q.options)" :key="i" :label="opt.key">
                {{ opt.value }}
              </el-radio>
            </el-radio-group>
            
            <!-- 填空/简答 -->
            <el-input v-else v-model="answers[q.id]" :type="q.questionType === 5 ? 'textarea' : 'text'"
                      :rows="4" placeholder="请输入答案" />
          </div>
        </div>
        
        <!-- 答题卡 -->
        <div class="answer-sheet">
          <h4>答题卡</h4>
          <div class="sheet-grid">
            <div v-for="(q, index) in exam.questions" :key="q.id" 
                 :class="['sheet-item', { answered: isAnswered(q.id) }]"
                 @click="scrollToQuestion(index)">
              {{ index + 1 }}
            </div>
          </div>
          <div class="sheet-footer">
            <p>已答：{{ answeredCount }} / {{ exam.questions?.length || 0 }}</p>
            <el-button type="primary" @click="submitExam" :loading="submitLoading">{{ submitButtonText }}</el-button>
          </div>
        </div>
      </div>
    </template>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getExamDetail, submitExam as submitApi } from '@/api/exam'
import { ElMessage, ElMessageBox } from 'element-plus'

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const submitLoading = ref(false)
const exam = ref(null)
const answers = reactive({})
const remainTime = ref(0)
let timer = null

const questionTypeText = (type) => ({ 1: '单选', 2: '多选', 3: '判断', 4: '填空', 5: '简答' }[type] || '')
const submitButtonText = computed(() => exam.value?.examType === 4 ? '提交作业' : '提交试卷')
const examModeText = computed(() => exam.value?.examType === 4 ? '作业' : '考试')

const parseOptions = (options) => {
  try {
    const obj = JSON.parse(options)
    return Object.entries(obj).map(([key, value]) => ({ key, value }))
  } catch {
    return []
  }
}

const isAnswered = (qId) => {
  const a = answers[qId]
  return a !== undefined && a !== null && a !== '' && (Array.isArray(a) ? a.length > 0 : true)
}

const answeredCount = computed(() => {
  return (exam.value?.questions || []).filter(q => isAnswered(q.id)).length
})

const formatTime = (seconds) => {
  const m = Math.floor(seconds / 60)
  const s = seconds % 60
  return `${m.toString().padStart(2, '0')}:${s.toString().padStart(2, '0')}`
}

const scrollToQuestion = (index) => {
  document.getElementById(`q-${index}`)?.scrollIntoView({ behavior: 'smooth' })
}

const loadExam = async () => {
  loading.value = true
  try {
    const res = await getExamDetail(route.params.id)
    exam.value = res.data
    remainTime.value = (exam.value.duration || 60) * 60
    
    // 初始化答案
    exam.value.questions?.forEach(q => {
      answers[q.id] = q.questionType === 2 ? [] : ''
    })
    
    startTimer()
  } finally {
    loading.value = false
  }
}

const startTimer = () => {
  timer = setInterval(() => {
    remainTime.value--
    if (remainTime.value <= 0) {
      clearInterval(timer)
      submitExam(true)
    }
  }, 1000)
}

const submitExam = async (auto = false) => {
  if (!auto) {
    try {
      await ElMessageBox.confirm('确定要提交试卷吗？', '提示', { type: 'warning' })
    } catch {
      return
    }
  }
  
  submitLoading.value = true
  try {
    const userAnswers = {}
    for (const [key, value] of Object.entries(answers)) {
      userAnswers[key] = Array.isArray(value) ? value.join(',') : value
    }
    
    const res = await submitApi({
      recordId: route.query.recordId,
      userAnswers: JSON.stringify(userAnswers)
    })
    
    clearInterval(timer)
    
    ElMessageBox.alert(
      `${examModeText.value}结束！\n得分：${res.data.score}分\n${res.data.isPass ? '已达标' : '未达标'}`,
      `${examModeText.value}结果`,
      { confirmButtonText: '确定' }
    ).then(() => {
      router.push('/my/exam')
    })
  } finally {
    submitLoading.value = false
  }
}

onMounted(() => {
  loadExam()
})

onUnmounted(() => {
  if (timer) clearInterval(timer)
})
</script>

<style lang="scss" scoped>
.take-exam-page {
  background: var(--bg-color);
  min-height: 100vh;
}

.exam-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 24px;
  background: #fff;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
  position: sticky;
  top: 0;
  z-index: 10;
  
  h2 {
    font-size: 18px;
    color: #1f2937;
  }
  
  .timer {
    display: flex;
    align-items: center;
    gap: 6px;
    font-size: 16px;
    font-weight: 600;
    color: var(--primary-color);
    
    &.warning {
      color: var(--danger-color);
    }
  }
}

.exam-content {
  display: flex;
  max-width: 1200px;
  margin: 0 auto;
  padding: 24px 20px;
  gap: 24px;
}

.question-list {
  flex: 1;
  
  .question-item {
    background: #fff;
    padding: 20px;
    border-radius: 8px;
    margin-bottom: 16px;
    
    .question-header {
      display: flex;
      align-items: center;
      gap: 8px;
      margin-bottom: 12px;
      
      .question-num {
        font-weight: 600;
        color: #1f2937;
      }
      
      .question-score {
        color: #6b7280;
        font-size: 13px;
      }
    }
    
    .question-title {
      font-size: 15px;
      color: #1f2937;
      margin-bottom: 16px;
      line-height: 1.6;
    }
    
    .option-group {
      display: flex;
      flex-direction: column;
      gap: 12px;
      padding-left: 4px;
      
      :deep(.el-radio),
      :deep(.el-checkbox) {
        display: flex;
        align-items: flex-start;
        height: auto;
        line-height: 1.5;
        
        .el-radio__label,
        .el-checkbox__label {
          white-space: normal;
          word-break: break-word;
        }
      }
    }
    
    .judge-options {
      flex-direction: row;
      gap: 24px;
    }
  }
}

.answer-sheet {
  width: 240px;
  background: #fff;
  padding: 20px;
  border-radius: 8px;
  position: sticky;
  top: 80px;
  height: fit-content;
  
  h4 {
    font-size: 16px;
    color: #1f2937;
    margin-bottom: 16px;
  }
  
  .sheet-grid {
    display: grid;
    grid-template-columns: repeat(5, 1fr);
    gap: 8px;
    margin-bottom: 20px;
    
    .sheet-item {
      width: 36px;
      height: 36px;
      display: flex;
      align-items: center;
      justify-content: center;
      border: 1px solid #e5e7eb;
      border-radius: 4px;
      font-size: 13px;
      cursor: pointer;
      transition: all 0.2s;
      
      &:hover {
        border-color: var(--primary-color);
      }
      
      &.answered {
        background: var(--primary-color);
        color: #fff;
        border-color: var(--primary-color);
      }
    }
  }
  
  .sheet-footer {
    text-align: center;
    
    p {
      font-size: 13px;
      color: #6b7280;
      margin-bottom: 12px;
    }
    
    .el-button {
      width: 100%;
    }
  }
}
</style>




