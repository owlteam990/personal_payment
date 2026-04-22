<template>
  <div>
    <van-nav-bar :title="'选购商品'" />

    <van-skeleton v-if="loading" :row="4" style="padding:16px" />

    <van-empty v-else-if="!products.length" description="暂无在售商品" />

    <div v-else style="padding:12px">
      <van-card
        v-for="p in products"
        :key="p.id"
        :title="p.name"
        :desc="p.description"
        :price="p.price"
        currency="¥"
        style="margin-bottom:10px;border-radius:8px;background:#fff"
        @click="go(p)"
      >
        <template #footer>
          <van-button size="mini" type="primary" @click.stop="go(p)">立即购买</van-button>
        </template>
      </van-card>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { getProducts } from '../api'

const router = useRouter()
const route = useRoute()
const merchantId = route.params.merchantId
const products = ref([])
const loading = ref(true)

onMounted(async () => {
  try {
    const res = await getProducts(merchantId)
    products.value = res.data
  } finally {
    loading.value = false
  }
})

function go(p) {
  router.push({
    name: 'ProductDetail',
    params: { merchantId, id: p.id },
    state: { product: p }
  })
}
</script>
