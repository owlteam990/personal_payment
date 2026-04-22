import { createRouter, createWebHistory } from 'vue-router'
import { useMerchantStore } from '../store/merchant'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue'),
    meta: { title: '登录', public: true }
  },
  {
    path: '/',
    name: 'Pending',
    component: () => import('../views/PendingOrders.vue'),
    meta: { title: '待确认收款' }
  },
  {
    path: '/orders',
    name: 'OrderList',
    component: () => import('../views/OrderList.vue'),
    meta: { title: '历史订单' }
  },
  {
    path: '/settings',
    name: 'Settings',
    component: () => import('../views/Settings.vue'),
    meta: { title: '设置' }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 未登录跳转到登录页
router.beforeEach((to) => {
  document.title = to.meta.title || '商家管理'
  if (!to.meta.public) {
    const store = useMerchantStore()
    if (!store.token) {
      return '/login'
    }
  }
})

export default router
