<template>
  <div class="course-list-page">
    <div class="page-container">
      <!-- 筛选 -->
      <div class="filter-section">
        <div class="filter-item">
          <span class="filter-label">分类：</span>
          <div class="filter-options">
            <span :class="['filter-option', { active: !query.categoryId }]" @click="query.categoryId = null">全部</span>
            <span v-for="cat in categories" :key="cat.id" 
                  :class="['filter-option', { active: query.categoryId === cat.id }]"
                  @click="query.categoryId = cat.id">
              {{ cat.name }}
            </span>
          </div>
        </div>
        <div class="filter-item">
          <span class="filter-label">难度：</span>
          <div class="filter-options">
            <span :class="['filter-option', { active: !query.level }]" @click="query.level = null">全部</span>
            <span :class="['filter-option', { active: query.level === 1 }]" @click="query.level = 1">初级</span>
            <span :class="['filter-option', { active: query.level === 2 }]" @click="query.level = 2">中级</span>
            <span :class="['filter-option', { active: query.level === 3 }]" @click="query.level = 3">高级</span>
          </div>
        </div>
        <div class="filter-item">
          <span class="filter-label">作业：</span>
          <div class="filter-options">
            <span :class="['filter-option', { active: !query.hasHomework && !query.pendingHomeworkOnly }]" @click="setHomeworkFilter('all')">全部</span>
            <span :class="['filter-option', { active: query.hasHomework === 1 }]" @click="setHomeworkFilter('has')">有作业</span>
            <span :class="['filter-option', { active: query.pendingHomeworkOnly === 1 }]" @click="setHomeworkFilter('pending')">待完成</span>
          </div>
        </div>
        <div class="filter-item">
          <el-input v-model="query.title" placeholder="搜索课程" prefix-icon="Search" 
                    clearable @keyup.enter="loadCourses" style="width: 300px;" />
        </div>
      </div>
      
      <!-- 课程列表 -->
      <div class="course-grid" v-loading="loading">
        <div v-for="course in courses" :key="course.id" class="course-card" @click="$router.push(`/course/${course.id}`)">
          <div class="course-cover">
            <img :src="getImageUrl(course.cover)" :alt="course.title" />
            <span class="course-level">{{ levelText(course.level) }}</span>
            <span v-if="course.isFree" class="course-free">免费</span>
          </div>
          <div class="course-info">
            <h3 class="course-title">{{ course.title }}</h3>
            <p class="course-teacher">讲师：{{ course.teacherName || '未知' }}</p>
            <div class="homework-badge-row" v-if="course.homeworkCount > 0">
              <el-tag size="small" type="warning">作业 {{ course.homeworkCount }}</el-tag>
              <el-tag size="small" :type="course.homeworkPendingCount > 0 ? 'danger' : 'success'">
                {{ course.homeworkPendingCount > 0 ? `待完成 ${course.homeworkPendingCount}` : '已完成' }}
              </el-tag>
            </div>
            <div class="course-meta">
              <span><el-icon><User /></el-icon>{{ course.learnCount }}人学习</span>
              <span><el-icon><Clock /></el-icon>{{ course.totalHour }}课时</span>
            </div>
          </div>
        </div>
      </div>
      
      <el-empty v-if="!loading && courses.length === 0" description="暂无课程" />
      
      <!-- 分页 -->
      <div class="pagination-container" v-if="total > 0">
        <el-pagination
          v-model:current-page="query.pageNum"
          v-model:page-size="query.pageSize"
          :total="total"
          :page-sizes="[12, 24, 36]"
          layout="total, sizes, prev, pager, next"
          @size-change="loadCourses"
          @current-change="loadCourses"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, watch, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getCourseList, getCategoryList } from '@/api/course'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const defaultCover = 'https://via.placeholder.com/300x180?text=Course'

const loading = ref(false)
const courses = ref([])
const categories = ref([])
const total = ref(0)

const query = reactive({
  pageNum: 1,
  pageSize: 12,
  title: '',
  categoryId: null,
  level: null,
  hasHomework: null,
  pendingHomeworkOnly: null,
  status: 1
})

const levelText = (level) => ({ 1: '初级', 2: '中级', 3: '高级' }[level] || '初级')

// 获取图片完整URL
const getImageUrl = (url) => {
  if (!url) return defaultCover
  if (url.startsWith('http')) return url
  return '/api' + url
}

