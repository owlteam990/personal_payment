import axios from 'axios'
import { showToast } from 'vant'
import { useMerchantStore } from '../store/merchant'
import router from '../router'

const request = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '/api',
  timeout: 10000
})

request.interceptors.request.use((config) => {
  const store = useMerchantStore()
  if (store.token) {
    config.headers.Authorization = `Bearer ${store.token}`
  }
  return config
})

request.interceptors.response.use(
  (res) => {
    const data = res.data
    if (data.code !== 0) {
      showToast(data.message || '请求失败')
      return Promise.reject(new Error(data.message))
    }
    return data
  },
  (err) => {
    if (err.response?.status === 401) {
      useMerchantStore().logout()
      router.push('/login')
      return Promise.reject(err)
    }
    showToast('网络异常，请稍后重试')
    return Promise.reject(err)
  }
)

export default request

/**
 * 查询待确认订单列表
 */
export function getPendingOrders() {
  return request.get('/merchant/order/pending')
}

/**
 * 确认收款
 */
export function confirmOrder(orderNo) {
  return request.post(`/merchant/order/${orderNo}/confirm`)
}

/**
 * 关闭订单
 */
export function closeOrder(orderNo) {
  return request.post(`/merchant/order/${orderNo}/close`)
}

/**
 * 查询历史订单
 */
export function getOrders(params) {
  return request.get('/merchant/order/list', { params })
}
