import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '../router'

const request = axios.create({
  baseURL: '/api',
  timeout: 10000
})

request.interceptors.request.use((config) => {
  const token = localStorage.getItem('admin_token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  // 过滤掉值为 null / undefined 的查询参数，避免后端收到 "null"/"undefined" 字符串
  if (config.params) {
    const cleaned = {}
    for (const [k, v] of Object.entries(config.params)) {
      if (v != null) cleaned[k] = v
    }
    config.params = cleaned
  }
  return config
})

request.interceptors.response.use(
  (res) => {
    const data = res.data
    if (data.code !== 0) {
      ElMessage.error(data.message || '请求失败')
      return Promise.reject(new Error(data.message))
    }
    return data
  },
  (err) => {
    if (err.response?.status === 401) {
      localStorage.removeItem('admin_token')
      router.push('/login')
      return Promise.reject(err)
    }
    ElMessage.error('网络异常，请稍后重试')
    return Promise.reject(err)
  }
)

export default request

// 缓存公共配置，避免重复请求
let _publicConfig = null
export async function getPublicConfig() {
  if (!_publicConfig) {
    const res = await request.get('/config/public')
    _publicConfig = res.data
  }
  return _publicConfig
}

export const adminApi = {
  login: (data) => request.post('/auth/login', data),

  // 商户管理（仅 Admin）
  getMerchants: () => request.get('/admin/merchant/list'),
  saveMerchant: (data) => request.post('/admin/merchant/save', data),
  toggleMerchant: (id, enabled) => request.post(`/admin/merchant/${id}/toggle`, { enabled }),
  resetMerchantPassword: (id, password) => request.post(`/admin/merchant/${id}/reset-password`, { password }),
  getMerchantCredentials: (id) => request.get(`/admin/merchant/${id}/credentials`),
  resetMerchantSecret: (id) => request.post(`/admin/merchant/${id}/reset-secret`),

  // 订单（merchantId 为 Admin 专用参数，商户登录时不传）
  getOrders: (params) => request.get('/merchant/order/list', { params }),
  getPendingOrders: (merchantId) => request.get('/merchant/order/pending', { params: { merchantId } }),
  getOrderStats: (params) => request.get('/merchant/order/stats', { params }),
  confirmOrder: (orderNo) => request.post(`/merchant/order/${orderNo}/confirm`),
  closeOrder: (orderNo) => request.post(`/merchant/order/${orderNo}/close`),

  // 商品
  getProducts: (merchantId) => request.get('/admin/product/list', { params: { merchantId } }),
  saveProduct: (data) => request.post('/admin/product/save', data),
  toggleProduct: (id, status) => request.post(`/admin/product/${id}/status`, { status }),

  // 卡密
  getCardKeys: (params) => request.get('/admin/card-key/list', { params }),
  importCardKeys: (data) => request.post('/admin/card-key/import', data),

  // 收款码
  getPaymentCodes: (merchantId) => request.get('/admin/payment-code/list', { params: { merchantId } }),
  uploadPaymentCode: (formData) => request.post('/admin/payment-code/upload', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  }),
  togglePaymentCode: (id, enabled) => request.post(`/admin/payment-code/${id}/toggle`, { enabled }),
  updatePaymentCodeWeight: (id, weight) => request.post(`/admin/payment-code/${id}/weight`, { weight }),
  deletePaymentCode: (id) => request.delete(`/admin/payment-code/${id}`),

  // 通知配置
  getNotifyConfig: () => request.get('/admin/notify-config'),
  saveFeishuConfig: (data) => request.post('/admin/notify-config/feishu', data),
  saveTelegramConfig: (data) => request.post('/admin/notify-config/telegram', data),
  testFeishu: () => request.post('/admin/notify-config/feishu/test'),
  testTelegram: () => request.post('/admin/notify-config/telegram/test')
}
