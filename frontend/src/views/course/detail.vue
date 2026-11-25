<template>
  <div class="course-detail-page" v-loading="loading">
    <template v-if="course">
      <!-- 课程头部 -->
      <div class="course-header">
        <div class="header-content">
          <div class="course-cover">
            <img :src="getImageUrl(course.cover)" :alt="course.title" />
          </div>
          <div class="course-info">
            <h1>{{ course.title }}</h1>
            <p class="description">{{ course.description }}</p>
            <div class="meta-info">
              <span><el-icon><User /></el-icon>{{ course.teacherName }}</span>
              <span><el-icon><Folder /></el-icon>{{ course.categoryName }}</span>
              <span><el-icon><Clock /></el-icon>{{ course.totalHour }}课时</span>
              <span><el-icon><View /></el-icon>{{ course.learnCount }}人学习</span>
              <span><el-icon><Edit /></el-icon>{{ homeworkCount }}个作业</span>
            </div>
            <div class="action-buttons">
              <el-button type="primary" size="large" @click="startLearn">
                <el-icon><VideoPlay /></el-icon>开始学习
              </el-button>
              <el-button size="large" type="warning" plain @click="goHomework" v-if="homeworkCount > 0">
                <el-icon><Edit /></el-icon>查看作业
              </el-button>
              <el-button size="large" @click="handleCollect" :loading="collectLoading">
                <el-icon><Star :style="{ color: isCollected ? '#ffc107' : '' }" /></el-icon>
                {{ isCollected ? '已收藏' : '收藏' }}
              </el-button>
            </div>
            <div class="progress-info" v-if="progress > 0">
              <span>学习进度：</span>
              <el-progress :percentage="progress" :stroke-width="10" />
            </div>
            <div class="homework-info" v-if="homeworkCount > 0">
              <el-tag type="warning">作业 {{ homeworkCompletedCount }}/{{ homeworkCount }} 已完成</el-tag>
              <el-tag :type="homeworkPendingCount > 0 ? 'danger' : 'success'">
                {{ homeworkPendingCount > 0 ? `待完成 ${homeworkPendingCount}` : '已全部完成' }}
              </el-tag>
            </div>
          </div>
        </div>
      </div>
      
      <!-- 课程内容 -->
      <div class="course-content">
        <el-tabs v-model="activeTab">
          <el-tab-pane label="课程目录" name="chapters">
            <div class="chapter-list">
              <div v-for="chapter in course.chapters" :key="chapter.id" class="chapter-item">
                <div class="chapter-title">
                  <el-icon><Folder /></el-icon>
                  {{ chapter.title }}
                </div>
                <div class="video-list">
                  <div v-for="video in chapter.videos" :key="video.id" class="video-item"
                       @click="playVideo(video)">
                    <el-icon><VideoPlay /></el-icon>
                    <span class="video-title">{{ video.title }}</span>
                    <span class="video-duration">{{ formatDuration(video.duration) }}</span>
                    <el-tag v-if="video.isFree" size="small" type="success">试看</el-tag>
                  </div>
                </div>
              </div>
              <el-empty v-if="!course.chapters?.length" description="暂无章节" />
            </div>
            <div class="material-list">
              <div class="material-header">课程资料</div>
              <div v-if="!course.materials?.length" class="material-empty">暂无资料</div>
              <div v-for="item in course.materials || []" :key="item.id" class="material-item">
                <el-icon><Folder /></el-icon>
                <span class="material-name">{{ item.title || item.fileName }}</span>
                <span class="material-size">{{ formatFileSize(item.fileSize) }}</span>
                <el-button link type="primary" @click="downloadMaterial(item)">下载</el-button>
              </div>
            </div>
          </el-tab-pane>
          <el-tab-pane label="课程介绍" name="intro">
            <div class="intro-content">
              <h3>学习目标</h3>
              <p>{{ course.objectives || '暂无学习目标' }}</p>
              <h3>课程简介</h3>
              <p>{{ course.description || '暂无课程简介' }}</p>
            </div>
          </el-tab-pane>
          <el-tab-pane :label="`课后作业 (${homeworkCount})`" name="homework">
            <div class="homework-list">
              <div v-for="item in homeworks" :key="item.id" class="homework-item">
                <div class="homework-main">
                  <div class="homework-title-row">
                    <h4>{{ item.title }}</h4>
                    <el-tag type="warning">课后作业</el-tag>
                    <el-tag :type="item.completed ? 'success' : 'danger'">
                      {{ item.completed ? '已完成' : '未完成' }}
                    </el-tag>
                  </div>
                  <p>{{ item.description || '暂无作业说明' }}</p>
                  <div class="homework-meta">
                    <span>{{ item.questionCount || 0 }}题</span>
                    <span>{{ item.duration }}分钟</span>
                    <span>满分 {{ item.totalScore }} 分</span>
                    <span v-if="item.latestScore !== null && item.latestScore !== undefined">最近得分 {{ item.latestScore }} 分</span>
                    <span>{{ item.endTime || '未设置截止时间' }}</span>
                    <span :class="['deadline-state', deadlineStateClass(item)]">{{ homeworkDeadlineText(item) }}</span>
                  </div>
                </div>
                <el-button :type="item.completed ? 'success' : 'warning'" @click="goHomework(item.id)" :disabled="!item.completed && isHomeworkOverdue(item)">
                  {{ item.completed ? '查看作业' : '去完成' }}
                </el-button>
              </div>
              <el-empty v-if="!homeworks.length" description="当前课程暂无作业" />
            </div>
          </el-tab-pane>
        </el-tabs>
      </div>
    </template>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getCourseDetail } from '@/api/course'
