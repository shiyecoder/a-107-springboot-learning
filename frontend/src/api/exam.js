import request from '@/utils/request'

export function getExamList(params) {
  return request({
    url: '/exam/list',
    method: 'get',
    params
  })
}

export function getExamDetail(id) {
  return request({
    url: `/exam/${id}`,
    method: 'get'
  })
}

export function addExam(data) {
  return request({
    url: '/exam',
    method: 'post',
    data
  })
}

export function updateExam(data) {
  return request({
    url: '/exam',
    method: 'put',
    data
  })
}

export function deleteExam(id) {
  return request({
    url: `/exam/${id}`,
    method: 'delete'
  })
}

export function publishExam(id) {
  return request({
    url: `/exam/publish/${id}`,
    method: 'put'
  })
}

export function endExam(id) {
  return request({
    url: `/exam/end/${id}`,
    method: 'put'
  })
}

export function setExamQuestions(data) {
  return request({
    url: '/exam/questions',
    method: 'post',
    data
  })
}

export function startExam(examId) {
  return request({
    url: `/exam/start/${examId}`,
    method: 'post'
  })
}

export function submitExam(data) {
  return request({
    url: '/exam/submit',
    method: 'post',
    data
  })
}

export function getExamRecords(params) {
  return request({
    url: '/exam/record',
    method: 'get',
    params
  })
}

// 题库
export function getQuestionList(params) {
  return request({
    url: '/exam/question/list',
    method: 'get',
    params
  })
}

export function getQuestionDetail(id) {
  return request({
    url: `/exam/question/${id}`,
    method: 'get'
  })
}

export function addQuestion(data) {
  return request({
    url: '/exam/question',
    method: 'post',
    data
  })
}

export function updateQuestion(data) {
  return request({
    url: '/exam/question',
    method: 'put',
    data
  })
}

export function deleteQuestion(id) {
  return request({
    url: `/exam/question/${id}`,
    method: 'delete'
  })
}








