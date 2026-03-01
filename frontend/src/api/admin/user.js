import request from '../request'

export function getUserList(params) {
  return request.get('/admin/users', { params })
}

export function updateUserStatus(userId, status) {
  return request.put(`/admin/users/${userId}/status`, { status })
}
