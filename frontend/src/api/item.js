import request from './request'

export function getItemDetail(itemId) {
  return request.get(`/items/${itemId}`)
}

export function searchItems(params) {
  return request.get('/items/search', { params })
}

export function getRecommend(topK = 10) {
  return request.get('/recommend', { params: { top_k: topK } })
}
