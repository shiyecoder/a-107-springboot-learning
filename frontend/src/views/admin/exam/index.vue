<template>
  <div class="exam-manage-page">
    <div class="table-container">
      <div class="table-header">
        <div class="header-filters">
          <el-input v-model="query.title" placeholder="搜索名称" clearable style="width: 220px" @keyup.enter="loadExams" />
          <el-select v-model="query.courseId" placeholder="所属课程" clearable style="width: 180px" @change="loadExams">
            <el-option v-for="item in courseOptions" :key="item.id" :label="item.title" :value="item.id" />
          </el-select>
          <el-select v-model="query.examType" placeholder="类型" clearable style="width: 140px" @change="loadExams">
            <el-option label="章节测试" :value="1" />
            <el-option label="期末考试" :value="2" />
            <el-option label="模拟考试" :value="3" />
            <el-option label="课后作业" :value="4" />
          </el-select>
          <el-select v-model="query.status" placeholder="状态" clearable style="width: 140px" @change="loadExams">
            <el-option label="未发布" :value="0" />
            <el-option label="已发布" :value="1" />
            <el-option label="已结束" :value="2" />
          </el-select>
          <el-select v-model="query.overdueOnly" placeholder="截止状态" clearable style="width: 140px" @change="loadExams">
            <el-option label="仅已过期" :value="1" />
          </el-select>
          <el-select v-model="query.deadlineOrder" placeholder="截止排序" clearable style="width: 150px" @change="loadExams">
            <el-option label="截止时间升序" value="asc" />
            <el-option label="截止时间降序" value="desc" />
          </el-select>
          <el-button @click="resetFilters">重置</el-button>
        </div>
        <el-button type="primary" @click="handleAdd"><el-icon><Plus /></el-icon>新增</el-button>
        <el-button type="warning" plain :disabled="!selectedRows.length" @click="handleBatchEnd">批量结束</el-button>
      </div>
      
      <el-table :data="exams" v-loading="loading" stripe @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="50" />
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="title" label="考试名称" min-width="200" />
        <el-table-column prop="courseName" label="所属课程" width="150" />
        <el-table-column label="类型" width="110">
          <template #default="{ row }">
            <el-tag :type="row.examType === 4 ? 'warning' : 'primary'">
              {{ examTypeText(row.examType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="questionCount" label="题目数" width="80" />
        <el-table-column prop="totalScore" label="总分" width="80" />
        <el-table-column prop="duration" label="时长(分)" width="90" />
        <el-table-column label="截止时间" width="180">
          <template #default="{ row }">
            <div class="deadline-cell">
              <span>{{ row.endTime || '--' }}</span>
              <el-tag v-if="row.endTime" size="small" :type="deadlineType(row)">
                {{ deadlineText(row) }}
              </el-tag>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="{ 0: 'info', 1: 'success', 2: 'danger' }[row.status]">
              {{ { 0: '未发布', 1: '已发布', 2: '已结束' }[row.status] }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="success" link v-if="row.status === 0" @click="handlePublish(row)">发布</el-button>
            <el-button type="warning" link v-if="row.status === 1" @click="handleEnd(row)">结束</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <div class="pagination-container">
        <el-pagination v-model:current-page="query.pageNum" v-model:page-size="query.pageSize"
                       :total="total" layout="total, prev, pager, next" @change="loadExams" />
      </div>
    </div>
    
    <el-dialog v-model="dialogVisible" :title="editId ? '编辑考试/作业' : '新增考试/作业'" width="600px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="所属课程" prop="courseId">
          <el-select v-model="form.courseId" placeholder="请选择课程" style="width: 100%">
            <el-option v-for="item in courseOptions" :key="item.id" :label="item.title" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="类型" prop="examType">
          <el-radio-group v-model="form.examType">
            <el-radio :label="1">章节测试</el-radio>
            <el-radio :label="2">期末考试</el-radio>
            <el-radio :label="3">模拟考试</el-radio>
            <el-radio :label="4">课后作业</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="考试名称" prop="title">
          <el-input v-model="form.title" />
        </el-form-item>
        <el-form-item label="考试说明">
          <el-input v-model="form.description" type="textarea" :rows="3" />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="总分" prop="totalScore">
              <el-input-number v-model="form.totalScore" :min="1" style="width: 100%;" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="及格分" prop="passScore">
              <el-input-number v-model="form.passScore" :min="1" style="width: 100%;" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="考试时长" prop="duration">
          <el-input-number v-model="form.duration" :min="1" />
          <span style="margin-left: 8px;">分钟</span>
        </el-form-item>
        <el-form-item label="开始时间">
          <el-date-picker
            v-model="form.startTime"
            type="datetime"
            value-format="YYYY-MM-DD HH:mm:ss"
            placeholder="请选择开始时间"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="截止时间">
          <el-date-picker
            v-model="form.endTime"
            type="datetime"
            value-format="YYYY-MM-DD HH:mm:ss"
            placeholder="请选择截止时间"
            style="width: 100%"
          />
        </el-form-item>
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
import { getExamList, addExam, updateExam, deleteExam, publishExam, endExam } from '@/api/exam'
import { getCourseList } from '@/api/course'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const submitting = ref(false)
const dialogVisible = ref(false)
const editId = ref(null)
const exams = ref([])
const courseOptions = ref([])
const selectedRows = ref([])
const total = ref(0)
const formRef = ref()
const query = reactive({ pageNum: 1, pageSize: 10, title: '', courseId: null, examType: null, status: null, overdueOnly: null, deadlineOrder: '' })

const form = reactive({ courseId: null, examType: 1, title: '', description: '', totalScore: 100, passScore: 60, duration: 60, startTime: '', endTime: '' })
const rules = {
  courseId: [{ required: true, message: '请选择所属课程', trigger: 'change' }],
  examType: [{ required: true, message: '请选择类型', trigger: 'change' }],
  title: [{ required: true, message: '请输入考试名称', trigger: 'blur' }],
  totalScore: [{ required: true, message: '请输入总分', trigger: 'blur' }],
  duration: [{ required: true, message: '请输入考试时长', trigger: 'blur' }],
  endTime: [{ required: true, message: '请选择截止时间', trigger: 'change' }]
}

const examTypeText = (type) => ({ 1: '章节测试', 2: '期末考试', 3: '模拟考试', 4: '课后作业' }[type] || '测试')

const deadlineDiff = (row) => {
  if (!row?.endTime) return null
  return new Date(row.endTime).getTime() - Date.now()
}

const deadlineType = (row) => {
  const diff = deadlineDiff(row)
  if (diff === null) return 'info'
  if (row.status === 2 || diff <= 0) return 'danger'
  if (diff < 1000 * 60 * 60 * 24) return 'warning'
  return 'success'
}

const deadlineText = (row) => {
  const diff = deadlineDiff(row)
  if (diff === null) return '未设置'
  if (row.status === 2) return '已结束'
  if (diff <= 0) return '已过期'
  if (diff < 1000 * 60 * 60 * 24) return '临近截止'
  return '正常'
}

const loadExams = async () => {
  loading.value = true
  try {
    const res = await getExamList(query)
    exams.value = res.data.list || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

const resetFilters = () => {
  Object.assign(query, { pageNum: 1, pageSize: 10, title: '', courseId: null, examType: null, status: null, overdueOnly: null, deadlineOrder: '' })
  loadExams()
}

const handleSelectionChange = (rows) => {
  selectedRows.value = rows.filter(item => item.status === 1)
}

const loadCourses = async () => {
  const res = await getCourseList({ pageNum: 1, pageSize: 1000 })
  courseOptions.value = res.data.list || []
}

const handleAdd = () => {
  editId.value = null
  Object.assign(form, { courseId: null, examType: 1, title: '', description: '', totalScore: 100, passScore: 60, duration: 60, startTime: '', endTime: '' })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  editId.value = row.id
  Object.assign(form, {
    courseId: row.courseId,
    examType: row.examType || 1,
    title: row.title,
    description: row.description,
    totalScore: row.totalScore,
    passScore: row.passScore,
    duration: row.duration,
    startTime: row.startTime || '',
    endTime: row.endTime || ''
  })
  dialogVisible.value = true
}

const submitForm = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    if (editId.value) {
      await updateExam({ ...form, id: editId.value })
      ElMessage.success('修改成功')
    } else {
      await addExam(form)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    loadExams()
  } finally {
    submitting.value = false
  }
}

const handlePublish = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要发布考试【${row.title}】吗？`, '提示')
    await publishExam(row.id)
    ElMessage.success('发布成功')
    loadExams()
  } catch {}
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该考试吗？', '提示', { type: 'warning' })
    await deleteExam(row.id)
    ElMessage.success('删除成功')
    loadExams()
  } catch {}
}

const handleEnd = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要结束【${row.title}】吗？`, '提示', { type: 'warning' })
    await endExam(row.id)
    ElMessage.success('结束成功')
    loadExams()
  } catch {}
}

const handleBatchEnd = async () => {
  if (!selectedRows.value.length) return
  try {
    await ElMessageBox.confirm(`确定要结束选中的 ${selectedRows.value.length} 项吗？`, '提示', { type: 'warning' })
    await Promise.all(selectedRows.value.map(item => endExam(item.id)))
    ElMessage.success('批量结束成功')
    selectedRows.value = []
    loadExams()
  } catch {}
}

onMounted(() => loadExams())
onMounted(() => loadCourses())
</script>

<style lang="scss" scoped>
.table-container {
  background: #fff;
  padding: 20px;
  border-radius: 8px;

  .table-header {
    margin-bottom: 16px;
    display: flex;
    align-items: center;
    gap: 12px;
    flex-wrap: wrap;

    .header-filters {
      display: flex;
      gap: 12px;
      flex-wrap: wrap;
      flex: 1;
    }
  }

  .deadline-cell {
    display: flex;
    flex-direction: column;
    gap: 4px;
  }
}
</style>








