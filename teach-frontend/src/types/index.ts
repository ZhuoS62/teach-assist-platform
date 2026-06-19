// API统一响应
export interface Result<T> {
  code: number
  message: string
  data: T
  timestamp: number
}

// 分页结果
export interface PageResult<T> {
  total: number
  page: number
  size: number
  records: T[]
}

// 用户
export interface User {
  id: number
  username: string
  realName: string
  role: 'TEACHER' | 'STUDENT'
  email?: string
  phone?: string
  avatar?: string
  status: number
  createTime: string
}

// 登录请求/响应
export interface LoginRequest {
  username: string
  password: string
}

export interface LoginResponse {
  token: string
  userId: number
  realName: string
  role: string
}

// 课程
export interface Course {
  id: number
  name: string
  description: string
  teacherId: number
  coverImage?: string
  term: string
  status: number
  createTime: string
}

// 视频
export interface Video {
  id: number
  courseId: number
  title: string
  description: string
  url: string
  duration: number
  sortOrder: number
  createTime: string
}

// 课件
export interface Courseware {
  id: number
  courseId: number
  title: string
  description: string
  fileUrl: string
  fileType: string
  fileSize: number
  createTime: string
}

// 作业
export interface Homework {
  id: number
  courseId: number
  title: string
  description: string
  attachmentUrl?: string
  deadline?: string
  enablePeerReview: number
  createTime: string
}

// 作业提交
export interface HomeworkSubmission {
  id: number
  homeworkId: number
  studentId: number
  attachmentUrl?: string
  comment?: string
  submitTime: string
  score?: number
  status: number
}

// 签到
export interface Attendance {
  id: number
  courseId: number
  teacherId: number
  code: string
  startTime: string
  endTime?: string
  status: number
}

// 签到记录
export interface AttendanceRecord {
  id: number
  attendanceId: number
  studentId: number
  studentName?: string
  checkTime: string
  status: string
}

// 互改
export interface PeerReview {
  id: number
  homeworkId: number
  reviewerId: number
  revieweeId: number
  submissionId: number
  score?: number
  comment?: string
  reviewTime?: string
}

// 成绩
export interface Grade {
  id: number
  studentId: number
  studentName?: string
  courseId: number
  homeworkScoreAvg: number
  attendanceRate: number
  finalScore: number
}
