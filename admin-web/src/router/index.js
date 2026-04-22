import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue'),
    meta: { title: '登录', public: true }
  },
  {
    path: '/',
    redirect: '/dashboard'
  },
  {
    path: '/',
    component: () => import('../views/Layout.vue'),
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('../views/Dashboard.vue'),
        meta: { title: '数据概览' }
      },
      {
        path: 'orders',
        name: 'Orders',
        component: () => import('../views/Orders.vue'),
        meta: { title: '订单管理' }
      },
      {
        path: 'products',
        name: 'Products',
        component: () => import('../views/Products.vue'),
        meta: { title: '商品管理' }
      },
      {
        path: 'card-keys',
        name: 'CardKeys',
        component: () => import('../views/CardKeys.vue'),
        meta: { title: '卡密管理' }
      },
      {
        path: 'payment-codes',
        name: 'PaymentCodes',
        component: () => import('../views/PaymentCodes.vue'),
        meta: { title: '收款码管理' }
      },
      {
        path: 'notify-config',
        name: 'NotifyConfig',
        component: () => import('../views/NotifyConfig.vue'),
        meta: { title: '通知渠道配置' }
      },
      {
        path: 'merchants',
        name: 'Merchants',
        component: () => import('../views/Merchants.vue'),
        meta: { title: '商户管理' }
      },
      {
        path: 'api-docs',
        name: 'ApiDocs',
        component: () => import('../views/ApiDocs.vue'),
        meta: { title: 'API 接入文档' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to) => {
  document.title = to.meta.title ? `${to.meta.title} - 管理后台` : '管理后台'
  if (!to.meta.public && !localStorage.getItem('admin_token')) {
    return '/login'
  }
})

export default router
