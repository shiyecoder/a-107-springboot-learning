import request from '@/utils/request'

// 获取章节列表
export function getChapterList(courseId) {
  return request({
    url: `/course/chapter/list/${courseId}`,
    method: 'get'
  })
}

// 添加章节
export function addChapter(data) {
  return request({
    url: '/course/chapter',
    method: 'post',
    data
  })
}

// 修改章节
export function updateChapter(data) {
  return request({
    url: '/course/chapter',
    method: 'put',
    data
  })
}

// 删除章节
export function deleteChapter(id) {
  return request({
    url: `/course/chapter/${id}`,
    method: 'delete'
  })
}
