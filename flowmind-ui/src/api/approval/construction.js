import request from '@/utils/request'

const baseUrl = '/approval-api/construction/projects'

export function listConstructionProjects(query) {
  return request({
    url: baseUrl,
    method: 'get',
    params: query
  })
}

export function getConstructionProject(projectId) {
  return request({
    url: baseUrl + '/' + projectId,
    method: 'get'
  })
}

export function addConstructionProject(data) {
  return request({
    url: baseUrl,
    method: 'post',
    data
  })
}
