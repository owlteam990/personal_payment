<template>
  <div style="min-height:100vh;display:flex;flex-direction:column;align-items:center;justify-content:center;padding:32px">
    <h1 style="font-size:22px;font-weight:700;margin-bottom:8px">商家管理</h1>
    <p style="color:#888;font-size:14px;margin-bottom:32px">请登录您的账号</p>

    <van-cell-group inset style="width:100%">
      <van-field v-model="form.username" label="账号" placeholder="请输入账号" clearable />
      <van-field v-model="form.password" label="密码" type="password" placeholder="请输入密码" clearable />
    </van-cell-group>

    <van-button
      type="primary" block round size="large" style="margin-top:24px"
      :loading="loading" loading-text="登录中..."
      @click="submit"
    >
      登录
    </van-button>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { showToast } from 'vant'
import { useMerchantStore } from '../store/merchant'

const router = useRouter()
const store = useMerchantStore()
const loading = ref(false)
const form = reactive({ username: '', password: '' })

async function submit() {
  if (!form.username || !form.password) {
    showToast('请填写账号和密码')
    return
  }
  loading.value = true
  try {
    await store.login(form.username, form.password)
    router.replace('/')
  } finally {
    loading.value = false
  }
}
</script>
