import axios from 'axios'
import { showToast } from 'vant'

const request = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '/api',
  timeout: 10000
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
    showToast('网络异常，请稍后重试')
    return Promise.reject(err)
  }
)

/**
 * 查询指定商户的上架商品列表
 */
export function getProducts(merchantId) {
  return request.get(`/m/${merchantId}/product/list`)
}

/**
 * 创建订单
 */
export function createOrder(merchantId, data) {
  return request.post(`/m/${merchantId}/order/create`, data)
}

/**
 * 查询订单状态
 */
export function getOrderStatus(orderNo) {
  return request.get(`/order/${orderNo}/status`)
}

/**
 * 获取支付页数据（直接访问 payUrl 时补全二维码和金额）
 */
export function getPayInfo(orderNo) {
  return request.get(`/order/${orderNo}/pay-info`)
}

/**
 * 买家提交支付凭证（我已完成付款）
 */
export function submitPayment(orderNo) {
  return request.post(`/order/${orderNo}/submit`)
}
