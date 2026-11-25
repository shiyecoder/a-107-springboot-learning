<template>
  <div class="course-manage-page">
    <div class="search-form">
      <el-form :inline="true" :model="query">
        <el-form-item label="课程名称">
          <el-input v-model="query.title" placeholder="请输入" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" placeholder="全部" clearable>
            <el-option label="草稿" :value="0" />
            <el-option label="已发布" :value="1" />
            <el-option label="已下架" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadCourses">查询</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </div>
    
    <div class="table-container">
      <div class="table-header">
        <el-button type="primary" @click="$router.push('/admin/course/edit')"><el-icon><Plus /></el-icon>新增</el-button>
      </div>
      
      <el-table :data="courses" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column label="封面" width="120">
          <template #default="{ row }">
            <div class="course-cover">
              <el-image 
                v-if="row.cover" 
                :src="getImageUrl(row.cover)" 
                fit="cover"
                :preview-src-list="[getImageUrl(row.cover)]"
                preview-teleported
              >
                <template #error>
                  <div class="cover-error">
                    <el-icon><Picture /></el-icon>
                  </div>
                </template>
              </el-image>
              <div v-else class="cover-empty">
                <el-icon><Picture /></el-icon>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="title" label="课程名称" min-width="180" show-overflow-tooltip />
        <el-table-column prop="categoryName" label="分类" width="100" />
        <el-table-column prop="teacherName" label="讲师" width="90" />
        <el-table-column prop="learnCount" label="学习人数" width="90" align="center" />
        <el-table-column prop="starCount" label="收藏数" width="80" align="center" />
        <el-table-column label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="{ 0: 'info', 1: 'success', 2: 'danger' }[row.status]" size="small">
              {{ { 0: '草稿', 1: '已发布', 2: '已下架' }[row.status] }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="160" />
        <el-table-column label="操作" width="260" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="$router.push(`/admin/course/edit/${row.id}`)">编辑</el-button>
            <el-button type="info" link size="small" @click="$router.push(`/admin/course/chapter/${row.id}`)">章节</el-button>
            <el-button type="success" link size="small" v-if="row.status === 0" @click="handlePublish(row)">发布</el-button>
            <el-button type="warning" link size="small" v-if="row.status === 1" @click="handleOffline(row)">下架</el-button>
            <el-button type="danger" link size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <div class="pagination-container">
        <el-pagination v-model:current-page="query.pageNum" v-model:page-size="query.pageSize"
                       :total="total" layout="total, sizes, prev, pager, next" @change="loadCourses" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getCourseList, deleteCourse, publishCourse, offlineCourse } from '@/api/course'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Picture } from '@element-plus/icons-vue'

const loading = ref(false)
const courses = ref([])
const total = ref(0)
const query = reactive({ pageNum: 1, pageSize: 10, title: '', status: null })

// 获取图片完整URL
const getImageUrl = (url) => {
  if (!url) return ''
  if (url.startsWith('http')) return url
  return '/api' + url
}

const loadCourses = async () => {
  loading.value = true
  try {
    const res = await getCourseList(query)
    courses.value = res.data.list || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

const resetQuery = () => {
  query.title = ''
  query.status = null
  query.pageNum = 1
  loadCourses()
}

const handlePublish = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要发布课程【${row.title}】吗？`, '提示')
    await publishCourse(row.id)
    ElMessage.success('发布成功')
    loadCourses()
  } catch {}
}

const handleOffline = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要下架课程【${row.title}】吗？`, '提示')
    await offlineCourse(row.id)
    ElMessage.success('下架成功')
    loadCourses()
  } catch {}
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要删除课程【${row.title}】吗？`, '提示', { type: 'warning' })
    await deleteCourse(row.id)
    ElMessage.success('删除成功')
    loadCourses()
  } catch {}
}

onMounted(() => loadCourses())
</script>

<style lang="scss" scoped>
.search-form { 
  background: #fff; 
  padding: 20px 20px 0; 
  border-radius: 8px; 
  margin-bottom: 16px; 
}

.table-container { 
  background: #fff; 
  padding: 20px; 
  border-radius: 8px; 
  
  .table-header { 
    margin-bottom: 16px; 
  }
}

.course-cover {
  width: 90px;
  height: 50px;
  border-radius: 4px;
  overflow: hidden;
  background: #f1f5f9;
  
  .el-image {
    width: 100%;
    height: 100%;
  }
  
  .cover-error,
  .cover-empty {
    width: 100%;
    height: 100%;
    display: flex;
    align-items: center;
    justify-content: center;
    background: #f1f5f9;
    color: #cbd5e1;
    
    .el-icon {
      font-size: 20px;
    }
  }
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
