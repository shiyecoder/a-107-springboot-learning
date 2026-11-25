import request from '@/utils/request'

// 获取基础统计数据
export function getStats() {
  return request.get('/dashboard/stats')
}

// 用户角色分布
export function getUserRoleDistribution() {
  return request.get('/dashboard/user-role-distribution')
}

// 课程分类统计
export function getCourseCategoryStats() {
  return request.get('/dashboard/course-category-stats')
}

// 近7天用户注册趋势
export function getUserRegisterTrend() {
  return request.get('/dashboard/user-register-trend')
}

// 近7天学习记录趋势
export function getLearnTrend() {
  return request.get('/dashboard/learn-trend')
}

// 题目类型分布
export function getQuestionTypeStats() {
  return request.get('/dashboard/question-type-stats')
}

// 考试成绩分布
export function getExamScoreDistribution() {
  return request.get('/dashboard/exam-score-distribution')
}

// 热门课程TOP10
export function getHotCourses() {
  return request.get('/dashboard/hot-courses')
}

// 最近活跃用户
export function getActiveUsers() {
  return request.get('/dashboard/active-users')
}






