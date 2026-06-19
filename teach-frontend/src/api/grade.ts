import request from './request'
import type { Result } from '@/types'
import type { Grade } from '@/types'

export const gradeApi = {
  calculate(courseId: number) {
    return request.post(`/courses/${courseId}/grades/calculate`)
  },
  listByCourse(courseId: number) {
    return request.get<Result<Grade[]>>(`/courses/${courseId}/grades`)
  },
  myGrade(courseId: number) {
    return request.get<Result<Grade>>(`/courses/${courseId}/grades/my`)
  }
}
