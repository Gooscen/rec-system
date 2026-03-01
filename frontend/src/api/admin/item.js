import request from '../request'

export function getItemList(params) {
  return request.get('/admin/items', { params })
}

export function createItem(data) {
  return request.post('/admin/items', data)
}

export function updateItem(itemId, data) {
  return request.put(`/admin/items/${itemId}`, data)
}

export function updateItemStatus(itemId, isActive) {
  return request.put(`/admin/items/${itemId}/status`, { isActive })
}
