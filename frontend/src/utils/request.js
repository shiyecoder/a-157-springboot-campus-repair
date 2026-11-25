import axios from 'axios'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import router from '@/router'

const request = axios.create({
  baseURL: '/api',
  timeout: 20000
})

request.interceptors.request.use(cfg => {
  const us = useUserStore()
  if (us.token) cfg.headers.Authorization = 'Bearer ' + us.token
  return cfg
})

request.interceptors.response.use(
  res => {
    const data = res.data
    if (data && typeof data === 'object' && 'code' in data) {
      if (data.code !== 200) {
        ElMessage.error(data.msg || '请求失败')
        return Promise.reject(data)
      }
      return data
    }
    return data
  },
  err => {
    if (err.response && err.response.status === 401) {
      ElMessage.error('登录已过期，请重新登录')
      const us = useUserStore()
      us.clear()
      router.push('/login')
    } else {
      ElMessage.error(err.message || '网络异常')
    }
    return Promise.reject(err)
  }
)

export default request
