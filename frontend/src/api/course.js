import request from '@/utils/request'

export function getCourseList(params) {
  return request({
    url: '/course/list',
    method: 'get',
    params
  })
}

export function getCourseDetail(id) {
  return request({
    url: `/course/detail/${id}`,
    method: 'get'
  })
}

export function addCourse(data) {
  return request({
    url: '/course',
    method: 'post',
    data
  })
}

export function updateCourse(data) {
  return request({
    url: '/course',
    method: 'put',
    data
  })
}

export function deleteCourse(id) {
  return request({
    url: `/course/${id}`,
    method: 'delete'
  })
}

export function publishCourse(id) {
  return request({
    url: `/course/publish/${id}`,
    method: 'put'
  })
}

export function offlineCourse(id) {
  return request({
    url: `/course/offline/${id}`,
    method: 'put'
  })
}

// 分类
export function getCategoryList() {
  return request({
    url: '/course/category/list',
    method: 'get'
  })
}

export function getCategoryTree() {
  return request({
    url: '/course/category/tree',
    method: 'get'
  })
}

export function addCategory(data) {
  return request({
    url: '/course/category',
    method: 'post',
    data
  })
}

export function updateCategory(data) {
  return request({
    url: '/course/category',
    method: 'put',
    data
  })
}

export function deleteCategory(id) {
  return request({
    url: `/course/category/${id}`,
    method: 'delete'
  })
}

// 章节
export function getChapterList(courseId) {
  return request({
    url: `/course/chapter/list/${courseId}`,
    method: 'get'
  })
}

export function addChapter(data) {
  return request({
    url: '/course/chapter',
    method: 'post',
    data
  })
}

export function updateChapter(data) {
  return request({
    url: '/course/chapter',
    method: 'put',
    data
  })
}

export function deleteChapter(id) {
  return request({
    url: `/course/chapter/${id}`,
    method: 'delete'
  })
}

// 视频
export function getVideoDetail(id) {
  return request({
    url: `/course/video/${id}`,
    method: 'get'
  })
}

export function addVideo(data) {
  return request({
    url: '/course/video',
    method: 'post',
    data
  })
}

export function updateVideo(data) {
  return request({
    url: '/course/video',
    method: 'put',
    data
  })
}

export function deleteVideo(id) {
  return request({
    url: `/course/video/${id}`,
    method: 'delete'
  })
}








