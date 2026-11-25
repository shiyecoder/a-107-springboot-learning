<template>
  <div class="discussion-page">
    <div class="page-container">
      <div class="page-header">
        <h2>学习社区</h2>
        <el-button type="primary" @click="showPostDialog = true" v-if="userStore.isLogin">
          <el-icon><EditPen /></el-icon>发布帖子
        </el-button>
      </div>
      
      <div class="discussion-list" v-loading="loading">
        <div v-for="item in discussions" :key="item.id" class="discussion-item"
             @click="$router.push(`/discussion/${item.id}`)">
          <div class="item-header">
            <el-avatar :size="40">{{ item.nickname?.charAt(0) }}</el-avatar>
            <div class="author-info">
              <span class="author-name">{{ item.nickname }}</span>
              <span class="post-time">{{ item.createTime }}</span>
            </div>
            <div class="tags">
              <el-tag v-if="item.isTop" type="danger" size="small">置顶</el-tag>
              <el-tag v-if="item.isEssence" type="warning" size="small">精华</el-tag>
            </div>
          </div>
          <h3 class="item-title">{{ item.title }}</h3>
          <p class="item-content">{{ item.content }}</p>
          <div class="item-footer">
            <span><el-icon><View /></el-icon>{{ item.viewCount }}</span>
            <span><el-icon><ChatDotRound /></el-icon>{{ item.replyCount }}</span>
            <span><el-icon><Star /></el-icon>{{ item.likeCount }}</span>
          </div>
        </div>
        <el-empty v-if="!loading && discussions.length === 0" description="暂无帖子" />
      </div>
      
      <div class="pagination-container" v-if="total > 0">
        <el-pagination v-model:current-page="pageNum" :total="total" :page-size="10"
                       layout="prev, pager, next" @current-change="loadDiscussions" />
      </div>
    </div>
    
    <!-- 发帖对话框 -->
    <el-dialog v-model="showPostDialog" title="发布帖子" width="600px">
      <el-form :model="postForm" label-width="80px">
        <el-form-item label="标题" required>
          <el-input v-model="postForm.title" placeholder="请输入标题" maxlength="100" show-word-limit />
        </el-form-item>
        <el-form-item label="内容" required>
          <el-input v-model="postForm.content" type="textarea" :rows="6" placeholder="请输入内容" maxlength="2000" show-word-limit />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showPostDialog = false">取消</el-button>
        <el-button type="primary" @click="submitPost" :loading="submitLoading">发布</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getDiscussionList, addDiscussion } from '@/api/discussion'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'

const userStore = useUserStore()

const loading = ref(false)
const submitLoading = ref(false)
const discussions = ref([])
const total = ref(0)
const pageNum = ref(1)
const showPostDialog = ref(false)

const postForm = reactive({
  title: '',
  content: ''
})

const loadDiscussions = async () => {
  loading.value = true
  try {
    const res = await getDiscussionList({ pageNum: pageNum.value, pageSize: 10 })
    discussions.value = res.data.list || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

const submitPost = async () => {
  if (!postForm.title.trim()) {
    ElMessage.warning('请输入标题')
    return
  }
  if (!postForm.content.trim()) {
    ElMessage.warning('请输入内容')
    return
  }
  submitLoading.value = true
  try {
    await addDiscussion(postForm)
    ElMessage.success('发布成功')
    showPostDialog.value = false
    postForm.title = ''
    postForm.content = ''
    loadDiscussions()
  } finally {
    submitLoading.value = false
  }
}

onMounted(() => {
  loadDiscussions()
})
</script>

<style lang="scss" scoped>
.discussion-page {
  background: var(--bg-color);
  min-height: calc(100vh - 124px);
}

.page-container {
  max-width: 900px;
  margin: 0 auto;
  padding: 24px 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  
  h2 {
    font-size: 22px;
    color: #1f2937;
  }
}

.discussion-list {
  .discussion-item {
    background: #fff;
    padding: 20px;
    border-radius: 8px;
    margin-bottom: 16px;
    cursor: pointer;
    transition: all 0.2s;
    
    &:hover {
      box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
    }
    
    .item-header {
      display: flex;
      align-items: center;
      margin-bottom: 12px;
      
      .author-info {
        flex: 1;
        margin-left: 12px;
        
        .author-name {
          font-size: 14px;
          font-weight: 500;
          color: #1f2937;
        }
        
        .post-time {
          font-size: 12px;
          color: #9ca3af;
          margin-left: 12px;
        }
      }
      
      .tags {
        display: flex;
        gap: 6px;
      }
    }
    
    .item-title {
      font-size: 17px;
      font-weight: 600;
      color: #1f2937;
      margin-bottom: 8px;
    }
    
    .item-content {
      font-size: 14px;
      color: #6b7280;
      line-height: 1.6;
      display: -webkit-box;
      -webkit-line-clamp: 2;
      -webkit-box-orient: vertical;
      overflow: hidden;
      margin-bottom: 12px;
    }
    
    .item-footer {
      display: flex;
      gap: 20px;
      font-size: 13px;
      color: #9ca3af;
      
      span {
        display: flex;
        align-items: center;
        gap: 4px;
      }
    }
  }
}
</style>








