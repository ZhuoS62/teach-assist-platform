import request from './request'
import type { Result } from '@/types'
import type { LoginRequest, LoginResponse, User } from '@/types'

export const authApi = {
  login(data: LoginRequest) {
    return request.post<Result<LoginResponse>>('/auth/login', data)
  },
  register(data: Partial<User> & { password: string }) {
    return request.post<Result<User>>('/auth/register', data)
  },
  getMe() {
    return request.get<Result<User>>('/auth/me')
  },
  changePassword(oldPassword: string, newPassword: string) {
    return request.put('/auth/password', null, { params: { oldPassword, newPassword } })
  }
}
