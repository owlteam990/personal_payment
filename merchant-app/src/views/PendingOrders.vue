<template>
  <div style="padding-bottom:60px">
    <van-nav-bar title="待确认收款" :right-text="'刷新'" @click-right="load" />

    <van-pull-refresh v-model="refreshing" @refresh="onRefresh">
      <van-empty v-if="!loading && !orders.length" description="暂无待确认订单" style="padding-top:60px" />

      <van-cell-group v-for="o in orders" :key="o.orderNo" inset style="margin-top:12px">
        <van-cell :title="o.productName || '商品'" :label="'订单号：' + o.orderNo">
          <template #value>
            <span style="font-size:18px;font-weight:700;color:#ee0a24">¥{{ o.payAmount }}</span>
          </template>
        </van-cell>
        <van-cell title="支付方式" :value="o.payType === 1 ? '微信' : '支付宝'" />
        <van-cell title="买家" :value="o.buyerContact" />
        <van-cell title="下单时间" :value="o.createdAt" />
        <van-cell>
          <template #title>
            <div style="display:flex;gap:10px">
              <van-button
                type="success" size="small" block
                :loading="o._confirming"
                @click="confirm(o)"
              >确认收款</van-button>
              <van-button
                type="danger" size="small" block plain
                :loading="o._closing"
                @click="close(o)"
              >关闭订单</van-button>
            </div>
          </template>
        </van-cell>
      </van-cell-group>
    </van-pull-refresh>

    <van-tabbar v-model="tab" @change="onTab">
      <van-tabbar-item icon="home-o" name="pending">待确认</van-tabbar-item>
      <van-tabbar-item icon="orders-o" name="orders">历史订单</van-tabbar-item>
      <van-tabbar-item icon="setting-o" name="settings">设置</van-tabbar-item>
    </van-tabbar>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { showConfirmDialog, showToast } from 'vant'
import { getPendingOrders, confirmOrder, closeOrder } from '../api'

const router = useRouter()
const orders = ref([])
const loading = ref(false)
const refreshing = ref(false)
const tab = ref('pending')
let pollTimer = null

async function load() {
  loading.value = true
  try {
    const res = await getPendingOrders()
    orders.value = res.data
  } finally {
    loading.value = false
    refreshing.value = false
  }
}

async function onRefresh() {
  refreshing.value = true
  await load()
}

async function confirm(o) {
  try {
    await showConfirmDialog({ title: '确认收款', message: `确认已收到 ¥${o.payAmount}？` })
  } catch { return }
  o._confirming = true
  try {
    await confirmOrder(o.orderNo)
    showToast('已确认')
    orders.value = orders.value.filter(x => x.orderNo !== o.orderNo)
  } finally { o._confirming = false }
}

async function close(o) {
  try {
    await showConfirmDialog({ title: '关闭订单', message: '确认关闭该订单？', confirmButtonColor: '#ee0a24' })
  } catch { return }
  o._closing = true
  try {
    await closeOrder(o.orderNo)
    showToast('已关闭')
    orders.value = orders.value.filter(x => x.orderNo !== o.orderNo)
  } finally { o._closing = false }
}

function onTab(name) {
  if (name === 'orders') { router.push('/orders') }
  else if (name === 'settings') { router.push('/settings') }
}

onMounted(() => {
  load()
  pollTimer = setInterval(load, 10000)
})

onUnmounted(() => clearInterval(pollTimer))
</script>
