import request from './request'
import type { Result } from '@/types'
import type { Attendance, AttendanceRecord } from '@/types'

export const attendanceApi = {
  start(courseId: number, data: Partial<Attendance>) {
    return request.post<Result<Attendance>>(`/courses/${courseId}/attendances`, data)
  },
  getById(courseId: number, id: number) {
    return request.get<Result<Attendance>>(`/courses/${courseId}/attendances/${id}`)
  },
  end(courseId: number, id: number) {
    return request.put(`/courses/${courseId}/attendances/${id}/end`)
  },
  list(courseId: number) {
    return request.get<Result<Attendance[]>>(`/courses/${courseId}/attendances`)
  },
  checkIn(courseId: number, attendanceId: number, code: string) {
    return request.post<Result<AttendanceRecord>>(`/courses/${courseId}/attendances/${attendanceId}/check-in`, { code })
  },
  records(courseId: number, attendanceId: number) {
    return request.get<Result<AttendanceRecord[]>>(`/courses/${courseId}/attendances/${attendanceId}/records`)
  }
}
