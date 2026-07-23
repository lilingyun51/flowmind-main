import request from '@/utils/request'

export function listExpertReviewTasks(query) {
  return request({
    url: '/approval-api/expert/review-tasks',
    method: 'get',
    params: query
  })
}

export function getExpertReviewTaskDetail(taskId) {
  return request({
    url: '/approval-api/expert/review-tasks/' + taskId,
    method: 'get'
  })
}

export function submitExpertReviewOpinion(taskId, data) {
  return request({
    url: '/approval-api/expert/review-tasks/' + taskId + '/submit',
    method: 'post',
    data
  })
}

export function listExpertReviewHistory(query) {
  return request({
    url: '/approval-api/expert/history',
    method: 'get',
    params: query
  })
}

export function getExpertReviewHistoryDetail(opinionId) {
  return request({
    url: '/approval-api/expert/history/' + opinionId,
    method: 'get'
  })
}
