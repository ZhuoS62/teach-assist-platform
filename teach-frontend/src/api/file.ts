import request from './request'
import type { Result } from '@/types'

export const fileApi = {
  upload(file: File) {
    const formData = new FormData()
    formData.append('file', file)
    return request.post<Result<string>>('/files/upload', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
  },
  downloadUrl(filename: string) {
    return `/api/v1/files/${filename}`
  }
}
