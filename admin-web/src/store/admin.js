import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { adminApi } from '../api'

export const useAdminStore = defineStore('admin', () => {
  const token = ref(localStorage.getItem('admin_token') || '')
  const role = ref(localStorage.getItem('admin_role') || '')
  const displayName = ref(localStorage.getItem('admin_display_name') || '')
  const merchantId = ref(localStorage.getItem('admin_merchant_id') ? Number(localStorage.getItem('admin_merchant_id')) : null)

  const isAdmin = computed(() => role.value === 'ADMIN')

  async function login(username, password) {
    const res = await adminApi.login({ username, password })
    const data = res.data
    token.value = data.token
    role.value = data.role
    displayName.value = data.displayName || username
    merchantId.value = data.merchantId || null
    localStorage.setItem('admin_token', token.value)
    localStorage.setItem('admin_role', role.value)
    localStorage.setItem('admin_display_name', displayName.value)
    if (data.merchantId) {
      localStorage.setItem('admin_merchant_id', String(data.merchantId))
    } else {
      localStorage.removeItem('admin_merchant_id')
    }
  }

  function logout() {
    token.value = ''
    role.value = ''
    displayName.value = ''
    merchantId.value = null
    localStorage.removeItem('admin_token')
    localStorage.removeItem('admin_role')
    localStorage.removeItem('admin_display_name')
    localStorage.removeItem('admin_merchant_id')
  }

  return { token, role, displayName, merchantId, isAdmin, login, logout }
})
