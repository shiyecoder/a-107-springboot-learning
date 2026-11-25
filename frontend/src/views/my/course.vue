<template>
  <div class="my-course-page">
    <div class="page-container">
      <h2>我的课程</h2>
      
      <div class="course-list" v-loading="loading">
        <div v-for="record in records" :key="record.id" class="course-item">
          <div class="course-cover">
            <img :src="getImageUrl(record.courseCover)" />
          </div>
          <div class="course-info">
            <h3>{{ record.courseTitle }}</h3>
            <p>最近学习：{{ record.videoTitle }}</p>
            <p>最近学习时间：{{ record.lastStudyTime || '--' }}</p>
            <p>已观看：{{ formatDuration(record.currentDuration) }} / {{ formatDuration(record.totalDuration) }}</p>
            <div class="progress-bar">
              <span>学习进度</span>
              <el-progress :percentage="Number(record.progress) || 0" :stroke-width="8" />
            </div>
          </div>
          <div class="course-action">
            <el-button @click="showCourseDetail(record)">
              学习明细
            </el-button>
            <el-button type="primary" @click="$router.push(`/course/learn/${record.courseId}?videoId=${record.videoId}`)">
              继续学习
            </el-button>
          </div>
        </div>
        <el-empty v-if="!loading && records.length === 0" description="暂无学习记录" />
      </div>
      
      <div class="pagination-container" v-if="total > 0">
        <el-pagination v-model:current-page="pageNum" :total="total" :page-size="10"
                       layout="prev, pager, next" @current-change="loadRecords" />
      </div>

      <el-drawer v-model="detailVisible" size="680px" :title="detailTitle">
        <div class="detail-panel" v-loading="detailLoading">
          <div class="detail-summary" v-if="detailRecords.length">
            <div class="summary-card">
              <span class="summary-label">视频数</span>
              <strong>{{ detailRecords.length }}</strong>
            </div>
            <div class="summary-card">
              <span class="summary-label">已完成</span>
              <strong>{{ completedCount }}</strong>
            </div>
            <div class="summary-card">
              <span class="summary-label">累计观看</span>
              <strong>{{ totalWatchedText }}</strong>
            </div>
          </div>

          <div v-if="detailRecords.length" class="detail-toolbar">
            <el-input
              v-model="detailKeyword"
              placeholder="搜索视频标题"
              clearable
              style="width: 220px"
            />
            <el-select v-model="detailRecentRange" size="small" style="width: 150px">
              <el-option label="全部时间" value="all" />
              <el-option label="最近 7 天" value="7" />
              <el-option label="最近 30 天" value="30" />
            </el-select>
            <el-radio-group v-model="detailStatusFilter" size="small">
              <el-radio-button label="all">全部</el-radio-button>
              <el-radio-button label="unfinished">未完成</el-radio-button>
              <el-radio-button label="completed">已完成</el-radio-button>
            </el-radio-group>
            <el-select v-model="detailSort" size="small" style="width: 170px">
              <el-option label="最近学习优先" value="recent" />
              <el-option label="进度从高到低" value="progressDesc" />
              <el-option label="进度从低到高" value="progressAsc" />
            </el-select>
          </div>

          <div v-if="filteredDetailRecords.length" class="detail-list">
            <div v-for="item in filteredDetailRecords" :key="item.id" class="detail-item">
              <div class="detail-item-header">
                <div>
                  <h4>{{ item.videoTitle }}</h4>
                  <p>最近学习：{{ item.lastStudyTime || '--' }}</p>
                </div>
                <el-tag :type="Number(item.progress) >= 100 ? 'success' : 'warning'">
                  {{ Number(item.progress || 0).toFixed(0) }}%
                </el-tag>
              </div>
              <div class="detail-meta">
                <span>观看时长：{{ formatDuration(item.currentDuration) }}</span>
                <span>视频总长：{{ formatDuration(item.totalDuration) }}</span>
              </div>
              <el-progress :percentage="Number(item.progress) || 0" :stroke-width="8" />
              <div class="detail-actions">
                <el-button type="primary" link @click="goLearnVideo(item)">继续学习本视频</el-button>
              </div>
            </div>
          </div>

          <el-empty v-else :description="detailRecords.length ? '当前筛选条件下暂无视频学习明细' : '暂无视频学习明细'" />
        </div>
      </el-drawer>
    </div>
  </div>
