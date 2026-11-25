<template>
  <div class="learn-page" v-loading="loading">
    <template v-if="course">
      <div class="learn-container">
        <!-- 视频播放区 -->
        <div class="video-section">
          <div class="video-player">
                 <video ref="videoRef" :src="getVideoUrl(currentVideo?.videoUrl)" controls @timeupdate="onTimeUpdate"
                   @loadedmetadata="onLoadedMetadata" @ended="onVideoEnded" class="video-element">
              您的浏览器不支持视频播放
            </video>
          </div>
          <div class="video-info">
            <h2>{{ currentVideo?.title || '请选择视频' }}</h2>
            <div class="video-meta">
              <span>{{ course.title }}</span>
              <span>|</span>
              <span>播放次数：{{ currentVideo?.viewCount || 0 }}</span>
              <span>|</span>
              <span>当前进度：{{ currentVideoProgress }}%</span>
              <span>|</span>
              <span>上次学习：{{ currentVideoLastStudyTime }}</span>
            </div>
            <div class="video-progress-row">
              <span>已观看 {{ currentVideoDurationText }}</span>
              <el-progress :percentage="currentVideoProgress" :stroke-width="6" />
            </div>
          </div>
        </div>
        
        <!-- 章节列表 -->
        <div class="chapter-section">
          <div class="section-header">
            <h3>课程目录</h3>
            <span class="progress-text">已完成 {{ completedCount }}/{{ totalVideoCount }}</span>
          </div>
          <div class="chapter-list">
            <div v-for="chapter in course.chapters" :key="chapter.id" class="chapter-item">
              <div class="chapter-title">{{ chapter.title }}</div>
              <div class="video-list">
                <div v-for="video in chapter.videos" :key="video.id" 
                     :class="['video-item', { active: currentVideo?.id === video.id }]"
                     @click="selectVideo(video)">
                  <el-icon v-if="isVideoCompleted(video.id)" class="completed-icon"><CircleCheck /></el-icon>
                  <el-icon v-else><VideoPlay /></el-icon>
                  <span class="video-title">{{ video.title }}</span>
                  <span class="video-progress">{{ getRecordProgress(video.id) }}%</span>
                  <span class="video-duration">{{ formatDuration(video.duration) }}</span>
                </div>
              </div>
            </div>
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
        </div>
      </div>
    </template>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, nextTick } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getCourseDetail } from '@/api/course'
import { updateProgress, getLearnRecord } from '@/api/learn'
import { getMaterialDownloadUrl } from '@/api/material'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const course = ref(null)
const currentVideo = ref(null)
const videoRef = ref(null)
const learnRecords = ref([])
let progressTimer = null
let lastSavedSecond = 0

const allVideos = computed(() => {
  if (!course.value?.chapters) return []
  return course.value.chapters.flatMap(c => c.videos || [])
})

const totalVideoCount = computed(() => allVideos.value.length)

const completedCount = computed(() => {
  return learnRecords.value.filter(r => r.isComplete === 1).length
})

const isVideoCompleted = (videoId) => {
  return learnRecords.value.some(r => r.videoId === videoId && r.isComplete === 1)
}

const getVideoRecord = (videoId) => {
  return learnRecords.value.find(r => r.videoId === videoId)
}

const getRecordProgress = (videoId) => {
  const progress = Number(getVideoRecord(videoId)?.progress || 0)
  return Math.max(0, Math.min(100, Math.round(progress)))
}

const currentVideoProgress = computed(() => getRecordProgress(currentVideo.value?.id))

const currentVideoLastStudyTime = computed(() => {
  return getVideoRecord(currentVideo.value?.id)?.lastStudyTime || '--'
})

const currentVideoDurationText = computed(() => {
  const record = getVideoRecord(currentVideo.value?.id)
  const currentDuration = record?.currentDuration || 0
  const totalDuration = record?.totalDuration || currentVideo.value?.duration || 0
  return `${formatDuration(currentDuration)} / ${formatDuration(totalDuration)}`
})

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

