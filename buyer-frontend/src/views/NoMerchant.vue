<template>
  <div style="min-height:100vh;display:flex;flex-direction:column;align-items:center;justify-content:center;padding:32px;text-align:center">
    <van-icon name="shop-o" size="64px" color="#c8c9cc" />
    <p style="margin-top:16px;font-size:16px;color:#333;font-weight:500">请通过商家提供的专属链接访问店铺</p>
    <p style="margin-top:8px;font-size:13px;color:#909399">
      请联系商家获取专属店铺链接，或扫描商家二维码
    </p>
    <div style="margin-top:24px;padding:12px 20px;background:#f5f7fa;border-radius:8px;font-size:12px;color:#c0c4cc">
      链接格式：{{ origin }}/s/商户ID
    </div>
  </div>
</template>

<script setup>
const origin = window.location.origin
</script>