import { collectCourse, cancelCollect } from '@/api/learn'
import { getMaterialDownloadUrl } from '@/api/material'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const defaultCover = 'https://via.placeholder.com/400x250?text=Course'

const loading = ref(false)
const collectLoading = ref(false)
const course = ref(null)
const isCollected = ref(false)
const progress = ref(0)
const homeworks = ref([])
const homeworkCount = ref(0)
const homeworkCompletedCount = ref(0)
const homeworkPendingCount = ref(0)
const activeTab = ref('chapters')

const formatDuration = (seconds) => {
  if (!seconds) return '00:00'
  const m = Math.floor(seconds / 60)
  const s = seconds % 60
  return `${m.toString().padStart(2, '0')}:${s.toString().padStart(2, '0')}`
}

const formatFileSize = (bytes) => {
  const num = Number(bytes || 0)
  if (!num) return '0 B'
  if (num < 1024) return `${num} B`
  if (num < 1024 * 1024) return `${(num / 1024).toFixed(1)} KB`
  if (num < 1024 * 1024 * 1024) return `${(num / 1024 / 1024).toFixed(1)} MB`
  return `${(num / 1024 / 1024 / 1024).toFixed(1)} GB`
}

// 获取图片完整URL
const getImageUrl = (url) => {
  if (!url) return defaultCover
  if (url.startsWith('http')) return url
  return '/api' + url
}

const loadCourse = async () => {
  loading.value = true
  try {
    const res = await getCourseDetail(route.params.id)
    course.value = res.data.course
    isCollected.value = res.data.isCollected || false
    progress.value = Number(res.data.progress) || 0
    homeworks.value = res.data.homeworks || []
    homeworkCount.value = Number(res.data.homeworkCount) || 0
    homeworkCompletedCount.value = Number(res.data.homeworkCompletedCount) || 0
    homeworkPendingCount.value = Number(res.data.homeworkPendingCount) || 0
  } finally {
    loading.value = false
  }
}

const startLearn = () => {
  if (!userStore.isLogin) {
    ElMessage.warning('请先登录')
    router.push({ path: '/login', query: { redirect: route.fullPath } })
    return
  }
  router.push(`/course/learn/${course.value.id}`)
}

const playVideo = (video) => {
  if (!video.isFree && !userStore.isLogin) {
    ElMessage.warning('请先登录')
    return
  }
  router.push(`/course/learn/${course.value.id}?videoId=${video.id}`)
}

const isHomeworkOverdue = (item) => {
  if (!item?.endTime) return false
  return new Date(item.endTime).getTime() < Date.now()
}

const homeworkDeadlineText = (item) => {
  if (!item?.endTime) return '无截止时间'
  if (item.completed) return '已完成'
  const diff = new Date(item.endTime).getTime() - Date.now()
  if (diff <= 0) return '已逾期'
  const hours = Math.floor(diff / (1000 * 60 * 60))
  const days = Math.floor(hours / 24)
  if (days > 0) return `剩余 ${days} 天`
  return `剩余 ${Math.max(hours, 1)} 小时`
}

const deadlineStateClass = (item) => {
  if (item.completed) return 'done'
  if (isHomeworkOverdue(item)) return 'overdue'
  if (!item?.endTime) return 'normal'
  return new Date(item.endTime).getTime() - Date.now() < 1000 * 60 * 60 * 24 ? 'urgent' : 'normal'
}

const goHomework = (homeworkId) => {
  if (!userStore.isLogin) {
    ElMessage.warning('请先登录')
    router.push({ path: '/login', query: { redirect: route.fullPath } })
    return
  }
  if (homeworkId) {
    router.push(`/exam/${homeworkId}`)
    return
  }
  router.push({ path: '/homework', query: { courseId: course.value.id } })
}

const downloadMaterial = (item) => {
  if (!userStore.isLogin) {
    ElMessage.warning('请先登录')
    router.push({ path: '/login', query: { redirect: route.fullPath } })
    return
  }
  window.open(getMaterialDownloadUrl(item.id), '_blank')
}

const handleCollect = async () => {
  if (!userStore.isLogin) {
    ElMessage.warning('请先登录')
    return
  }
  collectLoading.value = true
  try {
    if (isCollected.value) {
      await cancelCollect(course.value.id)
      isCollected.value = false
      ElMessage.success('已取消收藏')
    } else {
      await collectCourse(course.value.id)
      isCollected.value = true
      ElMessage.success('收藏成功')
    }
  } finally {
    collectLoading.value = false
  }
}

