<template>
  <div class="login-container">
    <!-- 左侧品牌区域 -->
    <div class="login-brand">
      <div class="brand-content">
        <div class="brand-logo">
          <el-icon size="48"><Reading /></el-icon>
        </div>
        <h1>在线学习系统</h1>
        <p class="brand-slogan">知识改变命运，学习成就未来</p>
        <div class="brand-features">
          <div class="feature-item">
            <el-icon><VideoCamera /></el-icon>
            <span>高清视频课程</span>
          </div>
          <div class="feature-item">
            <el-icon><Document /></el-icon>
            <span>海量学习资料</span>
          </div>
          <div class="feature-item">
            <el-icon><Edit /></el-icon>
            <span>在线测试考试</span>
          </div>
          <div class="feature-item">
            <el-icon><ChatDotRound /></el-icon>
            <span>学习社区交流</span>
          </div>
        </div>
      </div>
      <div class="brand-decoration">
        <div class="circle circle-1"></div>
        <div class="circle circle-2"></div>
        <div class="circle circle-3"></div>
      </div>
    </div>
    
    <!-- 右侧登录区域 -->
    <div class="login-panel">
      <div class="login-card">
        <div class="login-header">
          <h2>欢迎登录</h2>
          <p>请输入您的账号信息</p>
        </div>
        
        <el-form ref="formRef" :model="form" :rules="rules" class="login-form">
          <el-form-item prop="username">
            <el-input 
              v-model="form.username" 
              placeholder="请输入用户名" 
              size="large" 
              prefix-icon="User"
              clearable
            />
          </el-form-item>
          <el-form-item prop="password">
            <el-input 
              v-model="form.password" 
              type="password" 
              placeholder="请输入密码" 
              size="large" 
              prefix-icon="Lock" 
              show-password 
              @keyup.enter="handleLogin" 
            />
          </el-form-item>
          
          <el-form-item>
            <el-button 
              type="primary" 
              size="large" 
              :loading="loading" 
              @click="handleLogin" 
              class="login-btn"
            >
              <span v-if="!loading">登 录</span>
              <span v-else>登录中...</span>
            </el-button>
          </el-form-item>
        </el-form>
        
        <div class="login-footer">
          <span>还没有账号？</span>
          <router-link to="/register">立即注册</router-link>
        </div>
        
        <div class="demo-account">
          <div class="demo-title">
            <span class="line"></span>
            <span class="text">快速体验</span>
            <span class="line"></span>
          </div>
          <div class="demo-tags">
            <el-tag @click="fillDemo('admin', '123456')" effect="plain">管理员</el-tag>
            <el-tag @click="fillDemo('teacher', '123456')" effect="plain" type="success">教师</el-tag>
            <el-tag @click="fillDemo('student', '123456')" effect="plain" type="warning">学生</el-tag>
          </div>
          <p class="demo-hint">点击上方标签快速填入演示账号（密码：123456）</p>
        </div>
      </div>
      
      <div class="login-copyright">
        © 2026 在线学习系统 · 毕业设计项目
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'
import { Reading, VideoCamera, Document, Edit, ChatDotRound } from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const formRef = ref()
const loading = ref(false)
const form = reactive({
  username: '',
  password: ''
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const fillDemo = (username, password) => {
  form.username = username
  form.password = password
}

const handleLogin = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  
  loading.value = true
  try {
    await userStore.login(form.username, form.password)
    await userStore.getUserInfo()
    ElMessage.success('登录成功')
    
    // 根据用户角色决定跳转位置
    let redirect = route.query.redirect
    if (!redirect) {
      // 管理员或教师跳转到后台管理
      const isAdminOrTeacher = userStore.roles.some(r => 
        ['admin', 'teacher'].includes(r.roleKey)
      )
      redirect = isAdminOrTeacher ? '/admin/dashboard' : '/home'
    }
    router.push(redirect)
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}
</script>

<style lang="scss" scoped>
// 专业商业配色 - 深蓝色系
$primary-blue: #1e3a5f;
$accent-blue: #2563eb;
$light-blue: #3b82f6;
$text-dark: #1e293b;
$text-gray: #64748b;
$bg-light: #f8fafc;
$border-color: #e2e8f0;

.login-container {
  min-height: 100vh;
  display: flex;
  background: $bg-light;
}

// 左侧品牌区域
.login-brand {
  flex: 1;
  background: linear-gradient(160deg, $primary-blue 0%, #0f2744 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
  
  .brand-content {
    position: relative;
    z-index: 2;
    text-align: center;
    color: #fff;
    padding: 40px;
    
    .brand-logo {
      width: 80px;
      height: 80px;
      background: rgba(255, 255, 255, 0.15);
      border-radius: 20px;
      display: flex;
      align-items: center;
      justify-content: center;
      margin: 0 auto 24px;
      backdrop-filter: blur(10px);
      border: 1px solid rgba(255, 255, 255, 0.2);
    }
    
    h1 {
      font-size: 32px;
      font-weight: 600;
      margin-bottom: 12px;
      letter-spacing: 2px;
    }
    
    .brand-slogan {
      font-size: 16px;
      opacity: 0.85;
      margin-bottom: 48px;
    }
    
    .brand-features {
      display: grid;
      grid-template-columns: repeat(2, 1fr);
      gap: 20px;
      max-width: 320px;
      margin: 0 auto;
      
      .feature-item {
        display: flex;
        align-items: center;
        gap: 10px;
        padding: 14px 18px;
        background: rgba(255, 255, 255, 0.1);
        border-radius: 10px;
        font-size: 14px;
        backdrop-filter: blur(5px);
        border: 1px solid rgba(255, 255, 255, 0.1);
        transition: all 0.3s ease;
        
        &:hover {
          background: rgba(255, 255, 255, 0.15);
          transform: translateY(-2px);
        }
        
        .el-icon {
          font-size: 20px;
          color: #60a5fa;
        }
      }
    }
  }
  
  .brand-decoration {
    position: absolute;
    inset: 0;
    pointer-events: none;
    
    .circle {
      position: absolute;
      border-radius: 50%;
      border: 1px solid rgba(255, 255, 255, 0.08);
      
      &.circle-1 {
        width: 400px;
        height: 400px;
        top: -100px;
        right: -100px;
      }
      
      &.circle-2 {
        width: 300px;
        height: 300px;
        bottom: -80px;
        left: -80px;
      }
      
      &.circle-3 {
        width: 200px;
        height: 200px;
        top: 50%;
        left: 10%;
        background: rgba(59, 130, 246, 0.1);
      }
    }
  }
}

// 右侧登录区域
.login-panel {
  width: 520px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px;
  background: #fff;
  box-shadow: -10px 0 40px rgba(0, 0, 0, 0.05);
}

.login-card {
  width: 100%;
  max-width: 380px;
  
  .login-header {
    margin-bottom: 36px;
    
    h2 {
      font-size: 28px;
      font-weight: 600;
      color: $text-dark;
      margin-bottom: 8px;
    }
    
    p {
      color: $text-gray;
      font-size: 15px;
    }
  }
  
  .login-form {
    .el-form-item {
      margin-bottom: 24px;
    }
    
    :deep(.el-input__wrapper) {
      padding: 6px 16px;
      border-radius: 8px;
      box-shadow: 0 0 0 1px $border-color;
      transition: all 0.2s;
      
      &:hover {
        box-shadow: 0 0 0 1px #cbd5e1;
      }
      
      &.is-focus {
        box-shadow: 0 0 0 2px rgba($accent-blue, 0.2);
      }
    }
    
    :deep(.el-input__inner) {
      height: 44px;
      font-size: 15px;
    }
    
    .login-btn {
      width: 100%;
      height: 48px;
      font-size: 16px;
      font-weight: 500;
      border-radius: 8px;
      background: $accent-blue;
      border-color: $accent-blue;
      letter-spacing: 4px;
      transition: all 0.2s;
      
      &:hover {
        background: $light-blue;
        border-color: $light-blue;
        transform: translateY(-1px);
        box-shadow: 0 4px 12px rgba($accent-blue, 0.3);
      }
      
      &:active {
        transform: translateY(0);
      }
    }
  }
  
  .login-footer {
    text-align: center;
    margin-top: 20px;
    color: $text-gray;
    font-size: 14px;
    
    a {
      color: $accent-blue;
      font-weight: 500;
      margin-left: 4px;
      transition: color 0.2s;
      
      &:hover {
        color: $light-blue;
      }
    }
  }
  
  .demo-account {
    margin-top: 36px;
    
    .demo-title {
      display: flex;
      align-items: center;
      justify-content: center;
      gap: 12px;
      margin-bottom: 16px;
      
      .line {
        width: 40px;
        height: 1px;
        background: $border-color;
      }
      
      .text {
        font-size: 13px;
        color: #94a3b8;
      }
    }
    
    .demo-tags {
      display: flex;
      justify-content: center;
      gap: 12px;
      
      .el-tag {
        cursor: pointer;
        padding: 8px 20px;
        font-size: 13px;
        border-radius: 6px;
        transition: all 0.2s;
        
        &:hover {
          transform: translateY(-2px);
          box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1);
        }
      }
    }
    
    .demo-hint {
      text-align: center;
      font-size: 12px;
      color: #94a3b8;
      margin-top: 12px;
    }
  }
}

.login-copyright {
  margin-top: 40px;
  font-size: 13px;
  color: #94a3b8;
}

// 响应式适配
@media (max-width: 960px) {
  .login-container {
    flex-direction: column;
  }
  
  .login-brand {
    min-height: 280px;
    
    .brand-content {
      h1 {
        font-size: 24px;
      }
      
      .brand-slogan {
        margin-bottom: 24px;
      }
      
      .brand-features {
        display: none;
      }
    }
  }
  
  .login-panel {
    width: 100%;
    flex: 1;
  }
}
</style>


