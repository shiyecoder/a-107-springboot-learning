import request from '@/utils/request'

// 获取视频列表
export function getVideoList(chapterId) {
  return request({
    url: `/course/video/list/${chapterId}`,
    method: 'get'
  })
}

// 获取视频详情
export function getVideoInfo(id) {
  return request({
    url: `/course/video/${id}`,
    method: 'get'
  })
}

// 添加视频
export function addVideo(data) {
  return request({
    url: '/course/video',
    method: 'post',
    data
  })
}

// 修改视频
export function updateVideo(data) {
  return request({
    url: '/course/video',
    method: 'put',
    data
  })
}

// 删除视频
export function deleteVideo(id) {
  return request({
    url: `/course/video/${id}`,
    method: 'delete'
  })
}
