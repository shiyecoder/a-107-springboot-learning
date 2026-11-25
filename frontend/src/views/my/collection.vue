<template>
  <div class="my-collection-page">
    <div class="page-container">
      <h2>我的收藏</h2>
      
      <div class="collection-list" v-loading="loading">
        <div v-for="item in collections" :key="item.id" class="collection-item"
             @click="$router.push(`/course/${item.courseId}`)">
          <div class="course-cover">
            <img :src="item.course?.cover || defaultCover" />
          </div>
          <div class="course-info">
            <h3>{{ item.course?.title }}</h3>
            <p>{{ item.course?.description }}</p>
            <div class="meta">
              <span>{{ item.course?.learnCount || 0 }}人学习</span>
              <span>收藏于 {{ item.createTime }}</span>
            </div>
          </div>
          <el-button type="danger" text @click.stop="cancelCollect(item)">
            <el-icon><Delete /></el-icon>取消收藏
          </el-button>
        </div>
        <el-empty v-if="!loading && collections.length === 0" description="暂无收藏" />
      </div>
      
      <div class="pagination-container" v-if="total > 0">
        <el-pagination v-model:current-page="pageNum" :total="total" :page-size="10"
                       layout="prev, pager, next" @current-change="loadCollections" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getCollections, cancelCollect as cancelApi } from '@/api/learn'
import { ElMessage, ElMessageBox } from 'element-plus'

const defaultCover = 'https://via.placeholder.com/160x100?text=Course'
const loading = ref(false)
const collections = ref([])
const total = ref(0)
const pageNum = ref(1)

const loadCollections = async () => {
  loading.value = true
  try {
    const res = await getCollections({ pageNum: pageNum.value, pageSize: 10 })
    collections.value = res.data.list || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

const cancelCollect = async (item) => {
  try {
    await ElMessageBox.confirm('确定要取消收藏吗？', '提示', { type: 'warning' })
    await cancelApi(item.courseId)
    ElMessage.success('已取消收藏')
    loadCollections()
  } catch {}
}

onMounted(() => loadCollections())
</script>

<style lang="scss" scoped>
.my-collection-page {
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

.collection-list {
  .collection-item {
    display: flex;
    align-items: center;
    gap: 20px;
    background: #fff;
    padding: 20px;
    border-radius: 8px;
    margin-bottom: 16px;
    cursor: pointer;
    transition: all 0.2s;
    
    &:hover {
      box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
    }
    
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
        margin-bottom: 8px;
        display: -webkit-box;
        -webkit-line-clamp: 2;
        -webkit-box-orient: vertical;
        overflow: hidden;
      }
      
      .meta {
        font-size: 12px;
        color: #9ca3af;
        display: flex;
        gap: 16px;
      }
    }
  }
}
</style>








