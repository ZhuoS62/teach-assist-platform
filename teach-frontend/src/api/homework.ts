import request from './request'
import type { Result } from '@/types'
import type { Homework, HomeworkSubmission, PageResult } from '@/types'

export const homeworkApi = {
  publish(courseId: number, data: Partial<Homework>) {
    return request.post<Result<Homework>>(`/courses/${courseId}/homeworks`, data)
  },
  getById(id: number) {
    return request.get<Result<Homework>>(`/homeworks/${id}`)
  },
  pageByCourse(courseId: number, page: number, size: number) {
    return request.get<Result<PageResult<Homework>>>(`/courses/${courseId}/homeworks`, { params: { page, size } })
  },
  delete(id: number) {
    return request.delete(`/homeworks/${id}`)
  },
  submit(homeworkId: number, data: Partial<HomeworkSubmission>) {
    return request.post<Result<HomeworkSubmission>>(`/homeworks/${homeworkId}/submissions`, data)
  },
  submissions(homeworkId: number, page: number, size: number) {
    return request.get<Result<PageResult<HomeworkSubmission>>>(`/homeworks/${homeworkId}/submissions`, { params: { page, size } })
  },
  mySubmissions(courseId: number) {
    return request.get<Result<HomeworkSubmission[]>>(`/courses/${courseId}/my-submissions`)
  }
}
