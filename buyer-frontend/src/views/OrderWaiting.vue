<template>
  <div style="min-height:100vh;display:flex;flex-direction:column;align-items:center;justify-content:center;padding:24px">
    <van-loading v-if="status === 'waiting'" size="48px" vertical color="#1989fa">
      等待商家确认收款…
    </van-loading>

    <template v-else-if="status === 'timeout'">
      <van-icon name="clock-o" size="64px" color="#ff976a" />
      <p style="margin-top:16px;font-size:16px;color:#333">订单已超时</p>
      <p style="margin-top:8px;font-size:13px;color:#888">如已付款请联系商家处理</p>
      <van-button type="primary" round style="margin-top:24px" @click="router.replace('/')">返回首页</van-button>
    </template>

    <p style="position:fixed;bottom:24px;font-size:12px;color:#bbb">订单号：{{ orderNo }}</p>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { getOrderStatus } from '../api'

const router = useRouter()
const route = useRoute()
const orderNo = route.params.orderNo
const status = ref('waiting')

let pollTimer = null
let ws = null

// WebSocket 实时推送
function connectWs() {
  const wsUrl = `${location.protocol === 'https:' ? 'wss' : 'ws'}://${location.host}/ws/websocket`
  ws = new WebSocket(wsUrl)

  ws.onopen = () => {
    // 订阅 STOMP 帧（手写简易 STOMP，避免引入 sockjs/stomp 库）
    ws.send('CONNECT\naccept-version:1.2\n\n\0')
  }

  ws.onmessage = (e) => {
    if (e.data.startsWith('CONNECTED')) {
      ws.send(`SUBSCRIBE\nid:sub-0\ndestination:/topic/order/${orderNo}\n\n\0`)
    } else if (e.data.includes('/topic/order/')) {
      checkStatus()
    }
  }

  ws.onerror = () => {
    // WebSocket 失败时降级为轮询，不处理
  }
}

async function checkStatus() {
  try {
    const res = await getOrderStatus(orderNo)
    const s = res.data.status
    // 2=已完成 3=已关闭 4=超时待处理
    if (s === 2) {
      clearInterval(pollTimer)
      ws?.close()
      router.replace({ name: 'OrderResult', params: { orderNo }, state: { result: res.data } })
    } else if (s === 3 || s === 4) {
      clearInterval(pollTimer)
      ws?.close()
      status.value = 'timeout'
    }
  } catch { /* 网络抖动忽略 */ }
}

onMounted(() => {
  connectWs()
  // 每 5 秒轮询兜底（WebSocket 不可用时保障正确性）
  pollTimer = setInterval(checkStatus, 5000)
  checkStatus()
})

onUnmounted(() => {
  clearInterval(pollTimer)
  ws?.close()
})
</script>
