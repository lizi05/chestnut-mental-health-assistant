import axios from 'axios'
import { ElMessage } from 'element-plus'

const service = axios.create({ baseURL: '/api', timeout: 150000 })
const clearLogin = () => {
  localStorage.removeItem('token')
  localStorage.removeItem('userInfo')
  if (!window.location.pathname.startsWith('/auth/')) window.location.href = '/auth/login'
}
service.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) config.headers.Authorization = 'Bearer ' + token
  return config
})
service.interceptors.response.use(response => {
  const body = response.data
  if (String(body.code) === '200') return body.data
  if (['401', 'A0230', 'A0301'].includes(String(body.code))) clearLogin()
  const error = new Error(body.msg || '请求失败')
  ElMessage.error(error.message)
  return Promise.reject(error)
}, error => {
  if (error.response?.status === 401) clearLogin()
  ElMessage.error(error.response?.data?.msg || (error.code === 'ECONNABORTED' ? '请求超时，请稍后重试' : '请求失败，请检查服务是否启动'))
  return Promise.reject(error)
})
export default service