</template>

<script setup>
import { computed, ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getLearnRecord } from '@/api/learn'

const router = useRouter()
const defaultCover = 'https://via.placeholder.com/160x100?text=Course'
const loading = ref(false)
const records = ref([])
const total = ref(0)
const pageNum = ref(1)
const detailVisible = ref(false)
const detailLoading = ref(false)
const detailRecords = ref([])
const detailTitle = ref('学习明细')
const detailKeyword = ref('')
const detailRecentRange = ref('all')
const detailStatusFilter = ref('all')
const detailSort = ref('recent')
const detailCourseId = ref(null)

const completedCount = computed(() => detailRecords.value.filter(item => Number(item.progress || 0) >= 100).length)
const totalWatchedText = computed(() => {
  const totalSeconds = detailRecords.value.reduce((sum, item) => sum + Number(item.currentDuration || 0), 0)
  return formatDuration(totalSeconds)
})
const filteredDetailRecords = computed(() => {
  let list = [...detailRecords.value]
  const keyword = detailKeyword.value.trim().toLowerCase()
  if (keyword) {
    list = list.filter(item => String(item.videoTitle || '').toLowerCase().includes(keyword))
  }
  if (detailRecentRange.value !== 'all') {
    const days = Number(detailRecentRange.value)
    const threshold = Date.now() - days * 24 * 60 * 60 * 1000
    list = list.filter(item => toTimestamp(item.lastStudyTime) >= threshold)
  }
  if (detailStatusFilter.value === 'unfinished') {
    list = list.filter(item => Number(item.progress || 0) < 100)
  } else if (detailStatusFilter.value === 'completed') {
    list = list.filter(item => Number(item.progress || 0) >= 100)
  }

  list.sort((left, right) => {
    if (detailSort.value === 'progressDesc') {
      return Number(right.progress || 0) - Number(left.progress || 0)
    }
    if (detailSort.value === 'progressAsc') {
      return Number(left.progress || 0) - Number(right.progress || 0)
    }
    return toTimestamp(right.lastStudyTime) - toTimestamp(left.lastStudyTime)
  })
  return list
})

const formatDuration = (seconds) => {
  const totalSeconds = Number(seconds || 0)
  if (!totalSeconds) return '00:00'
  const hours = Math.floor(totalSeconds / 3600)
  const minutes = Math.floor(totalSeconds / 60)
  const remainSeconds = totalSeconds % 60
  if (hours > 0) {
    const remainMinutes = Math.floor((totalSeconds % 3600) / 60)
    return `${hours.toString().padStart(2, '0')}:${remainMinutes.toString().padStart(2, '0')}:${remainSeconds.toString().padStart(2, '0')}`
  }
  return `${minutes.toString().padStart(2, '0')}:${remainSeconds.toString().padStart(2, '0')}`
}

const getImageUrl = (url) => {
  if (!url) return defaultCover
  if (url.startsWith('http')) return url
  return '/api' + url
}

const toTimestamp = (value) => {
  if (!value) return 0
  const time = new Date(value).getTime()
  return Number.isNaN(time) ? 0 : time
}