const loadCourses = async () => {
  loading.value = true
  try {
    syncRouteQuery()
    const res = await getCourseList(query)
    courses.value = res.data.list || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

const syncRouteQuery = () => {
  const nextQuery = {}
  if (query.pageNum !== 1) nextQuery.pageNum = String(query.pageNum)
  if (query.pageSize !== 12) nextQuery.pageSize = String(query.pageSize)
  if (query.title) nextQuery.title = query.title
  if (query.categoryId) nextQuery.categoryId = String(query.categoryId)
  if (query.level) nextQuery.level = String(query.level)
  if (query.hasHomework) nextQuery.hasHomework = String(query.hasHomework)
  if (query.pendingHomeworkOnly) nextQuery.pendingHomeworkOnly = String(query.pendingHomeworkOnly)
  router.replace({ path: route.path, query: nextQuery })
}

const setHomeworkFilter = (type) => {
  query.pageNum = 1
  if (type === 'all') {
    query.hasHomework = null
    query.pendingHomeworkOnly = null
    loadCourses()
    return
  }
  if (type === 'pending' && !userStore.isLogin) {
    ElMessage.warning('请先登录后查看待完成作业课程')
    return
  }
  query.hasHomework = type === 'has' ? 1 : null
  query.pendingHomeworkOnly = type === 'pending' ? 1 : null
  loadCourses()
}

const loadCategories = async () => {
  const res = await getCategoryList()
  categories.value = (res.data || []).filter(c => c.parentId === 0)
}

watch(() => [query.categoryId, query.level], () => {
  query.pageNum = 1
  loadCourses()
})

onMounted(() => {
  if (route.query.categoryId) {
    query.categoryId = Number(route.query.categoryId)
  }
  if (route.query.level) {
    query.level = Number(route.query.level)
  }
  if (route.query.pageNum) {
    query.pageNum = Number(route.query.pageNum)
  }
  if (route.query.pageSize) {
    query.pageSize = Number(route.query.pageSize)
  }
  if (route.query.title) {
    query.title = String(route.query.title)
  }
  if (route.query.hasHomework) {
    query.hasHomework = Number(route.query.hasHomework)
  }
  if (route.query.pendingHomeworkOnly) {
    query.pendingHomeworkOnly = Number(route.query.pendingHomeworkOnly)
  }
  loadCategories()
  loadCourses()
})
</script>

<style lang="scss" scoped>
.course-list-page {
  background: var(--bg-color);
  min-height: calc(100vh - 124px);
}

.page-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 24px 20px;
}

.filter-section {
  background: #fff;
  padding: 20px 24px;
  border-radius: 8px;
  margin-bottom: 24px;
  
  .filter-item {
    display: flex;
    align-items: center;
    margin-bottom: 16px;
    
    &:last-child {
      margin-bottom: 0;
    }
    
    .filter-label {
      width: 60px;
      color: #6b7280;
      font-size: 14px;
    }
    
    .filter-options {
      display: flex;
      flex-wrap: wrap;
      gap: 12px;
      
      .filter-option {
        padding: 6px 16px;
        border-radius: 4px;
        font-size: 14px;
        color: #4b5563;
        cursor: pointer;
        transition: all 0.2s;
        
        &:hover {
          color: var(--primary-color);
        }
        
        &.active {
          background: var(--primary-color);
          color: #fff;
        }
      }
    }
  }
}

.course-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  min-height: 200px;
  
  .course-card {
    background: #fff;
    border-radius: 8px;
    overflow: hidden;
    cursor: pointer;
    transition: all 0.3s;
    
    &:hover {
      transform: translateY(-4px);
      box-shadow: 0 8px 24px rgba(0, 0, 0, 0.1);
    }
    
    .course-cover {
      position: relative;
      height: 150px;
      
      img {
        width: 100%;
        height: 100%;
        object-fit: cover;
      }
      
      .course-level {
        position: absolute;
        top: 10px;
        left: 10px;
        padding: 2px 8px;
        background: rgba(0, 0, 0, 0.6);
        color: #fff;
        font-size: 12px;
        border-radius: 4px;
      }
      
      .course-free {
        position: absolute;
        top: 10px;
        right: 10px;
        padding: 2px 8px;
        background: var(--success-color);
        color: #fff;
        font-size: 12px;
        border-radius: 4px;
      }
    }
    
    .course-info {
      padding: 14px;
      
      .course-title {
        font-size: 15px;
        font-weight: 600;
        color: #1f2937;
        margin-bottom: 6px;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
      }
      
      .course-teacher {
        font-size: 13px;
        color: #6b7280;
        margin-bottom: 10px;
      }

      .homework-badge-row {
        display: flex;
        gap: 8px;
        margin-bottom: 10px;
      }
      
      .course-meta {
        display: flex;
        justify-content: space-between;
        font-size: 12px;
        color: #9ca3af;
        
        span {
          display: flex;
          align-items: center;
          gap: 4px;
        }
      }
    }
  }
}

@media (max-width: 1024px) {
  .course-grid {
    grid-template-columns: repeat(3, 1fr);
  }
}

@media (max-width: 768px) {
  .course-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>




