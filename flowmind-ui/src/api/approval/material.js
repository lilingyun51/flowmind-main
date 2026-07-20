import request from '@/utils/request'

export function listProjectMaterials(projectId) {
  return request({
    url: '/approval-api/projects/' + projectId + '/materials',
    method: 'get'
  })
}

export function addProjectMaterial(projectId, data) {
  return request({
    url: '/approval-api/projects/' + projectId + '/materials',
    method: 'post',
    data
  })
}
