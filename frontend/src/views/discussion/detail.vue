<template>
  <div class="discussion-detail-page" v-loading="loading">
    <div class="page-container" v-if="discussion">
      <!-- 帖子内容 -->
      <div class="discussion-card">
        <div class="card-header">
          <el-avatar :size="48">{{ discussion.nickname?.charAt(0) }}</el-avatar>
          <div class="author-info">
            <span class="author-name">{{ discussion.nickname }}</span>
            <span class="post-time">{{ discussion.createTime }}</span>
          </div>
        </div>
        <h1 class="discussion-title">{{ discussion.title }}</h1>
        <div class="discussion-content">{{ discussion.content }}</div>
        <div class="discussion-stats">
          <span><el-icon><View /></el-icon>{{ discussion.viewCount }} 浏览</span>
          <span><el-icon><ChatDotRound /></el-icon>{{ discussion.replyCount }} 回复</span>
          <span><el-icon><Star /></el-icon>{{ discussion.likeCount }} 点赞</span>
        </div>
      </div>
      
      <!-- 评论区 -->
      <div class="comment-section">
        <h3>评论 ({{ comments.length }})</h3>
        
        <!-- 发表评论 -->
        <div class="comment-input" v-if="userStore.isLogin">
          <el-input v-model="commentContent" type="textarea" :rows="3" placeholder="发表评论..." />
          <el-button type="primary" @click="submitComment" :loading="submitLoading">发表</el-button>
        </div>
        <div v-else class="login-tip">
          <router-link to="/login">登录</router-link> 后发表评论
        </div>
        
        <!-- 评论列表 -->
        <div class="comment-list">
          <div v-for="comment in comments" :key="comment.id" class="comment-item">
            <el-avatar :size="36">{{ comment.nickname?.charAt(0) }}</el-avatar>
            <div class="comment-body">
              <div class="comment-header">
                <span class="comment-author">{{ comment.nickname }}</span>
                <span class="comment-time">{{ comment.createTime }}</span>
              </div>
              <div class="comment-content">{{ comment.content }}</div>
              <div class="comment-actions">
                <span @click="likeComment(comment.id)"><el-icon><Star /></el-icon>{{ comment.likeCount }}</span>
                <span @click="replyTo(comment)"><el-icon><ChatDotRound /></el-icon>回复</span>
              </div>
              <!-- 子评论 -->
              <div v-if="comment.children?.length" class="reply-list">
                <div v-for="reply in comment.children" :key="reply.id" class="reply-item">
                  <span class="reply-author">{{ reply.nickname }}</span>
                  <span v-if="reply.replyNickname" class="reply-to">回复 @{{ reply.replyNickname }}</span>
                  <span class="reply-content">{{ reply.content }}</span>
                </div>
              </div>
            </div>
          </div>
          <el-empty v-if="comments.length === 0" description="暂无评论" />
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { getDiscussionDetail, addComment, likeComment as likeApi } from '@/api/discussion'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'

const route = useRoute()
const userStore = useUserStore()

const loading = ref(false)
const submitLoading = ref(false)
const discussion = ref(null)
const comments = ref([])
const commentContent = ref('')

const loadDetail = async () => {
  loading.value = true
  try {
    const res = await getDiscussionDetail(route.params.id)
    discussion.value = res.data.discussion
    comments.value = res.data.comments || []
  } finally {
    loading.value = false
  }
}

const submitComment = async () => {
  if (!commentContent.value.trim()) {
    ElMessage.warning('请输入评论内容')
    return
  }
  submitLoading.value = true
  try {
    await addComment({
      discussionId: discussion.value.id,
      content: commentContent.value
    })
    ElMessage.success('评论成功')
    commentContent.value = ''
    loadDetail()
  } finally {
    submitLoading.value = false
  }
}

const likeComment = async (id) => {
  try {
    await likeApi(id)
    const comment = comments.value.find(c => c.id === id)
    if (comment) comment.likeCount++
  } catch (e) {}
}

const replyTo = (comment) => {
  ElMessage.info('回复功能开发中')
}

onMounted(() => {
  loadDetail()
})
</script>

<style lang="scss" scoped>
.discussion-detail-page {
  background: var(--bg-color);
  min-height: calc(100vh - 124px);
}

.page-container {
  max-width: 900px;
  margin: 0 auto;
  padding: 24px 20px;
}

.discussion-card {
  background: #fff;
  padding: 24px;
  border-radius: 8px;
  margin-bottom: 24px;
  
  .card-header {
    display: flex;
    align-items: center;
    margin-bottom: 16px;
    
    .author-info {
      margin-left: 12px;
      
      .author-name {
        display: block;
        font-size: 15px;
        font-weight: 500;
        color: #1f2937;
      }
      
      .post-time {
        font-size: 12px;
        color: #9ca3af;
      }
    }
  }
  
  .discussion-title {
    font-size: 22px;
    color: #1f2937;
    margin-bottom: 16px;
  }
  
  .discussion-content {
    font-size: 15px;
    color: #4b5563;
    line-height: 1.8;
    white-space: pre-wrap;
    margin-bottom: 20px;
  }
  
  .discussion-stats {
    display: flex;
    gap: 24px;
    font-size: 13px;
    color: #6b7280;
    padding-top: 16px;
    border-top: 1px solid #f1f5f9;
    
    span {
      display: flex;
      align-items: center;
      gap: 4px;
    }
  }
}

.comment-section {
  background: #fff;
  padding: 24px;
  border-radius: 8px;
  
  h3 {
    font-size: 18px;
    color: #1f2937;
    margin-bottom: 20px;
  }
  
  .comment-input {
    display: flex;
    gap: 12px;
    align-items: flex-end;
    margin-bottom: 24px;
    
    .el-input {
      flex: 1;
    }
  }
  
  .login-tip {
    text-align: center;
    padding: 20px;
    background: #f8fafc;
    border-radius: 8px;
    margin-bottom: 24px;
    color: #6b7280;
    
    a {
      color: var(--primary-color);
    }
  }
  
  .comment-list {
    .comment-item {
      display: flex;
      gap: 12px;
      padding: 16px 0;
      border-bottom: 1px solid #f1f5f9;
      
      .comment-body {
        flex: 1;
        
        .comment-header {
          margin-bottom: 6px;
          
          .comment-author {
            font-weight: 500;
            color: #1f2937;
            margin-right: 12px;
          }
          
          .comment-time {
            font-size: 12px;
            color: #9ca3af;
          }
        }
        
        .comment-content {
          font-size: 14px;
          color: #4b5563;
          line-height: 1.6;
          margin-bottom: 8px;
        }
        
        .comment-actions {
          display: flex;
          gap: 16px;
          font-size: 13px;
          color: #9ca3af;
          
          span {
            display: flex;
            align-items: center;
            gap: 4px;
            cursor: pointer;
            
            &:hover {
              color: var(--primary-color);
            }
          }
        }
        
        .reply-list {
          margin-top: 12px;
          padding: 12px;
          background: #f8fafc;
          border-radius: 6px;
          
          .reply-item {
            font-size: 13px;
            margin-bottom: 8px;
            
            &:last-child {
              margin-bottom: 0;
            }
            
            .reply-author {
              color: var(--primary-color);
              font-weight: 500;
            }
            
            .reply-to {
              color: #9ca3af;
              margin: 0 6px;
            }
            
            .reply-content {
              color: #4b5563;
            }
          }
        }
      }
    }
  }
}
</style>








