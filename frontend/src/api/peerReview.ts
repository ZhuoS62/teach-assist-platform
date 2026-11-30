import request from './request'
import type { Result } from '@/types'
import type { PeerReview } from '@/types'

export const peerReviewApi = {
  assign(homeworkId: number) {
    return request.post(`/homeworks/${homeworkId}/peer-reviews/assign`)
  },
  list(homeworkId: number) {
    return request.get<Result<PeerReview[]>>(`/homeworks/${homeworkId}/peer-reviews`)
  },
  myReviews(homeworkId: number) {
    return request.get<Result<PeerReview[]>>(`/homeworks/${homeworkId}/peer-reviews/my`)
  },
  submitReview(homeworkId: number, reviewId: number, data: Partial<PeerReview>) {
    return request.put<Result<PeerReview>>(`/homeworks/${homeworkId}/peer-reviews/${reviewId}`, data)
  }
}
