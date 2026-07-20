import request from '@/utils/request'

export function listTemplates(query) {
  return request({
    url: '/approval-api/templates',
    method: 'get',
    params: query
  })
}

export function addTemplate(data) {
  return request({
    url: '/approval-api/templates',
    method: 'post',
    data
  })
}
