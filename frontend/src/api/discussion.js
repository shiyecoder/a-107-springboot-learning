import request from '@/utils/request'

export function getDiscussionList(params) {
  return request({
    url: '/discussion/list',
    method: 'get',
    params
  })
}

export function getDiscussionDetail(id) {
  return request({
    url: `/discussion/detail/${id}`,
    method: 'get'
  })
}

export function addDiscussion(data) {
  return request({
    url: '/discussion',
    method: 'post',
    data
  })
}

export function updateDiscussion(data) {
  return request({
    url: '/discussion',
    method: 'put',
    data
  })
}

export function deleteDiscussion(id) {
  return request({
    url: `/discussion/${id}`,
    method: 'delete'
  })
}

export function setTop(id, isTop) {
  return request({
    url: `/discussion/top/${id}/${isTop}`,
    method: 'put'
  })
}

export function setEssence(id, isEssence) {
  return request({
    url: `/discussion/essence/${id}/${isEssence}`,
    method: 'put'
  })
}

export function addComment(data) {
  return request({
    url: '/discussion/comment',
    method: 'post',
    data
  })
}

export function deleteComment(id) {
  return request({
    url: `/discussion/comment/${id}`,
    method: 'delete'
  })
}

export function likeComment(id) {
  return request({
    url: `/discussion/comment/like/${id}`,
    method: 'post'
  })
}