onMounted(() => {
  loadCourse()
})
</script>

<style lang="scss" scoped>
.course-detail-page {
  min-height: calc(100vh - 124px);
}

.course-header {
  background: linear-gradient(135deg, #1e3a8a 0%, #3b82f6 100%);
  padding: 40px 20px;
  
  .header-content {
    max-width: 1200px;
    margin: 0 auto;
    display: flex;
    gap: 40px;
    
    .course-cover {
      width: 400px;
      flex-shrink: 0;
      
      img {
        width: 100%;
        border-radius: 8px;
        box-shadow: 0 8px 24px rgba(0, 0, 0, 0.2);
      }
    }
    
    .course-info {
      flex: 1;
      color: #fff;
      
      h1 {
        font-size: 28px;
        margin-bottom: 16px;
      }
      
      .description {
        font-size: 15px;
        opacity: 0.9;
        margin-bottom: 20px;
        line-height: 1.6;
      }
      
      .meta-info {
        display: flex;
        gap: 24px;
        margin-bottom: 24px;
        font-size: 14px;
        opacity: 0.9;
        
        span {
          display: flex;
          align-items: center;
          gap: 6px;
        }
      }
      
      .action-buttons {
        display: flex;
        gap: 12px;
        margin-bottom: 20px;
      }
      
      .progress-info {
        display: flex;
        align-items: center;
        gap: 12px;
        font-size: 14px;
        
        .el-progress {
          width: 200px;
        }
      }

      .homework-info {
        display: flex;
        gap: 10px;
        margin-top: 16px;
      }
    }
  }
}

.course-content {
  max-width: 1200px;
  margin: 0 auto;
  padding: 24px 20px;
  
  .chapter-list {
    .chapter-item {
      margin-bottom: 16px;
      background: #fff;
      border-radius: 8px;
      overflow: hidden;
      
      .chapter-title {
        display: flex;
        align-items: center;
        gap: 8px;
        padding: 16px 20px;
        background: #f8fafc;
        font-size: 16px;
        font-weight: 600;
        color: #1f2937;
      }
      
      .video-list {
        .video-item {
          display: flex;
          align-items: center;
          gap: 12px;
          padding: 14px 20px 14px 44px;
          border-top: 1px solid #f1f5f9;
          cursor: pointer;
          transition: background 0.2s;
          
          &:hover {
            background: #f8fafc;
          }
          
          .video-title {
            flex: 1;
            font-size: 14px;
            color: #374151;
          }
          
          .video-duration {
            font-size: 13px;
            color: #9ca3af;
          }
        }
      }
    }
  }

  .material-list {
    margin-top: 20px;
    background: #fff;
    border-radius: 8px;
    padding: 16px 20px;

    .material-header {
      font-size: 16px;
      font-weight: 600;
      color: #1f2937;
      margin-bottom: 12px;
    }

    .material-empty {
      color: #9ca3af;
      font-size: 14px;
      padding: 8px 0;
    }

    .material-item {
      display: flex;
      align-items: center;
      gap: 10px;
      padding: 10px 0;
      border-top: 1px solid #f1f5f9;

      .material-name {
        flex: 1;
        font-size: 14px;
        color: #374151;
      }

      .material-size {
        font-size: 12px;
        color: #9ca3af;
      }
    }
  }

  .intro-content {
    background: #fff;
    padding: 24px;
    border-radius: 8px;
    
    h3 {
      font-size: 16px;
      color: #1f2937;
      margin-bottom: 12px;
      padding-bottom: 8px;
      border-bottom: 1px solid #f1f5f9;
    }
    
    p {
      font-size: 14px;
      color: #4b5563;
      line-height: 1.8;
      margin-bottom: 24px;
      white-space: pre-wrap;
    }
  }
}

.homework-list {
  .homework-item {
    display: flex;
    justify-content: space-between;
    gap: 16px;
    align-items: center;
    padding: 18px 20px;
    background: #fff;
    border-radius: 10px;
    margin-bottom: 16px;

    .homework-main {
      flex: 1;

      .homework-title-row {
        display: flex;
        align-items: center;
        gap: 10px;
        margin-bottom: 10px;

        h4 {
          font-size: 16px;
          color: #1f2937;
        }
      }

      p {
        font-size: 13px;
        color: #6b7280;
        margin-bottom: 10px;
      }

      .homework-meta {
        display: flex;
        gap: 18px;
        color: #6b7280;
        font-size: 12px;
        flex-wrap: wrap;

        .deadline-state {
          &.done {
            color: #059669;
          }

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

@media (max-width: 768px) {
  .course-header .header-content {
    flex-direction: column;
    
    .course-cover {
      width: 100%;
    }
  }

  .homework-list .homework-item {
    flex-direction: column;
    align-items: stretch;
  }
}
</style>




