import { createRouter, createWebHistory } from 'vue-router'
import NProgress from 'nprogress'
import { useUserStore } from '@/stores/user'
import { getToken } from '@/utils/auth'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/login/register.vue'),
    meta: { title: '注册' }
  },
  {
    path: '/',
    component: () => import('@/layout/index.vue'),
    redirect: '/home',
    children: [
      {
        path: 'home',
        name: 'Home',
        component: () => import('@/views/home/index.vue'),
        meta: { title: '首页' }
      },
      {
        path: 'course',
        name: 'CourseList',
        component: () => import('@/views/course/list.vue'),
        meta: { title: '课程中心' }
      },
      {
        path: 'course/:id',
        name: 'CourseDetail',
        component: () => import('@/views/course/detail.vue'),
        meta: { title: '课程详情' }
      },
      {
        path: 'course/learn/:id',
        name: 'CourseLearn',
        component: () => import('@/views/course/learn.vue'),
        meta: { title: '课程学习', requireAuth: true }
      },
      {
        path: 'discussion',
        name: 'Discussion',
        component: () => import('@/views/discussion/index.vue'),
        meta: { title: '学习社区' }
      },
      {
        path: 'discussion/:id',
        name: 'DiscussionDetail',
        component: () => import('@/views/discussion/detail.vue'),
        meta: { title: '帖子详情' }
      },
      {
        path: 'exam',
        name: 'ExamList',
        component: () => import('@/views/exam/list.vue'),
        meta: { title: '在线测试', requireAuth: true }
      },
      {
        path: 'homework',
        name: 'HomeworkList',
        component: () => import('@/views/homework/list.vue'),
        meta: { title: '课后作业', requireAuth: true }
      },
      {
        path: 'exam/:id',
        name: 'ExamTake',
        component: () => import('@/views/exam/take.vue'),
        meta: { title: '参加考试', requireAuth: true }
      },
      {
        path: 'my/course',
        name: 'MyCourse',
        component: () => import('@/views/my/course.vue'),
        meta: { title: '我的课程', requireAuth: true }
      },
      {
        path: 'my/collection',
        name: 'MyCollection',
        component: () => import('@/views/my/collection.vue'),
        meta: { title: '我的收藏', requireAuth: true }
      },
      {
        path: 'my/exam',
        name: 'MyExam',
        component: () => import('@/views/my/exam.vue'),
        meta: { title: '测试记录', requireAuth: true }
      },
      {
        path: 'my/homework',
        name: 'MyHomework',
        component: () => import('@/views/my/homework.vue'),
        meta: { title: '作业记录', requireAuth: true }
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/profile/index.vue'),
        meta: { title: '个人中心', requireAuth: true }
      }
    ]
  },
  {
    path: '/admin',
    component: () => import('@/layout/admin.vue'),
    redirect: '/admin/dashboard',
    meta: { requireAuth: true, requireAdmin: true },
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/admin/dashboard.vue'),
        meta: { title: '控制台' }
      },
      {
        path: 'user',
        name: 'UserManage',
        component: () => import('@/views/admin/user/index.vue'),
        meta: { title: '用户管理' }
      },
      {
        path: 'role',
        name: 'RoleManage',
        component: () => import('@/views/admin/role/index.vue'),
        meta: { title: '角色管理' }
      },
      {
        path: 'menu',
        name: 'MenuManage',
        component: () => import('@/views/admin/menu/index.vue'),
        meta: { title: '菜单管理' }
      },
      {
        path: 'category',
        name: 'CategoryManage',
        component: () => import('@/views/admin/course/category.vue'),
        meta: { title: '分类管理' }
      },
      {
        path: 'course',
        name: 'CourseManage',
        component: () => import('@/views/admin/course/index.vue'),
        meta: { title: '课程管理' }
      },
      {
        path: 'course/edit/:id?',
        name: 'CourseEdit',
        component: () => import('@/views/admin/course/edit.vue'),
        meta: { title: '编辑课程' }
      },
      {
        path: 'course/chapter/:id',
        name: 'CourseChapter',
        component: () => import('@/views/admin/course/chapter.vue'),
        meta: { title: '章节管理' }
      },
      {
        path: 'question',
        name: 'QuestionManage',
        component: () => import('@/views/admin/exam/question.vue'),
        meta: { title: '题库管理' }
      },
      {
        path: 'exam',
        name: 'ExamManage',
        component: () => import('@/views/admin/exam/index.vue'),
        meta: { title: '考试作业管理' }
      }
    ]
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('@/views/error/404.vue'),
    meta: { title: '页面不存在' }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach(async (to, from, next) => {
  NProgress.start()
  document.title = to.meta.title ? `${to.meta.title} - 学习系统` : '学习系统'
  
  const token = getToken()
  const userStore = useUserStore()
  
  if (to.meta.requireAuth && !token) {
    next({ path: '/login', query: { redirect: to.fullPath } })
    return
  }
  
  if (token && !userStore.user) {
    try {
      await userStore.getUserInfo()
    } catch (error) {
      await userStore.logout()
      next({ path: '/login', query: { redirect: to.fullPath } })
      return
    }
  }
  
  if (to.meta.requireAdmin && userStore.user) {
    const isAdmin = userStore.roles.some(r => ['admin', 'teacher'].includes(r.roleKey))
    if (!isAdmin) {
      next({ path: '/home' })
      return
    }
  }
  
  next()
})

router.afterEach(() => {
  NProgress.done()
})

export default router




