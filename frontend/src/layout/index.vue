<template>
  <el-container class="layout-container">
    <!-- 顶部导航 -->
    <el-header class="layout-header">
      <div class="header-left">
        <router-link to="/" class="logo">
          <el-icon size="28"><Reading /></el-icon>
          <span class="logo-text">学习系统</span>
        </router-link>
        <el-menu
          mode="horizontal"
          :default-active="activeMenu"
          :ellipsis="false"
          router
          class="nav-menu"
        >
          <el-menu-item index="/home">首页</el-menu-item>
          <el-menu-item index="/course">课程中心</el-menu-item>
          <el-menu-item index="/discussion">学习社区</el-menu-item>
          <el-menu-item index="/exam" v-if="isLogin">在线测试</el-menu-item>
          <el-menu-item index="/homework" v-if="isLogin">课后作业</el-menu-item>
        </el-menu>
      </div>
      <div class="header-right">
        <template v-if="isLogin">
          <el-dropdown trigger="click" @command="handleCommand">
            <div class="user-info">
              <el-avatar :size="32" :src="userStore.user?.avatar || defaultAvatar">
                {{ userStore.user?.nickname?.charAt(0) }}
              </el-avatar>
              <span class="username">{{ userStore.user?.nickname || userStore.user?.username }}</span>
              <el-icon><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">
                  <el-icon><User /></el-icon>个人中心
                </el-dropdown-item>
                <el-dropdown-item command="myCourse">
                  <el-icon><Reading /></el-icon>我的课程
                </el-dropdown-item>
                <el-dropdown-item command="myCollection">
                  <el-icon><Star /></el-icon>我的收藏
                </el-dropdown-item>
                <el-dropdown-item command="myExam">
                  <el-icon><Document /></el-icon>测试记录
                </el-dropdown-item>
                <el-dropdown-item command="myHomework">
                  <el-icon><Edit /></el-icon>作业记录
                </el-dropdown-item>
                <el-dropdown-item v-if="canAdmin" command="admin" divided>
                  <el-icon><Setting /></el-icon>管理后台
                </el-dropdown-item>
                <el-dropdown-item command="logout" divided>
                  <el-icon><SwitchButton /></el-icon>退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </template>
        <template v-else>
          <el-button type="primary" @click="$router.push('/login')">登录</el-button>
          <el-button @click="$router.push('/register')">注册</el-button>
        </template>
      </div>
    </el-header>
    
    <!-- 主内容 -->
    <el-main class="layout-main">
      <router-view v-slot="{ Component }">
        <transition name="fade" mode="out-in">
          <component :is="Component" />
        </transition>
      </router-view>
    </el-main>
    
    <!-- 底部 -->
    <el-footer class="layout-footer">
      <p>© 2024 学习系统 - 基于Spring Boot + Vue3开发</p>
    </el-footer>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessageBox } from 'element-plus'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const defaultAvatar = 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'

const isLogin = computed(() => userStore.isLogin)
const canAdmin = computed(() => userStore.isAdmin || userStore.isTeacher)
const activeMenu = computed(() => {
  const path = route.path
  if (path.startsWith('/course')) return '/course'
  if (path.startsWith('/discussion')) return '/discussion'
  if (path.startsWith('/exam')) return '/exam'
  if (path.startsWith('/homework')) return '/homework'
  return path
})

const handleCommand = async (command) => {
  switch (command) {
    case 'profile':
      router.push('/profile')
      break
    case 'myCourse':
      router.push('/my/course')
      break
    case 'myCollection':
      router.push('/my/collection')
      break
    case 'myExam':
      router.push('/my/exam')
      break
    case 'myHomework':
      router.push('/my/homework')
      break
    case 'admin':
      router.push('/admin')
      break
    case 'logout':
      ElMessageBox.confirm('确定要退出登录吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        await userStore.logout()
        router.push('/login')
      })
      break
  }
}
</script>

<style lang="scss" scoped>
.layout-container {
  min-height: 100vh;
  background: var(--bg-color);
}

.layout-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #fff;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
  padding: 0 24px;
  height: 64px !important;
  position: sticky;
  top: 0;
  z-index: 100;
  
  .header-left {
    display: flex;
    align-items: center;
    
    .logo {
      display: flex;
      align-items: center;
      color: var(--primary-color);
      font-weight: 600;
      margin-right: 40px;
      
      .logo-text {
        margin-left: 8px;
        font-size: 18px;
      }
    }
    
    .nav-menu {
      border-bottom: none;
      
      .el-menu-item {
        font-size: 15px;
        
        &.is-active {
          color: var(--primary-color);
          border-bottom-color: var(--primary-color);
        }
      }
    }
  }
  
  .header-right {
    display: flex;
    align-items: center;
    gap: 12px;
    
    .user-info {
      display: flex;
      align-items: center;
      cursor: pointer;
      padding: 4px 8px;
      border-radius: 4px;
      transition: background 0.3s;
      
      &:hover {
        background: #f5f5f5;
      }
      
      .username {
        margin: 0 8px;
        font-size: 14px;
      }
    }
  }
}

.layout-main {
  padding: 0;
  min-height: calc(100vh - 64px - 60px);
}

.layout-footer {
  display: flex;
  align-items: center;
  justify-content: center;
  background: #fff;
  border-top: 1px solid var(--border-color);
  color: var(--text-secondary);
  font-size: 13px;
  height: 60px !important;
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.2s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>








