import request from './request'
import type { Result, Video, PageResult } from '@/types'

export const videoApi = {
  upload(courseId: number, data: Partial<Video>) {
    return request.post<Result<Video>>(`/courses/${courseId}/videos`, data)
  },
  getById(id: number) {
    return request.get<Result<Video>>(`/courses/0/videos/${id}`)
  },
  pageByCourse(courseId: number, page: number, size: number) {
    return request.get<Result<PageResult<Video>>>(`/courses/${courseId}/videos`, { params: { page, size } })
  },
  delete(courseId: number, id: number) {
    return request.delete(`/courses/${courseId}/videos/${id}`)
  }
}
