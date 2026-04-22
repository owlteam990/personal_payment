import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    // 直接访问根路径时提示需要商户链接
    path: '/',
    name: 'Home',
    component: () => import('../views/NoMerchant.vue'),
    meta: { title: '收款系统' }
  },
  {
    path: '/s/:merchantId',
    name: 'ProductList',
    component: () => import('../views/ProductList.vue'),
    meta: { title: '选择商品' }
  },
  {
    path: '/s/:merchantId/product/:id',
    name: 'ProductDetail',
    component: () => import('../views/ProductDetail.vue'),
    meta: { title: '商品详情' }
  },
  {
    path: '/order/pay/:orderNo',
    name: 'OrderPay',
    component: () => import('../views/OrderPay.vue'),
    meta: { title: '扫码付款' }
  },
  {
    path: '/order/waiting/:orderNo',
    name: 'OrderWaiting',
    component: () => import('../views/OrderWaiting.vue'),
    meta: { title: '等待确认' }
  },
  {
    path: '/order/result/:orderNo',
    name: 'OrderResult',
    component: () => import('../views/OrderResult.vue'),
    meta: { title: '支付成功' }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to) => {
  document.title = to.meta.title || '收款系统'
})

export default router
