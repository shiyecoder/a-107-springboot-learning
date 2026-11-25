import request from '@/utils/request'

// 获取课程资料列表
export function getMaterialList(courseId) {
  return request({
    url: `/course/material/list/${courseId}`,
    method: 'get'
  })
}

// 新增课程资料
export function addMaterial(data) {
  return request({
    url: '/course/material',
    method: 'post',
    data
  })
}

// 删除课程资料
export function deleteMaterial(id) {
  return request({
    url: `/course/material/${id}`,
    method: 'delete'
  })
}

// 生成下载地址
export function getMaterialDownloadUrl(id) {
  return `/api/course/material/download/${id}`
}
