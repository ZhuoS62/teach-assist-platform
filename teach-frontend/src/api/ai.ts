import request from './request'

export const aiApi = {
  chat(data: { question: string; courseId?: number }) {
    return request.post('/ai/chat', data)
  },
  history(courseId?: number) {
    return request.get('/ai/history', { params: { courseId } })
  },
}
