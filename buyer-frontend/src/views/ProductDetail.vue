<template>
  <div>
    <van-nav-bar title="填写信息" left-arrow @click-left="router.back()" />

    <van-cell-group inset style="margin-top:12px">
      <van-cell :title="product.name" :value="'¥' + product.price" label="商品价格（实付金额将有±0.01差异用于识别）" />
    </van-cell-group>

    <van-cell-group inset title="联系方式" style="margin-top:12px">
      <van-field
        v-model="form.buyerContact"
        placeholder="手机号或邮箱（用于接收发货通知）"
        clearable
      />
    </van-cell-group>

    <van-cell-group inset title="支付方式" style="margin-top:12px">
      <div style="display:flex;gap:12px;padding:12px">
        <div
          v-for="pt in payTypes"
          :key="pt.value"
          @click="form.payType = pt.value"
          :style="{
            flex:1, border: form.payType === pt.value ? '2px solid #1989fa' : '2px solid #eee',
            borderRadius:'8px', padding:'12px', textAlign:'center', cursor:'pointer',
            background: form.payType === pt.value ? '#ecf5ff' : '#fff'
          }"
        >
          <div style="font-size:24px">{{ pt.icon }}</div>
          <div style="margin-top:4px;font-size:14px;font-weight:500">{{ pt.label }}</div>
        </div>
      </div>
    </van-cell-group>

    <van-cell-group inset title="备注（选填）" style="margin-top:12px">
      <van-field v-model="form.buyerRemark" placeholder="可填写您的需求" type="textarea" rows="2" />
    </van-cell-group>

    <div style="padding:16px">
      <van-button
        type="primary" block round size="large"
        :loading="submitting" loading-text="下单中..."
        @click="submit"
      >
        确认下单 · ¥{{ product.price }}
      </van-button>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { showToast } from 'vant'
import { createOrder, getProducts } from '../api'

const router = useRouter()
const route = useRoute()
const merchantId = route.params.merchantId

const product = ref(history.state?.product || {})
const submitting = ref(false)
const form = reactive({ buyerContact: '', payType: 1, buyerRemark: '' })

const payTypes = [
  { value: 1, label: '微信支付', icon: '💚' },
  { value: 2, label: '支付宝', icon: '💙' }
]

onMounted(async () => {
  if (!product.value.id) {
    try {
      const res = await getProducts(merchantId)
      const found = res.data.find(p => p.id === Number(route.params.id))
      if (found) { product.value = found } else { router.replace(`/s/${merchantId}`) }
    } catch { router.replace(`/s/${merchantId}`) }
  }
})

async function submit() {
  if (!form.buyerContact.trim()) {
    showToast('请填写联系方式')
    return
  }
  submitting.value = true
  try {
    const res = await createOrder(merchantId, {
      productId: product.value.id,
      payType: form.payType,
      buyerContact: form.buyerContact.trim(),
      buyerRemark: form.buyerRemark
    })
    const order = res.data
    router.push({ name: 'OrderPay', params: { orderNo: order.orderNo }, state: { order } })
  } catch {
    // 错误由 axios 拦截器统一 toast
  } finally {
    submitting.value = false
  }
}
</script>
