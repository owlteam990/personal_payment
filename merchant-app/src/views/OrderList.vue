<template>
  <div style="padding-bottom:60px">
    <van-nav-bar title="历史订单" left-arrow @click-left="router.replace('/')" />

    <div style="padding:12px;display:flex;gap:8px">
      <van-dropdown-menu style="flex:1">
        <van-dropdown-item v-model="filter.status" :options="statusOptions" @change="reload" />
      </van-dropdown-menu>
      <van-button size="small" @click="reload">搜索</van-button>
    </div>

    <van-pull-refresh v-model="refreshing" @refresh="reload">
      <van-list
        v-model:loading="listLoading"
        :finished="finished"
        finished-text="没有更多了"
        @load="loadMore"
      >
        <van-cell-group v-for="o in orders" :key="o.orderNo" inset style="margin-top:8px">
          <van-cell :title="o.productName || '商品'">
            <template #value>
              <span style="font-size:16px;font-weight:600;color:#333">¥{{ o.payAmount }}</span>
            </template>
          </van-cell>
          <van-cell title="订单号" :value="o.orderNo" />
          <van-cell title="状态">
            <template #value>
              <van-tag :type="tagType(o.status)">{{ o.statusDesc }}</van-tag>
            </template>
          </van-cell>
          <van-cell title="买家" :value="o.buyerContact" />
          <van-cell title="下单时间" :value="o.createdAt" />
          <van-cell v-if="o.status === 0 || o.status === 1">
            <template #title>
              <div style="display:flex;gap:8px">
                <van-button type="success" size="small" @click="confirm(o)">确认</van-button>
                <van-button type="danger" size="small" plain @click="close(o)">关闭</van-button>
              </div>
            </template>
          </van-cell>
        </van-cell-group>
      </van-list>
    </van-pull-refresh>

    <van-tabbar v-model="tab" @change="onTab">
      <van-tabbar-item icon="home-o" name="pending">待确认</van-tabbar-item>
      <van-tabbar-item icon="orders-o" name="orders">历史订单</van-tabbar-item>
      <van-tabbar-item icon="setting-o" name="settings">设置</van-tabbar-item>
    </van-tabbar>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { showConfirmDialog, showToast } from 'vant'
import { getOrders, confirmOrder, closeOrder } from '../api'

const router = useRouter()
const orders = ref([])
const listLoading = ref(false)
const refreshing = ref(false)
const finished = ref(false)
const tab = ref('orders')
const page = reactive({ current: 0, size: 20 })
const filter = reactive({ status: -1 })

const statusOptions = [
  { text: '全部状态', value: -1 },
  { text: '待付款', value: 0 },
  { text: '待确认', value: 1 },
  { text: '已完成', value: 2 },
  { text: '已关闭', value: 3 },
  { text: '超时待处理', value: 4 }
]

function tagType(s) {
  return { 0: 'primary', 1: 'warning', 2: 'success', 3: 'default', 4: 'danger' }[s] ?? 'default'
}

async function reload() {
  page.current = 0
  orders.value = []
  finished.value = false
  refreshing.value = false
  await loadMore()
}

async function loadMore() {
  listLoading.value = true
  try {
    const params = { page: page.current, size: page.size }
    if (filter.status >= 0) { params.status = filter.status }
    const res = await getOrders(params)
    const pageData = res.data
    orders.value.push(...pageData.content)
    page.current++
    if (orders.value.length >= pageData.totalElements) { finished.value = true }
  } finally {
    listLoading.value = false
    refreshing.value = false
  }
}

async function confirm(o) {
  try { await showConfirmDialog({ title: '确认收款', message: `确认已收到 ¥${o.payAmount}？` }) }
  catch { return }
  await confirmOrder(o.orderNo)
  showToast('已确认')
  reload()
}

async function close(o) {
  try { await showConfirmDialog({ title: '关闭订单', message: '确认关闭该订单？', confirmButtonColor: '#ee0a24' }) }
  catch { return }
  await closeOrder(o.orderNo)
  showToast('已关闭')
  reload()
}

function onTab(name) {
  if (name === 'pending') { router.replace('/') }
  else if (name === 'settings') { router.replace('/settings') }
}
</script>
