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

export function updateConstructionProject(projectId, data) {
  return request({
    url: baseUrl + '/' + projectId,
    method: 'put',
    data
  })
}

export function submitConstructionProject(projectId, data) {
  return request({
    url: baseUrl + '/' + projectId + '/submit',
    method: 'post',
    data
  })
}

export function listConstructionNotices(query) {
  return request({
    url: '/approval-api/construction/notices',
    method: 'get',
    params: query
  })
}

export function readConstructionNotice(noticeId) {
  return request({
    url: '/approval-api/construction/notices/' + noticeId + '/read',
    method: 'put'
  })
}

export function listConstructionDocuments(query) {
  return request({
    url: '/approval-api/construction/documents',
    method: 'get',
    params: query
  })
}
