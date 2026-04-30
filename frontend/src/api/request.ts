import axios, { type AxiosInstance, type InternalAxiosRequestConfig, type AxiosResponse } from 'axios'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '@/stores/auth'
import router from '@/router'

const request: AxiosInstance = axios.create({
  baseURL: '/api',
  timeout: 30000
})

request.interceptors.request.use(
  (config: InternalAxiosRequestConfig) => {
    const auth = useAuthStore()
    if (auth.token && config.headers) {
      config.headers.Authorization = `Bearer ${auth.token}`
    }
    return config
  },
  (error) => Promise.reject(error)
)

request.interceptors.response.use(
  (response: AxiosResponse) => {
    const data = response.data
    if (data && typeof data === 'object' && 'code' in data) {
      if (data.code === 0 || data.code === 200) {
        return data.data
      }
      if (data.code === 401 || data.code === 1004 || data.code === 1005) {
        useAuthStore().logout()
        router.push({ name: 'Login', query: { redirect: router.currentRoute.value.fullPath } })
      }
      ElMessage.error(data.message || '请求失败')
      return Promise.reject(new Error(data.message || 'Error'))
    }
    return data
  },
  (error) => {
    const status = error?.response?.status
    if (status === 401) {
      useAuthStore().logout()
      router.push({ name: 'Login' })
    }
    ElMessage.error(error?.response?.data?.message || error?.message || '网络错误')
    return Promise.reject(error)
  }
)

export default request
