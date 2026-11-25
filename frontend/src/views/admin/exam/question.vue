<template>
  <div class="question-manage-page">
    <div class="search-form">
      <el-form :inline="true" :model="query">
        <el-form-item label="题目类型">
          <el-select v-model="query.questionType" placeholder="全部" clearable style="width: 140px">
            <el-option label="单选题" :value="1" />
            <el-option label="多选题" :value="2" />
            <el-option label="判断题" :value="3" />
            <el-option label="填空题" :value="4" />
            <el-option label="简答题" :value="5" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadQuestions">查询</el-button>
        </el-form-item>
      </el-form>
    </div>
    
    <div class="table-container">
      <div class="table-header">
        <el-button type="primary" @click="handleAdd"><el-icon><Plus /></el-icon>新增</el-button>
      </div>
      
      <el-table :data="questions" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="title" label="题目" min-width="300" show-overflow-tooltip />
        <el-table-column label="类型" width="100">
          <template #default="{ row }">
            <el-tag>{{ typeText(row.questionType) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="score" label="分值" width="80" />
        <el-table-column label="难度" width="80">
          <template #default="{ row }">{{ diffText(row.difficulty) }}</template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="170" />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <div class="pagination-container">
        <el-pagination v-model:current-page="query.pageNum" v-model:page-size="query.pageSize"
                       :total="total" layout="total, sizes, prev, pager, next" @change="loadQuestions" />
      </div>
    </div>
    
    <el-dialog v-model="dialogVisible" :title="editId ? '编辑试题' : '新增试题'" width="700px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="80px">
        <el-form-item label="题目类型" prop="questionType">
          <el-select v-model="form.questionType" style="width: 100%">
            <el-option label="单选题" :value="1" />
            <el-option label="多选题" :value="2" />
            <el-option label="判断题" :value="3" />
            <el-option label="填空题" :value="4" />
            <el-option label="简答题" :value="5" />
          </el-select>
        </el-form-item>
        <el-form-item label="题目内容" prop="title">
          <el-input v-model="form.title" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="选项" v-if="[1,2,3].includes(form.questionType)">
          <div v-for="(opt, key) in form.optionsObj" :key="key" style="margin-bottom: 8px;">
            <el-input v-model="form.optionsObj[key]" :placeholder="`选项${key}`">
              <template #prepend>{{ key }}</template>
            </el-input>
          </div>
        </el-form-item>
        <el-form-item label="正确答案" prop="answer">
          <el-input v-model="form.answer" placeholder="单选填A/B/C/D，多选填A,B,C" />
        </el-form-item>
        <el-form-item label="答案解析">
          <el-input v-model="form.analysis" type="textarea" :rows="2" />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="分值" prop="score">
              <el-input-number v-model="form.score" :min="1" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="难度">
              <el-select v-model="form.difficulty" style="width: 100%">
                <el-option label="简单" :value="1" />
                <el-option label="中等" :value="2" />
                <el-option label="困难" :value="3" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm" :loading="submitting">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getQuestionList, addQuestion, updateQuestion, deleteQuestion } from '@/api/exam'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const submitting = ref(false)
const dialogVisible = ref(false)
const editId = ref(null)
const questions = ref([])
const total = ref(0)
const formRef = ref()
const query = reactive({ pageNum: 1, pageSize: 10, questionType: null })

const form = reactive({
  questionType: 1, title: '', optionsObj: { A: '', B: '', C: '', D: '' }, answer: '', analysis: '', score: 1, difficulty: 1
})

const rules = {
  questionType: [{ required: true, message: '请选择类型', trigger: 'change' }],
  title: [{ required: true, message: '请输入题目', trigger: 'blur' }],
  answer: [{ required: true, message: '请输入答案', trigger: 'blur' }]
}

const typeText = (t) => ({ 1: '单选', 2: '多选', 3: '判断', 4: '填空', 5: '简答' }[t] || '')
const diffText = (d) => ({ 1: '简单', 2: '中等', 3: '困难' }[d] || '')

const loadQuestions = async () => {
  loading.value = true
  try {
    const res = await getQuestionList(query)
    questions.value = res.data.list || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

const handleAdd = () => {
  editId.value = null
  Object.assign(form, { questionType: 1, title: '', optionsObj: { A: '', B: '', C: '', D: '' }, answer: '', analysis: '', score: 1, difficulty: 1 })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  editId.value = row.id
  let optionsObj = { A: '', B: '', C: '', D: '' }
  try { optionsObj = JSON.parse(row.options) } catch {}
  Object.assign(form, { ...row, optionsObj })
  dialogVisible.value = true
}

const submitForm = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    const data = { ...form, options: JSON.stringify(form.optionsObj) }
    delete data.optionsObj
    if (editId.value) {
      await updateQuestion({ ...data, id: editId.value })
      ElMessage.success('修改成功')
    } else {
      await addQuestion(data)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    loadQuestions()
  } finally {
    submitting.value = false
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该试题吗？', '提示', { type: 'warning' })
    await deleteQuestion(row.id)
    ElMessage.success('删除成功')
    loadQuestions()
  } catch {}
}

onMounted(() => loadQuestions())
</script>

<style lang="scss" scoped>
.search-form { background: #fff; padding: 20px 20px 0; border-radius: 8px; margin-bottom: 16px; }
.table-container { background: #fff; padding: 20px; border-radius: 8px; .table-header { margin-bottom: 16px; }}
</style>








