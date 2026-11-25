<template>
  <div class="register-container">
    <!-- 左侧品牌区域 -->
    <div class="register-brand">
      <div class="brand-content">
        <div class="brand-logo">
          <el-icon size="48"><Reading /></el-icon>
        </div>
        <h1>在线学习系统</h1>
        <p class="brand-slogan">加入我们，开启学习之旅</p>
        <div class="brand-stats">
          <div class="stat-item">
            <span class="stat-num">1000+</span>
            <span class="stat-label">优质课程</span>
          </div>
          <div class="stat-item">
            <span class="stat-num">50000+</span>
            <span class="stat-label">注册学员</span>
          </div>
          <div class="stat-item">
            <span class="stat-num">98%</span>
            <span class="stat-label">好评率</span>
          </div>
        </div>
      </div>
      <div class="brand-decoration">
        <div class="circle circle-1"></div>
        <div class="circle circle-2"></div>
      </div>
    </div>
    
    <!-- 右侧注册区域 -->
    <div class="register-panel">
      <div class="register-card">
        <div class="register-header">
          <h2>创建账号</h2>
          <p>填写以下信息完成注册</p>
        </div>
        
        <el-form ref="formRef" :model="form" :rules="rules" class="register-form">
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
            />
          </el-form-item>
          <el-form-item prop="confirmPassword">
            <el-input 
              v-model="form.confirmPassword" 
              type="password" 
              placeholder="请确认密码" 
              size="large" 
              prefix-icon="Lock" 
              show-password 
            />
          </el-form-item>
          <el-form-item prop="nickname">
            <el-input 
              v-model="form.nickname" 
              placeholder="请输入昵称（选填）" 
              size="large" 
              prefix-icon="UserFilled"
              clearable
            />
          </el-form-item>
          <el-form-item prop="email">
            <el-input 
              v-model="form.email" 
              placeholder="请输入邮箱（选填）" 
              size="large" 
              prefix-icon="Message"
              clearable
            />
          </el-form-item>
          
          <el-form-item>
            <el-button 
              type="primary" 
              size="large" 
              :loading="loading" 
              @click="handleRegister" 
              class="register-btn"
            >
              <span v-if="!loading">立即注册</span>
              <span v-else>注册中...</span>
            </el-button>
          </el-form-item>
        </el-form>
        
        <div class="register-footer">
          <span>已有账号？</span>
          <router-link to="/login">立即登录</router-link>
        </div>
      </div>
      
      <div class="register-copyright">
        © 2026 在线学习系统 · 毕业设计项目
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { register } from '@/api/auth'
import { ElMessage } from 'element-plus'
import { Reading } from '@element-plus/icons-vue'

const router = useRouter()
const formRef = ref()
const loading = ref(false)

const form = reactive({
  username: '',
  password: '',
  confirmPassword: '',
  nickname: '',
  email: ''
})

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== form.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度为3-20个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度为6-20个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

const handleRegister = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  
  loading.value = true
  try {
    await register(form)
    ElMessage.success('注册成功，请登录')
    router.push('/login')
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

.register-container {
  min-height: 100vh;
  display: flex;
  background: $bg-light;
}

// 左侧品牌区域
.register-brand {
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
    
    .brand-stats {
      display: flex;
      gap: 32px;
      justify-content: center;
      
      .stat-item {
        text-align: center;
        
        .stat-num {
          display: block;
          font-size: 28px;
          font-weight: 700;
          color: #60a5fa;
          margin-bottom: 4px;
        }
        
        .stat-label {
          font-size: 13px;
          opacity: 0.7;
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
    }
  }
}

// 右侧注册区域
.register-panel {
  width: 520px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px;
  background: #fff;
  box-shadow: -10px 0 40px rgba(0, 0, 0, 0.05);
}

.register-card {
  width: 100%;
  max-width: 380px;
  
  .register-header {
    margin-bottom: 28px;
    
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
  
  .register-form {
    .el-form-item {
      margin-bottom: 20px;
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
      height: 42px;
      font-size: 15px;
    }
    
    .register-btn {
      width: 100%;
      height: 48px;
      font-size: 16px;
      font-weight: 500;
      border-radius: 8px;
      background: $accent-blue;
      border-color: $accent-blue;
      letter-spacing: 2px;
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
  
  .register-footer {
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
}

.register-copyright {
  margin-top: 32px;
  font-size: 13px;
  color: #94a3b8;
}

// 响应式适配
@media (max-width: 960px) {
  .register-container {
    flex-direction: column;
  }
  
  .register-brand {
    min-height: 200px;
    
    .brand-content {
      h1 {
        font-size: 24px;
      }
      
      .brand-slogan {
        margin-bottom: 20px;
      }
      
      .brand-stats {
        display: none;
      }
    }
  }
  
  .register-panel {
    width: 100%;
    flex: 1;
  }
}
</style>
