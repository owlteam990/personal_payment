import { defineStore } from 'pinia'
import { ref } from 'vue'
import { login as loginApi } from '../api/auth'

export const useMerchantStore = defineStore('merchant', () => {
  const token = ref(localStorage.getItem('merchant_token') || '')
  const username = ref(localStorage.getItem('merchant_username') || '')
  const merchantName = ref(localStorage.getItem('merchant_name') || '')

  /**
   * 登录，成功后持久化 token 和账号信息
   */
  async function login(user, password) {
    const res = await loginApi(user, password)
    const data = res.data
    token.value = data.token
    username.value = user
    merchantName.value = data.merchantName || user
    localStorage.setItem('merchant_token', token.value)
    localStorage.setItem('merchant_username', username.value)
    localStorage.setItem('merchant_name', merchantName.value)
  }

  /**
   * 退出登录，清除所有本地状态
   */
  function logout() {
    token.value = ''
    username.value = ''
    merchantName.value = ''
    localStorage.removeItem('merchant_token')
    localStorage.removeItem('merchant_username')
    localStorage.removeItem('merchant_name')
  }

  return { token, username, merchantName, login, logout }
})
