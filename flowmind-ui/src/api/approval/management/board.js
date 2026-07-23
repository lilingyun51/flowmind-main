import request from '@/utils/request'

export function getManagementBoard() {
  return request({
    url: '/approval-api/management/board',
    method: 'get'
  })
}

export function getManagementStatistics() {
  return request({
    url: '/approval-api/management/statistics',
    method: 'get'
  })
}

export function exportManagementStatistics() {
  return request({
    url: '/approval-api/management/statistics/export',
    method: 'get'
  })
}
