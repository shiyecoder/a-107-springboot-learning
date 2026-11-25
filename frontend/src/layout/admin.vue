<template>
  <el-container class="admin-container">
    <!-- 侧边栏 -->
    <el-aside :width="isCollapse ? '64px' : '220px'" class="admin-aside">
      <div class="logo">
        <el-icon size="24"><Setting /></el-icon>
        <span v-show="!isCollapse" class="logo-text">管理后台</span>
      </div>
      <el-menu
        :default-active="activeMenu"
        :collapse="isCollapse"
        :collapse-transition="false"
        router
        class="admin-menu"
      >
        <el-menu-item index="/admin/dashboard">
          <el-icon><DataAnalysis /></el-icon>
          <template #title>控制台</template>
        </el-menu-item>
        
        <el-sub-menu index="system" v-if="userStore.isAdmin">
          <template #title>
            <el-icon><Setting /></el-icon>
            <span>系统管理</span>
          </template>
          <el-menu-item index="/admin/user">用户管理</el-menu-item>
          <el-menu-item index="/admin/role">角色管理</el-menu-item>
          <el-menu-item index="/admin/menu">菜单管理</el-menu-item>
        </el-sub-menu>
        
        <el-sub-menu index="course">
          <template #title>
            <el-icon><Reading /></el-icon>
            <span>课程管理</span>
          </template>
          <el-menu-item index="/admin/category">分类管理</el-menu-item>
          <el-menu-item index="/admin/course">课程列表</el-menu-item>
        </el-sub-menu>
        
        <el-sub-menu index="exam">
          <template #title>
            <el-icon><EditPen /></el-icon>
            <span>考试作业</span>
          </template>
          <el-menu-item index="/admin/question">题库管理</el-menu-item>
          <el-menu-item index="/admin/exam">考试作业</el-menu-item>
        </el-sub-menu>
      </el-menu>
    </el-aside>
    
    <el-container>
      <!-- 顶部 -->
      <el-header class="admin-header">
        <div class="header-left">
          <el-icon class="collapse-btn" @click="isCollapse = !isCollapse">
            <Fold v-if="!isCollapse" />
            <Expand v-else />
          </el-icon>
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/admin' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item v-if="route.meta.title">{{ route.meta.title }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <el-button text @click="$router.push('/')">
            <el-icon><House /></el-icon>返回前台
          </el-button>
          <el-dropdown trigger="click" @command="handleCommand">
            <div class="user-info">
              <el-avatar :size="32">{{ userStore.user?.nickname?.charAt(0) }}</el-avatar>
              <span class="username">{{ userStore.user?.nickname }}</span>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      
      <!-- 主内容 -->
      <el-main class="admin-main">
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessageBox } from 'element-plus'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const isCollapse = ref(false)
const activeMenu = computed(() => route.path)

const handleCommand = async (command) => {
  if (command === 'profile') {
    router.push('/profile')
  } else if (command === 'logout') {
    ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      type: 'warning'
    }).then(async () => {
      await userStore.logout()
      router.push('/login')
    })
  }
}
</script>

<style lang="scss" scoped>
// 专业商务配色
$sidebar-bg: #0f172a;        // 深海军蓝
$sidebar-hover: #1e293b;     // 悬停色
$sidebar-active: #2563eb;    // 激活蓝
$sidebar-text: #94a3b8;      // 文字灰
$sidebar-text-active: #fff;  // 激活文字
$header-bg: #fff;
$border-color: #1e293b;

.admin-container {
  height: 100vh;
}

.admin-aside {
  background: $sidebar-bg;
  transition: width 0.3s;
  box-shadow: 2px 0 8px rgba(0, 0, 0, 0.15);
  
  .logo {
    height: 64px;
    display: flex;
    align-items: center;
    justify-content: center;
    color: #fff;
    font-size: 18px;
    font-weight: 600;
    background: linear-gradient(135deg, #1e3a5f 0%, #0f172a 100%);
    border-bottom: 1px solid $border-color;
    
    .el-icon {
      color: #3b82f6;
    }
    
    .logo-text {
      margin-left: 10px;
      letter-spacing: 2px;
    }
  }
  
  .admin-menu {
    border-right: none;
    background: transparent;
    padding: 8px;
    
    :deep(.el-menu-item),
    :deep(.el-sub-menu__title) {
      color: $sidebar-text;
      border-radius: 8px;
      margin: 4px 0;
      height: 44px;
      line-height: 44px;
      
      &:hover {
        background: $sidebar-hover;
        color: $sidebar-text-active;
      }
      
      .el-icon {
        font-size: 18px;
      }
    }
    
    :deep(.el-menu-item.is-active) {
      background: linear-gradient(135deg, $sidebar-active 0%, #1d4ed8 100%);
      color: $sidebar-text-active;
      font-weight: 500;
      
      &::before {
        content: '';
        position: absolute;
        left: 0;
        top: 50%;
        transform: translateY(-50%);
        width: 3px;
        height: 20px;
        background: #60a5fa;
        border-radius: 0 2px 2px 0;
      }
    }
    
    :deep(.el-sub-menu) {
      .el-sub-menu__title {
        border-radius: 8px;
      }
      
      &.is-opened > .el-sub-menu__title {
        color: $sidebar-text-active;
        background: rgba(37, 99, 235, 0.1);
      }
      
      .el-menu {
        background: transparent;
        
        .el-menu-item {
          padding-left: 50px !important;
          height: 40px;
          line-height: 40px;
          font-size: 13px;
        }
      }
    }
    
    :deep(.el-sub-menu__icon-arrow) {
      color: $sidebar-text;
    }
  }
}

.admin-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: $header-bg;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
  padding: 0 24px;
  border-bottom: 1px solid #e2e8f0;
  
  .header-left {
    display: flex;
    align-items: center;
    
    .collapse-btn {
      font-size: 20px;
      cursor: pointer;
      margin-right: 20px;
      color: #64748b;
      padding: 8px;
      border-radius: 6px;
      transition: all 0.2s;
      
      &:hover {
        color: #2563eb;
        background: #f1f5f9;
      }
    }
    
    :deep(.el-breadcrumb) {
      .el-breadcrumb__item {
        .el-breadcrumb__inner {
          color: #64748b;
          font-weight: 400;
          
          &.is-link:hover {
            color: #2563eb;
          }
        }
        
        &:last-child .el-breadcrumb__inner {
          color: #1e293b;
          font-weight: 500;
        }
      }
    }
  }
  
  .header-right {
    display: flex;
    align-items: center;
    gap: 16px;
    
    .el-button {
      color: #64748b;
      
      &:hover {
        color: #2563eb;
        background: #f1f5f9;
      }
    }
    
    .user-info {
      display: flex;
      align-items: center;
      cursor: pointer;
      padding: 6px 12px;
      border-radius: 8px;
      transition: all 0.2s;
      
      &:hover {
        background: #f1f5f9;
      }
      
      .el-avatar {
        background: linear-gradient(135deg, #2563eb 0%, #1d4ed8 100%);
        font-weight: 600;
      }
      
      .username {
        margin-left: 10px;
        color: #1e293b;
        font-weight: 500;
      }
    }
  }
}

.admin-main {
  background: #f1f5f9;
  padding: 24px;
  overflow-y: auto;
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



