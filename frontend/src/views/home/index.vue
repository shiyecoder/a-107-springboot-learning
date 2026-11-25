<template>
  <div class="home-container">
    <!-- Banner -->
    <section class="banner">
      <div class="banner-content">
        <h1>开启您的学习之旅</h1>
        <p>海量优质课程，随时随地学习，提升您的专业技能</p>
        <el-button type="primary" size="large" @click="$router.push('/course')">
          浏览课程 <el-icon><ArrowRight /></el-icon>
        </el-button>
      </div>
    </section>
    
    <!-- 统计 -->
    <section class="stats-section">
      <div class="stats-grid">
        <div class="stat-item">
          <div class="stat-icon" style="background: linear-gradient(135deg, #0d6efd, #3d8bfd);">
            <el-icon size="28"><Reading /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.courseCount }}+</div>
            <div class="stat-label">精品课程</div>
          </div>
        </div>
        <div class="stat-item">
          <div class="stat-icon" style="background: linear-gradient(135deg, #198754, #20c997);">
            <el-icon size="28"><User /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.userCount }}+</div>
            <div class="stat-label">注册用户</div>
          </div>
        </div>
        <div class="stat-item">
          <div class="stat-icon" style="background: linear-gradient(135deg, #0dcaf0, #6edff6);">
            <el-icon size="28"><VideoPlay /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.videoCount }}+</div>
            <div class="stat-label">视频课时</div>
          </div>
        </div>
        <div class="stat-item">
          <div class="stat-icon" style="background: linear-gradient(135deg, #ffc107, #ffda6a);">
            <el-icon size="28"><ChatDotRound /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.discussionCount }}+</div>
            <div class="stat-label">社区讨论</div>
          </div>
        </div>
      </div>
    </section>
    
    <!-- 热门课程 -->
    <section class="course-section">
      <div class="section-header">
        <h2>热门课程</h2>
        <router-link to="/course" class="view-all">查看全部 <el-icon><ArrowRight /></el-icon></router-link>
      </div>
      <div class="course-grid">
        <div v-for="course in courses" :key="course.id" class="course-card" @click="$router.push(`/course/${course.id}`)">
          <div class="course-cover">
            <img :src="getImageUrl(course.cover)" :alt="course.title" />
            <span class="course-level">{{ levelText(course.level) }}</span>
          </div>
          <div class="course-info">
            <h3 class="course-title">{{ course.title }}</h3>
            <p class="course-desc">{{ course.description }}</p>
            <div class="homework-row" v-if="course.homeworkCount > 0">
              <el-tag size="small" type="warning">作业 {{ course.homeworkCount }}</el-tag>
              <el-tag size="small" :type="course.homeworkPendingCount > 0 ? 'danger' : 'success'">
                {{ course.homeworkPendingCount > 0 ? `待完成 ${course.homeworkPendingCount}` : '已完成' }}
              </el-tag>
              <el-button v-if="course.homeworkPendingCount > 0" size="small" type="warning" link @click.stop="goHomework(course.id)">去做作业</el-button>
            </div>
            <div class="course-meta">
              <span><el-icon><User /></el-icon> {{ course.learnCount }} 人学习</span>
              <span><el-icon><Star /></el-icon> {{ course.starCount }}</span>
            </div>
          </div>
        </div>
      </div>
    </section>
    
    <!-- 分类导航 -->
    <section class="category-section">
      <div class="section-header">
        <h2>课程分类</h2>
      </div>
      <div class="category-grid">
        <div v-for="cat in categories" :key="cat.id" class="category-item" 
             @click="$router.push({ path: '/course', query: { categoryId: cat.id } })">
          <el-icon size="32"><Folder /></el-icon>
          <span>{{ cat.name }}</span>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getCourseList, getCategoryList } from '@/api/course'

const router = useRouter()

const defaultCover = 'https://via.placeholder.com/300x180?text=Course'

const stats = ref({
  courseCount: 50,
  userCount: 1000,
  videoCount: 500,
  discussionCount: 200
})

const courses = ref([])
const categories = ref([])

const levelText = (level) => {
  const map = { 1: '初级', 2: '中级', 3: '高级' }
  return map[level] || '初级'
}

// 获取图片完整URL
const getImageUrl = (url) => {
  if (!url) return defaultCover
  if (url.startsWith('http')) return url
  return '/api' + url
}

