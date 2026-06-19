import request from './request'
import type { Result, Courseware, PageResult } from '@/types'

export const coursewareApi = {
  upload(courseId: number, data: Partial<Courseware>) {
    return request.post<Result<Courseware>>(`/courses/${courseId}/coursewares`, data)
  },
  getById(courseId: number, id: number) {
    return request.get<Result<Courseware>>(`/courses/${courseId}/coursewares/${id}`)
  },
  pageByCourse(courseId: number, page: number, size: number) {
    return request.get<Result<PageResult<Courseware>>>(`/courses/${courseId}/coursewares`, { params: { page, size } })
  },
  delete(courseId: number, id: number) {
    return request.delete(`/courses/${courseId}/coursewares/${id}`)
  }
}
