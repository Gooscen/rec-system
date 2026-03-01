import request from './request'

export function getReviewList(itemId, page = 1, size = 10) {
  return request.get('/reviews', { params: { itemId, page, size } })
}

export function getMyReviews(page = 1, size = 10) {
  return request.get('/reviews/my', { params: { page, size } })
}

export function submitReview(data) {
  return request.post('/reviews', data)
}