// 获取视频完整URL
const getVideoUrl = (url) => {
  if (!url) return ''
  if (url.startsWith('http')) return url
  return '/api' + url
}

const loadCourse = async () => {
  loading.value = true
  try {
    const res = await getCourseDetail(route.params.id)
    course.value = res.data.course
    
    // 加载学习记录
    const recordRes = await getLearnRecord({ courseId: course.value.id, pageSize: 100 })
    learnRecords.value = recordRes.data.list || []
    
    // 选择视频
    const videoId = route.query.videoId
    if (videoId) {
      const video = allVideos.value.find(v => v.id == videoId)
      if (video) {
        currentVideo.value = video
        return
      }
    }
    // 默认选择第一个视频
    if (allVideos.value.length > 0) {
      currentVideo.value = allVideos.value[0]
    }
  } finally {
    loading.value = false
  }
}

const syncRouteVideoId = (videoId) => {
  router.replace({
    path: route.path,
    query: {
      ...route.query,
      videoId
    }
  })
}

const selectVideo = async (video) => {
  if (!video || currentVideo.value?.id === video.id) {
    return
  }
  await saveProgress()
  currentVideo.value = video
  lastSavedSecond = getVideoRecord(video.id)?.currentDuration || 0
  syncRouteVideoId(video.id)
}

const downloadMaterial = (item) => {
  window.open(getMaterialDownloadUrl(item.id), '_blank')
}

const onTimeUpdate = () => {
  if (!videoRef.value || !currentVideo.value) {
    return
  }
  const currentSecond = Math.floor(videoRef.value.currentTime || 0)
  if (currentSecond > 0 && currentSecond - lastSavedSecond >= 10) {
    lastSavedSecond = currentSecond
    saveProgress()
  }
}

const onLoadedMetadata = async () => {
  await nextTick()
  const record = getVideoRecord(currentVideo.value?.id)
  if (!record || !videoRef.value) {
    return
  }
  const totalDuration = Math.floor(videoRef.value.duration || currentVideo.value?.duration || 0)
  const resumeTime = Math.floor(record.currentDuration || 0)
  if (resumeTime <= 0) {
    return
  }
  const safeResumeTime = totalDuration > 3 ? Math.min(resumeTime, totalDuration - 2) : resumeTime
  videoRef.value.currentTime = Math.max(0, safeResumeTime)
}

const onVideoEnded = () => {
  saveProgress(true)
  // 自动播放下一个
  const currentIndex = allVideos.value.findIndex(v => v.id === currentVideo.value?.id)
  if (currentIndex >= 0 && currentIndex < allVideos.value.length - 1) {
    currentVideo.value = allVideos.value[currentIndex + 1]
    lastSavedSecond = getVideoRecord(currentVideo.value.id)?.currentDuration || 0
    syncRouteVideoId(currentVideo.value.id)
    ElMessage.success('自动播放下一节')
  }
}