const loadRecords = async () => {
  loading.value = true
  try {
    const res = await getLearnRecord({ pageNum: pageNum.value, pageSize: 10 })
    records.value = res.data.list || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

const showCourseDetail = async (record) => {
  detailTitle.value = `${record.courseTitle} - 学习明细`
  detailVisible.value = true
  detailLoading.value = true
  detailCourseId.value = record.courseId
  detailKeyword.value = ''
  detailRecentRange.value = 'all'
  detailStatusFilter.value = 'all'
  detailSort.value = 'recent'
  try {
    const res = await getLearnRecord({ courseId: record.courseId, pageNum: 1, pageSize: 100 })
    detailRecords.value = res.data.list || []
  } finally {
    detailLoading.value = false
  }
}

const goLearnVideo = (item) => {
  if (!detailCourseId.value) return
  router.push(`/course/learn/${detailCourseId.value}?videoId=${item.videoId}`)
}

onMounted(() => loadRecords())
</script>

<style lang="scss" scoped>
.my-course-page {
  background: var(--bg-color);
  min-height: calc(100vh - 124px);
}

.page-container {
  max-width: 900px;
  margin: 0 auto;
  padding: 24px 20px;
  
  h2 {
    font-size: 22px;
    color: #1f2937;
    margin-bottom: 24px;
  }
}

.course-list {
  .course-item {
    display: flex;
    align-items: center;
    gap: 20px;
    background: #fff;
    padding: 20px;
    border-radius: 8px;
    margin-bottom: 16px;
    
    .course-cover {
      width: 160px;
      height: 100px;
      border-radius: 6px;
      overflow: hidden;
      flex-shrink: 0;
      
      img {
        width: 100%;
        height: 100%;
        object-fit: cover;
      }
    }
    
    .course-info {
      flex: 1;
      
      h3 {
        font-size: 16px;
        font-weight: 600;
        color: #1f2937;
        margin-bottom: 8px;
      }
      
      p {
        font-size: 13px;
        color: #6b7280;
        margin-bottom: 12px;
      }
      
      .progress-bar {
        display: flex;
        align-items: center;
        gap: 12px;
        
        span {
          font-size: 13px;
          color: #6b7280;
          white-space: nowrap;
        }
        
        .el-progress {
          flex: 1;
        }
      }
    }

    .course-action {
      display: flex;
      gap: 12px;
      flex-shrink: 0;
    }
  }
}

.detail-panel {
  .detail-summary {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: 12px;
    margin-bottom: 20px;
  }

  .summary-card {
    background: #f8fafc;
    border-radius: 8px;
    padding: 16px;
    display: flex;
    flex-direction: column;
    gap: 8px;

    .summary-label {
      font-size: 13px;
      color: #6b7280;
    }

    strong {
      font-size: 22px;
      color: #1f2937;
    }
  }

  .detail-toolbar {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 12px;
    margin-bottom: 16px;
    flex-wrap: wrap;
  }

  .detail-list {
    display: flex;
    flex-direction: column;
    gap: 16px;
  }

  .detail-item {
    border: 1px solid #e5e7eb;
    border-radius: 10px;
    padding: 16px;
    background: #fff;
  }

  .detail-item-header {
    display: flex;
    align-items: flex-start;
    justify-content: space-between;
    gap: 12px;
    margin-bottom: 10px;

    h4 {
      margin: 0 0 6px;
      font-size: 15px;
      color: #1f2937;
    }

    p {
      margin: 0;
      font-size: 12px;
      color: #6b7280;
    }
  }

  .detail-meta {
    display: flex;
    justify-content: space-between;
    margin-bottom: 12px;
    font-size: 13px;
    color: #6b7280;
  }

  .detail-actions {
    margin-top: 10px;
    display: flex;
    justify-content: flex-end;
  }
}

@media (max-width: 768px) {
  .course-list .course-item {
    flex-direction: column;
    align-items: stretch;

    .course-cover {
      width: 100%;
      height: 180px;
    }

    .course-action {
      justify-content: flex-end;
    }
  }

  .detail-panel {
    .detail-summary {
      grid-template-columns: 1fr;
    }

    .detail-meta {
      flex-direction: column;
      gap: 6px;
    }
  }
}
</style>








