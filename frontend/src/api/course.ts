import request from './request'
import type { Result } from '@/types'
import type { Course, PageResult } from '@/types'

export const courseApi = {
  create(data: Partial<Course>) {
    return request.post<Result<Course>>('/courses', data)
  },
  update(id: number, data: Partial<Course>) {
    return request.put<Result<Course>>(`/courses/${id}`, data)
  },
  delete(id: number) {
    return request.delete(`/courses/${id}`)
  },
  getById(id: number) {
    return request.get<Result<Course>>(`/courses/${id}`)
  },
  page(page: number, size: number, teacherId?: number) {
    return request.get<Result<PageResult<Course>>>('/courses', { params: { page, size, teacherId } })
  },
  myTeach() {
    return request.get<Result<Course[]>>('/courses/my-teach')
  },
  myLearn() {
    return request.get<Result<Course[]>>('/courses/my-learn')
  },
  join(courseId: number) {
    return request.post(`/courses/${courseId}/join`)
  }
}
