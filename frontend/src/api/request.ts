import axios from 'axios'
import type { Result } from '@/types'

const request = axios.create({
  baseURL: '/api/v1',
  timeout: 15000,
})

request.interceptors.request.use((config) => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

request.interceptors.response.use(
  (response) => {
    const data = response.data as Result<unknown>
    if (data.code === 401) {
      localStorage.clear()
      window.location.href = '/login'
    }
    return response
  },
  (error) => {
    return Promise.reject(error)
  }
)

export default request
