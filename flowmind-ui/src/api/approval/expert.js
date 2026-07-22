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
    url: '/approval-api/expert/review-tasks/' + taskId + '/opinion',
    method: 'post',
    data
  })
}
