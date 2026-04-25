import axios from 'axios'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '../stores/auth'

const request = axios.create({
  baseURL: 'http://127.0.0.1:8080/api',
  timeout: 12000
})

request.interceptors.request.use((config) => {
  const auth = useAuthStore()
  if (auth.token) {
    config.headers.Authorization = `Bearer ${auth.token}`
  }
  return config
})

request.interceptors.response.use(
  (response) => {
    const data = response.data
    if (data.code !== 0) {
      ElMessage.error(data.message || 'request failed')
      return Promise.reject(new Error(data.message || 'request failed'))
    }
    return data.data
  },
  (error) => {
    const status = error.response?.status
    const message = error.response?.data?.message || error.message || 'network error'

    if (status === 401) {
      const auth = useAuthStore()
      auth.clear()
      ElMessage.error('登录状态已失效，请重新登录')
      if (window.location.pathname !== '/login') {
        window.location.href = '/login'
      }
      return Promise.reject(error)
    }

    if (status === 403) {
      ElMessage.error(message || 'access denied')
      return Promise.reject(error)
    }

    ElMessage.error(message)
    return Promise.reject(error)
  }
)

export default request
