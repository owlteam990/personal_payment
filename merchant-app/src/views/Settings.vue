<template>
  <div style="padding-bottom:60px">
    <van-nav-bar title="设置" />

    <van-cell-group inset title="账号" style="margin-top:12px">
      <van-cell title="当前账号" :value="store.merchantName || store.username" />
      <van-cell title="退出登录" is-link @click="logout" />
    </van-cell-group>

    <van-cell-group inset title="关于" style="margin-top:12px">
      <van-cell title="版本" value="1.0.0" />
    </van-cell-group>

    <van-tabbar v-model="tab" @change="onTab">
      <van-tabbar-item icon="home-o" name="pending">待确认</van-tabbar-item>
      <van-tabbar-item icon="orders-o" name="orders">历史订单</van-tabbar-item>
      <van-tabbar-item icon="setting-o" name="settings">设置</van-tabbar-item>
    </van-tabbar>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { showConfirmDialog } from 'vant'
import { useMerchantStore } from '../store/merchant'

const router = useRouter()
const store = useMerchantStore()
const tab = ref('settings')

async function logout() {
  try { await showConfirmDialog({ title: '退出登录', message: '确认退出？' }) }
  catch { return }
  store.logout()
  router.replace('/login')
}

function onTab(name) {
  if (name === 'pending') { router.replace('/') }
  else if (name === 'orders') { router.replace('/orders') }
}
</script>
