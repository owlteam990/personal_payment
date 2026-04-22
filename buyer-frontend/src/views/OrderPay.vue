<template>
  <div>
    <van-nav-bar :title="payTypeLabel + '扫码付款'" />

    <van-notice-bar
      left-icon="warning-o" color="#ff976a" background="#fff7e6"
      text="请务必按下方金额付款，金额不符将无法自动识别订单"
      wrapable :scrollable="false"
      style="margin:12px 12px 0"
    />

    <van-cell-group inset style="margin-top:12px">
      <van-cell title="实付金额">
        <template #value>
          <span style="font-size:20px;font-weight:700;color:#ee0a24">¥{{ order.payAmount }}</span>
        </template>
      </van-cell>
      <van-cell title="订单号" :value="order.orderNo" />
      <van-cell title="剩余时间">
        <template #value>
          <span :style="{ color: countdown <= 60 ? '#ee0a24' : '#333' }">{{ countdownText }}</span>
        </template>
      </van-cell>
    </van-cell-group>

    <div style="margin:16px;text-align:center">
      <div style="background:#fff;border-radius:12px;padding:20px;display:inline-block;box-shadow:0 2px 8px rgba(0,0,0,.08)">
        <img :src="order.qrImageUrl" style="width:220px;height:220px;display:block" />
        <p style="margin-top:8px;color:#888;font-size:13px">
          {{ order.dynamicQr ? '支付宝专属金额码，打开支付宝扫描' : '微信扫一扫' }}
        </p>
      </div>
    </div>

    <div style="padding:0 16px">
      <van-button type="primary" block round @click="goWaiting">我已完成付款</van-button>
      <van-button plain block round style="margin-top:10px" @click="router.replace('/')">取消订单</van-button>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { showLoadingToast, closeToast } from 'vant'
import { getOrderStatus, getPayInfo, submitPayment } from '../api'

const router = useRouter()
const route = useRoute()

const order = ref(history.state?.order || {})
const countdown = ref(0)
let timer = null

const payTypeLabel = computed(() => order.value.payType === 2 ? '支付宝' : '微信')
const countdownText = computed(() => {
  if (countdown.value <= 0) { return '已超时' }
  const m = Math.floor(countdown.value / 60)
  const s = countdown.value % 60
  return `${m}:${s.toString().padStart(2, '0')}`
})

onMounted(async () => {
  // 直接访问此页（如通过 payUrl 跳转）时，从接口补全二维码和金额
  if (!order.value.orderNo) {
    try {
      const res = await getPayInfo(route.params.orderNo)
      order.value = res.data
    } catch {
      router.replace('/')
      return
    }
  }

  // 计算倒计时
  if (order.value.expiredAt) {
    const exp = new Date(order.value.expiredAt).getTime()
    const tick = () => {
      const left = Math.max(0, Math.floor((exp - Date.now()) / 1000))
      countdown.value = left
      if (left === 0) { clearInterval(timer) }
    }
    tick()
    timer = setInterval(tick, 1000)
  }
})

onUnmounted(() => clearInterval(timer))

async function goWaiting() {
  const toast = showLoadingToast({ message: '提交中...', forbidClick: true })
  try {
    await submitPayment(order.value.orderNo)
  } catch {
    // 忽略错误（订单可能已提交），继续跳转
  } finally {
    closeToast()
  }
  router.replace({ name: 'OrderWaiting', params: { orderNo: order.value.orderNo } })
}
</script>
