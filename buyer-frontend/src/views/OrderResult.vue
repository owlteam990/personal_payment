<template>
  <div style="min-height:100vh;display:flex;flex-direction:column;align-items:center;padding:48px 24px 24px">
    <van-icon name="checked" size="72px" color="#07c160" />
    <h2 style="margin-top:16px;font-size:22px;color:#333">支付成功</h2>
    <p style="margin-top:8px;font-size:13px;color:#888">商家已确认收款</p>

    <template v-if="deliveryContent">
      <van-divider>发货内容</van-divider>
      <van-cell-group inset style="width:100%">
        <van-cell>
          <template #title>
            <pre style="white-space:pre-wrap;word-break:break-all;font-size:14px;line-height:1.6;color:#333">{{ deliveryContent }}</pre>
          </template>
        </van-cell>
      </van-cell-group>
      <van-button
        plain round size="small" style="margin-top:12px"
        @click="copy"
      >复制内容</van-button>
    </template>

    <van-cell-group inset style="width:100%;margin-top:24px">
      <van-cell title="订单号" :value="orderNo" />
    </van-cell-group>

    <van-button type="primary" round block style="margin-top:32px" @click="router.replace('/')">
      返回首页
    </van-button>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { showToast } from 'vant'
import { getOrderStatus } from '../api'

const router = useRouter()
const route = useRoute()
const orderNo = route.params.orderNo
const deliveryContent = ref('')

onMounted(async () => {
  const cached = history.state?.result
  if (cached?.deliveryContent) {
    deliveryContent.value = cached.deliveryContent
    return
  }
  // 直接访问时补全数据
  try {
    const res = await getOrderStatus(orderNo)
    deliveryContent.value = res.data.deliveryContent || ''
  } catch { /* 忽略 */ }
})

async function copy() {
  try {
    await navigator.clipboard.writeText(deliveryContent.value)
    showToast('已复制')
  } catch {
    showToast('请手动复制')
  }
}
</script>
