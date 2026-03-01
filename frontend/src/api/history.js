import request from './request'

export function getHistoryList(page = 1, size = 10) {
  return request.get('/history', { params: { page, size } })
}

export function recordHistory(itemId) {
  return request.post('/history', { itemId })
}
