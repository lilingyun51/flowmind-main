import request from '@/utils/request'

// 查询专家评审待办列表。第一轮允许后端返回空列表或模拟数据。
export function listExpertReviewTasks(query) {
  return request({
    url: '/approval-api/expert/review-tasks',
    method: 'get',
    params: query
  })
}

// 查询专家评审任务详情。
export function getExpertReviewTaskDetail(taskId) {
  return request({
    url: '/approval-api/expert/review-tasks/' + taskId,
    method: 'get'
  })
}
