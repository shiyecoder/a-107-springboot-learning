<template>
  <div class="my-exam-page">
    <div class="page-container">
      <h2>测试记录</h2>

      <div class="filter-bar">
        <el-input v-model="query.keyword" placeholder="搜索测试名或课程名" clearable style="width: 240px" @keyup.enter="loadRecords(1)" />
        <el-select v-model="query.status" placeholder="测试状态" clearable style="width: 140px">
          <el-option label="答题中" :value="0" />
          <el-option label="已提交" :value="1" />
          <el-option label="已批改" :value="2" />
        </el-select>
        <el-date-picker
          v-model="query.dateRange"
          type="daterange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          value-format="YYYY-MM-DD"
        />
        <el-button type="primary" @click="loadRecords(1)">筛选</el-button>
        <el-button @click="resetFilters">重置</el-button>
      </div>
      
      <el-table :data="records" v-loading="loading" stripe>
        <el-table-column prop="examTitle" label="考试名称" min-width="200" />
        <el-table-column prop="courseName" label="所属课程" min-width="160" />
        <el-table-column prop="score" label="得分" width="100">
          <template #default="{ row }">
            <span :style="{ color: row.isPass ? '#198754' : '#dc3545' }">{{ row.score }}</span>
          </template>
        </el-table-column>
        <el-table-column label="是否通过" width="100">
          <template #default="{ row }">
            <el-tag :type="row.isPass ? 'success' : 'danger'">{{ row.isPass ? '通过' : '未通过' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="submitTime" label="提交时间" width="180" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)">{{ statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
      </el-table>
      
      <div class="pagination-container" v-if="total > 0">
        <el-pagination v-model:current-page="pageNum" :total="total" :page-size="10"
                       layout="prev, pager, next" @current-change="loadRecords" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getExamRecords } from '@/api/exam'

const loading = ref(false)
const records = ref([])
const total = ref(0)
const pageNum = ref(1)
const query = reactive({
  keyword: '',
  status: null,
  dateRange: []
})

const statusText = (status) => ({ 0: '答题中', 1: '已提交', 2: '已批改' }[status] || '未知')
const statusType = (status) => ({ 0: 'warning', 1: 'info', 2: 'success' }[status] || 'info')

const loadRecords = async (page = pageNum.value) => {
  pageNum.value = page
  loading.value = true
  try {
    const res = await getExamRecords({
      pageNum: pageNum.value,
      pageSize: 10,
      excludeExamType: 4,
      status: query.status,
      keyword: query.keyword,
      beginSubmitTime: query.dateRange?.[0],
      endSubmitTime: query.dateRange?.[1]
    })
    records.value = res.data.list || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

const resetFilters = () => {
  query.keyword = ''
  query.status = null
  query.dateRange = []
  loadRecords(1)
}

onMounted(() => loadRecords())
</script>

<style lang="scss" scoped>
.my-exam-page {
  background: var(--bg-color);
  min-height: calc(100vh - 124px);
}

.page-container {
  max-width: 1000px;
  margin: 0 auto;
  padding: 24px 20px;

  .filter-bar {
    display: flex;
    gap: 12px;
    align-items: center;
    flex-wrap: wrap;
    margin-bottom: 16px;
  }
  
  h2 {
    font-size: 22px;
    color: #1f2937;
    margin-bottom: 24px;
  }
  
  .el-table {
    background: #fff;
    border-radius: 8px;
  }
}
</style>








