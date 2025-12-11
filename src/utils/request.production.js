import axios from 'axios'
import { Message } from 'element-ui'

// 创建axios实例
const service = axios.create({
  // Ubuntu部署时使用 '/api' 让Nginx处理反向代理
  // 开发环境使用 'http://localhost:8080'
  baseURL: process.env.NODE_ENV === 'production' ? '/api' : 'http://localhost:8080',
  timeout: 15000, // 请求超时时间
  withCredentials: true // 支持跨域携带cookie
})

// 请求拦截器
service.interceptors.request.use(
  config => {
    // 从localStorage获取token
    const token = localStorage.getItem('adminToken')
    if (token) {
      config.headers['token'] = token
    }
    return config
  },
  error => {
    console.error('请求错误:', error)
    return Promise.reject(error)
  }
)

// 响应拦截器
service.interceptors.response.use(
  response => {
    const res = response.data
    
    // 根据code判断请求结果
    if (res.code === 1) {
      return res
    } else if (res.code === 0) {
      Message.error(res.msg || '请求失败')
      return Promise.reject(new Error(res.msg || '请求失败'))
    } else {
      return res
    }
  },
  error => {
    console.error('响应错误:', error)
    
    if (error.response) {
      switch (error.response.status) {
        case 401:
          Message.error('登录已过期，请重新登录')
          localStorage.removeItem('adminToken')
          localStorage.removeItem('adminUsername')
          localStorage.removeItem('role')
          window.location.href = '/admin-login.html'
          break
        case 403:
          Message.error('没有权限访问')
          break
        case 404:
          Message.error('请求的资源不存在')
          break
        case 500:
          Message.error('服务器错误')
          break
        case 502:
          Message.error('网关错误，后端服务可能未启动')
          break
        case 504:
          Message.error('网关超时')
          break
        default:
          Message.error(error.response.data.msg || '请求失败')
      }
    } else if (error.request) {
      Message.error('网络错误，无法连接到服务器')
    } else {
      Message.error('请求配置错误')
    }
    
    return Promise.reject(error)
  }
)

export default service
