import request from '@/utils/request'

export function submitProject(projectId, data) {
  return request({
    url: `/approval-api/projects/${projectId}/submit`,
    method: 'post',
    data
  })
}

export function submitProjectCorrection(projectId, data) {
  return request({
    url: `/approval-api/projects/${projectId}/correction`,
    method: 'post',
    data
  })
}

export function acceptProject(projectId, data) {
  return request({
    url: `/approval-api/management/projects/${projectId}/accept`,
    method: 'post',
    data
  })
}

export function getManagementProjectDetail(projectId) {
  return request({
    url: `/approval-api/management/projects/${projectId}/detail`,
    method: 'get'
  })
}

export function startExpertReview(projectId, data) {
  return request({
    url: `/approval-api/management/projects/${projectId}/expert-review/start`,
    method: 'post',
    data
  })
}

export function submitReviewSummary(projectId, data) {
  return request({
    url: `/approval-api/management/projects/${projectId}/review-summary`,
    method: 'post',
    data
  })
}

export function listProjectOpinions(projectId, params) {
  return request({
    url: `/approval-api/management/projects/${projectId}/opinions`,
    method: 'get',
    params
  })
}

export function returnProject(projectId, data) {
  return request({
    url: `/approval-api/management/projects/${projectId}/return`,
    method: 'post',
    data
  })
}

export function submitManagementDecision(projectId, data) {
  return request({
    url: `/approval-api/management/projects/${projectId}/decision`,
    method: 'post',
    data
  })
}

export function submitExpertOpinion(taskId, data) {
  return request({
    url: `/approval-api/expert/review-tasks/${taskId}/submit`,
    method: 'post',
    data
  })
}

export function claimApprovalTask(taskId) {
  return request({
    url: `/approval-api/workflow/tasks/${taskId}/claim`,
    method: 'post'
  })
}

export function listApprovalTodo(query) {
  return request({
    url: '/approval-api/workflow/todo',
    method: 'get',
    params: query
  })
}

export function listManagementTodos(query) {
  return request({
    url: '/approval-api/management/todos',
    method: 'get',
    params: query
  })
}

export function listApprovalClaim(query) {
  return request({
    url: '/approval-api/workflow/claim',
    method: 'get',
    params: query
  })
}

export function listApprovalDone(query) {
  return request({
    url: '/approval-api/workflow/done',
    method: 'get',
    params: query
  })
}