const goHomework = (courseId) => {
  router.push({ path: '/homework', query: { courseId } })
}

onMounted(async () => {
  try {
    const [courseRes, categoryRes] = await Promise.all([
      getCourseList({ pageSize: 8, status: 1 }),
      getCategoryList()
    ])
    courses.value = courseRes.data.list || []
    categories.value = (categoryRes.data || []).filter(c => c.parentId === 0).slice(0, 8)
  } catch (e) {
    console.error(e)
  }
})
</script>

<style lang="scss" scoped>
.home-container {
  min-height: calc(100vh - 124px);
}

.banner {
  background: linear-gradient(135deg, #1e3a8a 0%, #3b82f6 100%);
  padding: 80px 20px;
  text-align: center;
  color: #fff;
  
  .banner-content {
    max-width: 800px;
    margin: 0 auto;
    
    h1 {
      font-size: 42px;
      margin-bottom: 16px;
      font-weight: 700;
    }
    
    p {
      font-size: 18px;
      opacity: 0.9;
      margin-bottom: 32px;
    }
    
    .el-button {
      padding: 12px 32px;
      font-size: 16px;
    }
  }
}

.stats-section {
  padding: 60px 20px;
  background: #fff;
  
  .stats-grid {
    max-width: 1200px;
    margin: 0 auto;
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    gap: 24px;
    
    .stat-item {
      display: flex;
      align-items: center;
      padding: 24px;
      background: #f8fafc;
      border-radius: 12px;
      
      .stat-icon {
        width: 60px;
        height: 60px;
        border-radius: 12px;
        display: flex;
        align-items: center;
        justify-content: center;
        color: #fff;
        margin-right: 16px;
      }
      
      .stat-value {
        font-size: 28px;
        font-weight: 700;
        color: #1f2937;
      }
      
      .stat-label {
        font-size: 14px;
        color: #6b7280;
      }
    }
  }
}

.course-section,
.category-section {
  max-width: 1200px;
  margin: 0 auto;
  padding: 40px 20px;
  
  .section-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 24px;
    
    h2 {
      font-size: 24px;
      color: #1f2937;
    }
    
    .view-all {
      display: flex;
      align-items: center;
      color: var(--primary-color);
      font-size: 14px;
    }
  }
}

.course-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  
  .course-card {
    background: #fff;
    border-radius: 12px;
    overflow: hidden;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
    cursor: pointer;
    transition: all 0.3s;
    
    &:hover {
      transform: translateY(-4px);
      box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
    }
    
    .course-cover {
      position: relative;
      height: 160px;
      
      img {
        width: 100%;
        height: 100%;
        object-fit: cover;
      }
      
      .course-level {
        position: absolute;
        top: 12px;
        left: 12px;
        padding: 4px 10px;
        background: rgba(0, 0, 0, 0.6);
        color: #fff;
        font-size: 12px;
        border-radius: 4px;
      }
    }
    
    .course-info {
      padding: 16px;
      
      .course-title {
        font-size: 16px;
        font-weight: 600;
        color: #1f2937;
        margin-bottom: 8px;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
      }
      
      .course-desc {
        font-size: 13px;
        color: #6b7280;
        margin-bottom: 12px;
        display: -webkit-box;
        -webkit-line-clamp: 2;
        -webkit-box-orient: vertical;
        overflow: hidden;
        min-height: 36px;
      }
      
      .homework-row {
        display: flex;
        align-items: center;
        gap: 8px;
        margin-bottom: 12px;
        flex-wrap: wrap;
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

.category-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  
  .category-item {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 12px;
    padding: 24px;
    background: #fff;
    border-radius: 12px;
    cursor: pointer;
    transition: all 0.3s;
    color: #4b5563;
    
    &:hover {
      background: var(--primary-color);
      color: #fff;
      transform: translateY(-2px);
    }
    
    span {
      font-size: 14px;
      font-weight: 500;
    }
  }
}

@media (max-width: 1024px) {
  .stats-section .stats-grid,
  .course-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .category-grid {
    grid-template-columns: repeat(4, 1fr);
  }
}

@media (max-width: 768px) {
  .banner .banner-content h1 {
    font-size: 28px;
  }
  
  .stats-section .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .course-grid,
  .category-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>




