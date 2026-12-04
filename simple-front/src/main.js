import { createApp } from 'vue'
import App from './App.vue'
import axios from 'axios'
import router from './router'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'

// 请求拦截：每次请求自动带上token
axios.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) {
    // 后端Filter识别这个Header
    config.headers.Authorization = 'Bearer ' + token
  }
  return config
})

// 响应拦截：401 未授权，清token跳登录
axios.interceptors.response.use(
  res => res,
  err => {
    if (err.response?.status === 401) {
      // token无效/过期，清除本地
      localStorage.removeItem('token')
      // 跳转到登录页
      location.href = '/login'
    }
    return Promise.reject(err)
  }
)

const app = createApp(App)
// app.config.globalProperties.$http = axios
app.use(router)
app.use(ElementPlus)
// 走 vite 代理，无需写死后端地址（见 vite.config.mjs 中的 /api 代理）
app.mount('#app')
