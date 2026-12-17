import axios from 'axios'
import { auth } from '../stores/auth'

// 统一请求实例：带令牌、把后端 Result 的 code≠0 转成统一报错
export const http = axios.create({ baseURL: '', timeout: 10000 })

http.interceptors.request.use((config) => {
  if (auth.token) {
    config.headers.Authorization = `Bearer ${auth.token}`
  }
  return config
})

http.interceptors.response.use(
  (resp) => {
    const result = resp.data
    if (result.code === 0) {
      return result.data
    }
    if (result.code === 401) {
      auth.logout()
      // 跳登录页（api 模块里拿不到 router 实例，用 location 跳转）
      window.location.href = '/login'
    }
    return Promise.reject(new Error(result.message || '请求失败'))
  },
  () => Promise.reject(new Error('网络异常，请稍后重试'))
)

// ---------- 认证 ----------
export const apiRegister = (data) => http.post('/api/auth/register', data)
export const apiLogin = (data) => http.post('/api/auth/login', data)

// ---------- 游客 ----------
export const apiBanners = () => http.get('/api/banners')
export const apiProducts = (params) => http.get('/api/products', { params })
export const apiProductDetail = (id) => http.get(`/api/products/${id}`)
export const apiProductReviews = (id, params) => http.get(`/api/products/${id}/reviews`, { params })
export const apiHotProducts = (limit = 4) => http.get('/api/products/hot', { params: { limit } })

// ---------- 顾客 ----------
export const apiCreateOrder = (data) => http.post('/api/orders', data)
export const apiMyOrders = (params) => http.get('/api/orders', { params })
export const apiConfirmOrder = (id) => http.put(`/api/orders/${id}/confirm`)
export const apiRecommendProducts = (limit = 4) => http.get('/api/orders/recommend', { params: { limit } })
export const apiReview = (data) => http.post('/api/reviews', data)

// ---------- 商家 ----------
export const apiAdminProducts = (params) => http.get('/api/admin/products', { params })
export const apiAdminCreateProduct = (data) => http.post('/api/admin/products', data)
export const apiAdminUpdateProduct = (id, data) => http.put(`/api/admin/products/${id}`, data)
export const apiAdminProductStatus = (id, status) => http.put(`/api/admin/products/${id}/status`, null, { params: { status } })
export const apiAdminBanners = () => http.get('/api/admin/banners')
export const apiAdminCreateBanner = (data) => http.post('/api/admin/banners', data)
export const apiAdminUpdateBanner = (id, data) => http.put(`/api/admin/banners/${id}`, data)
export const apiAdminDeleteBanner = (id) => http.delete(`/api/admin/banners/${id}`)
export const apiAdminOrders = (params) => http.get('/api/admin/orders', { params })
export const apiAdminAcceptOrder = (id) => http.put(`/api/admin/orders/${id}/accept`)
export const apiAdminUpload = (file) => {
  const form = new FormData()
  form.append('file', file)
  return http.post('/api/admin/upload', form, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}
