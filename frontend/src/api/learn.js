import request from '@/utils/request'

export function getLearnRecord(params) {
  return request({
    url: '/learn/record',
    method: 'get',
    params
  })
}

export function updateProgress(data) {
  return request({
    url: '/learn/progress',
    method: 'post',
    data
  })
}

export function getCollections(params) {
  return request({
    url: '/learn/collection',
    method: 'get',
    params
  })
}

export function collectCourse(courseId) {
  return request({
    url: `/learn/collect/${courseId}`,
    method: 'post'
  })
}

export function cancelCollect(courseId) {
  return request({
    url: `/learn/collect/${courseId}`,
    method: 'delete'
  })
}








