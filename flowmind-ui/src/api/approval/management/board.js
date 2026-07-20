import request from '@/utils/request'

export function getManagementBoard() {
  return request({
    url: '/approval-api/management/board',
    method: 'get'
  })
}
