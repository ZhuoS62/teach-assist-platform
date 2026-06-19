import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { authApi } from '@/api/auth'
import type { LoginRequest } from '@/types'

export const useAuthStore = defineStore('auth', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userId = ref(Number(localStorage.getItem('userId')) || 0)
  const realName = ref(localStorage.getItem('realName') || '')
  const role = ref(localStorage.getItem('role') || '')

  const isLoggedIn = computed(() => !!token.value)
  const isTeacher = computed(() => role.value === 'TEACHER')
  const isStudent = computed(() => role.value === 'STUDENT')

  async function login(data: LoginRequest) {
    const res = await authApi.login(data)
    if (res.data.code === 200) {
      const d = res.data.data
      token.value = d.token
      userId.value = d.userId
      realName.value = d.realName
      role.value = d.role
      localStorage.setItem('token', d.token)
      localStorage.setItem('userId', String(d.userId))
      localStorage.setItem('realName', d.realName)
      localStorage.setItem('role', d.role)
    }
    return res.data
  }

  async function register(data: Record<string, unknown>) {
    return authApi.register(data as never)
  }

  function logout() {
    token.value = ''
    userId.value = 0
    realName.value = ''
    role.value = ''
    localStorage.clear()
  }

  return { token, userId, realName, role, isLoggedIn, isTeacher, isStudent, login, register, logout }
})
