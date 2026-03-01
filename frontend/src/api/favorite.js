import request from './request'

export function getFavoriteList(page = 1, size = 10) {
  return request.get('/favorites', { params: { page, size } })
}

export function addFavorite(itemId) {
  return request.post('/favorites', { itemId })
}

export function removeFavorite(itemId) {
  return request.delete('/favorites', { params: { itemId } })
}

export function checkFavorite(itemId) {
  return request.get('/favorites/check', { params: { itemId } })
}