const saveProgress = async (completed = false) => {
  if (!currentVideo.value || !videoRef.value) return
  try {
    const currentDuration = Math.floor(videoRef.value.currentTime)
    const totalDuration = Math.floor(videoRef.value.duration) || currentVideo.value.duration
    if (!totalDuration) return
    await updateProgress({
      courseId: course.value.id,
      videoId: currentVideo.value.id,
      currentDuration,
      totalDuration
    })
    const progress = Math.min(100, Number(((currentDuration / totalDuration) * 100).toFixed(2)))
    const completeFlag = completed || progress >= 90 ? 1 : 0
    const record = learnRecords.value.find(r => r.videoId === currentVideo.value.id)
    if (record) {
      record.currentDuration = Math.max(record.currentDuration || 0, currentDuration)
      record.totalDuration = totalDuration
      record.progress = progress
      record.isComplete = completeFlag
      record.lastStudyTime = new Date().toLocaleString('zh-CN', { hour12: false }).replace(/\//g, '-')
    } else {
      learnRecords.value.unshift({
        courseId: course.value.id,
        courseTitle: course.value.title,
        courseCover: course.value.cover,
        videoId: currentVideo.value.id,
        videoTitle: currentVideo.value.title,
        currentDuration,
        totalDuration,
        progress,
        isComplete: completeFlag,
        lastStudyTime: new Date().toLocaleString('zh-CN', { hour12: false }).replace(/\//g, '-')
      })
    }
  } catch (e) {
    console.error(e)
  }
}

onMounted(() => {
  loadCourse()
  progressTimer = setInterval(() => saveProgress(), 30000)
})

onUnmounted(() => {
  if (progressTimer) clearInterval(progressTimer)
  saveProgress()
})
</script>

<style lang="scss" scoped>
.learn-page {
  height: calc(100vh - 64px);
  background: #0f172a;
}

.learn-container {
  display: flex;
  height: 100%;
}

.video-section {
  flex: 1;
  display: flex;
  flex-direction: column;
  
  .video-player {
    flex: 1;
    background: #000;
    display: flex;
    align-items: center;
    justify-content: center;
    
    .video-element {
      max-width: 100%;
      max-height: 100%;
      width: 100%;
    }
  }
  
  .video-info {
    padding: 16px 24px;
    background: #1e293b;
    color: #fff;
    
    h2 {
      font-size: 18px;
      margin-bottom: 8px;
    }
    
    .video-meta {
      font-size: 13px;
      color: #94a3b8;
      display: flex;
      gap: 12px;
    }

    .video-progress-row {
      margin-top: 12px;
      display: flex;
      align-items: center;
      gap: 12px;

      span {
        min-width: 120px;
        font-size: 12px;
        color: #cbd5e1;
      }

      .el-progress {
        flex: 1;
      }
    }
  }
}

.chapter-section {
  width: 360px;
  background: #1e293b;
  display: flex;
  flex-direction: column;
  border-left: 1px solid #334155;
  
  .section-header {
    padding: 16px 20px;
    border-bottom: 1px solid #334155;
    display: flex;
    justify-content: space-between;
    align-items: center;
    
    h3 {
      font-size: 16px;
      color: #fff;
    }
    
    .progress-text {
      font-size: 13px;
      color: #94a3b8;
    }
  }
  
  .chapter-list {
    flex: 1;
    overflow-y: auto;
    
    .chapter-item {
      .chapter-title {
        padding: 12px 20px;
        font-size: 14px;
        font-weight: 600;
        color: #e2e8f0;
        background: #334155;
      }
      
      .video-list {
        .video-item {
          display: flex;
          align-items: center;
          gap: 10px;
          padding: 12px 20px;
          cursor: pointer;
          color: #cbd5e1;
          font-size: 13px;
          transition: all 0.2s;
          
          &:hover {
            background: #334155;
          }
          
          &.active {
            background: var(--primary-color);
            color: #fff;
          }
          
          .completed-icon {
            color: var(--success-color);
          }
          
          .video-title {
            flex: 1;
            overflow: hidden;
            text-overflow: ellipsis;
            white-space: nowrap;
          }

          .video-progress {
            font-size: 12px;
            color: #94a3b8;
            min-width: 42px;
            text-align: right;
          }
          
          .video-duration {
            color: #64748b;
            font-size: 12px;
          }
        }
      }
    }
  }

  .material-list {
    border-top: 1px solid #334155;
    padding: 12px 16px;
    max-height: 220px;
    overflow-y: auto;

    .material-header {
      color: #e2e8f0;
      font-size: 14px;
      font-weight: 600;
      margin-bottom: 8px;
    }

    .material-empty {
      color: #94a3b8;
      font-size: 12px;
      padding: 6px 0;
    }

    .material-item {
      display: flex;
      align-items: center;
      gap: 8px;
      color: #cbd5e1;
      font-size: 12px;
      padding: 6px 0;

      .material-name {
        flex: 1;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
      }

      .material-size {
        color: #64748b;
      }
    }
  }
}
</style>








