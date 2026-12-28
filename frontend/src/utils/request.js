/**
 * Axios 请求封装
 * 统一处理后端交互：
 * - baseURL 固定为 /api，由 vite 代理转发到后端 8080；
 * - 请求拦截器自动携带 token；
 * - 响应拦截器统一提示错误、识别业务码 401 时清理登录态并跳回登录页。
 * 页面中通过 `import request from '@/utils/request'` 使用。
 */
import axios from 'axios'
import { message } from 'ant-design-vue'
import router from '@/router'

// 创建axios实例
const request = axios.create({
  baseURL: '/api',
  timeout: 15000
})

// 请求拦截器：为每个请求附加身份凭证
request.interceptors.request.use(
  config => {
    // 获取token
    const token = localStorage.getItem('token')
    // 后端识别 Bearer 格式，未登录时则不带该请求头
    if (token) {
      config.headers['Authorization'] = 'Bearer ' + token
    }
    return config
  },
  error => {
    console.error('请求错误：', error)
    return Promise.reject(error)
  }
)

// 响应拦截器：拆分「HTTP 层错误」与「业务层错误码」两种情况的处理
request.interceptors.response.use(
  response => {
    const res = response.data
    
    // 如果返回的状态码不是200，说明有错误
    if (res.code && res.code !== 200) {
      message.error(res.message || '请求失败')
      
      // 401: 未登录或token过期
      // 清掉本地登录信息并跳转登录页，避免后续请求继续失败
      if (res.code === 401) {
        localStorage.removeItem('token')
        localStorage.removeItem('user')
        router.push('/login')
      }
      
      return Promise.reject(new Error(res.message || '请求失败'))
    }
    
    // 业务成功：直接返回后端响应体，页面中用 res.data 取值
    return res
  },
  error => {
    console.error('响应错误：', error)
    
    // HTTP 状态码非 2xx 时，按状态码给出对应的中文提示
    if (error.response) {
      const { status, data } = error.response
      
      // 401：token 失效，需重新登录
      if (status === 401) {
        message.error('未登录或登录已过期，请重新登录')
        localStorage.removeItem('token')
        localStorage.removeItem('user')
        router.push('/login')
      } else if (status === 403) {
        message.error('没有权限访问')
      } else if (status === 404) {
        message.error('请求的资源不存在')
      } else if (status === 500) {
        message.error(data?.message || '服务器错误')
      } else {
        message.error(data?.message || '请求失败')
      }
    } else if (error.message.includes('timeout')) {
      // 未收到响应：区分超时与断网
      message.error('请求超时，请稍后重试')
    } else if (error.message.includes('Network Error')) {
      message.error('网络连接失败，请检查网络')
    } else {
      message.error('请求失败')
    }
    
    return Promise.reject(error)
  }
)

export default request

