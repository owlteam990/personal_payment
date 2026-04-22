<template>
  <el-card shadow="never" header="订单管理">
    <div style="margin-bottom:16px;display:flex;gap:12px">
      <el-select v-model="filter.status" placeholder="全部状态" clearable style="width:140px" @change="load">
        <el-option label="待付款" :value="0" />
        <el-option label="待确认" :value="1" />
        <el-option label="已完成" :value="2" />
        <el-option label="已关闭" :value="3" />
        <el-option label="超时待处理" :value="4" />
      </el-select>
      <el-button @click="load">刷新</el-button>
    </div>

    <el-table :data="orders" stripe v-loading="loading">
      <el-table-column prop="orderNo" label="订单号" width="200" />
      <el-table-column prop="productName" label="商品" />
      <el-table-column prop="payAmount" label="金额" width="100">
        <template #default="{ row }">¥{{ row.payAmount }}</template>
      </el-table-column>
      <el-table-column prop="payTypeDesc" label="支付方式" width="90" />
      <el-table-column prop="buyerContact" label="买家" width="160" />
      <el-table-column prop="status" label="状态" width="110">
        <template #default="{ row }">
          <el-tag :type="statusType(row.status)" size="small">{{ row.statusDesc }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createdAt" label="下单时间" width="170" />
      <el-table-column prop="confirmedAt" label="确认时间" width="170" />
      <el-table-column label="操作" width="140" fixed="right">
        <template #default="{ row }">
          <template v-if="row.status === 0 || row.status === 1">
            <el-button type="success" size="small" @click="confirm(row)">确认</el-button>
            <el-button type="danger" size="small" plain @click="close(row)">关闭</el-button>
          </template>
          <span v-else style="color:#c0c4cc;font-size:12px">—</span>
        </template>
      </el-table-column>
    </el-table>

    <div style="margin-top:16px;display:flex;justify-content:flex-end">
      <el-pagination v-model:current-page="page.current" v-model:page-size="page.size"
        :total="page.total" layout="total, prev, pager, next" @current-change="load" />
    </div>
  </el-card>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { adminApi } from '../api'
import { ElMessage, ElMessageBox } from 'element-plus'

const orders = ref([])
const loading = ref(false)
const filter = reactive({ status: null })
const page = reactive({ current: 1, size: 20, total: 0 })

async function load() {
  loading.value = true
  try {
    const params = { page: page.current - 1, size: page.size }
    if (filter.status != null) params.status = filter.status
    const res = await adminApi.getOrders(params)
    orders.value = res.data.content
    page.total = res.data.totalElements
  } finally {
    loading.value = false
  }
}

async function confirm(row) {
  await ElMessageBox.confirm(`确认已收到 ¥${row.payAmount}？`, '确认收款', { type: 'warning' })
  await adminApi.confirmOrder(row.orderNo)
  ElMessage.success('确认成功')
  load()
}

async function close(row) {
  await ElMessageBox.confirm('确认关闭该订单？', '关闭订单', { type: 'warning' })
  await adminApi.closeOrder(row.orderNo)
  ElMessage.success('已关闭')
  load()
}

function statusType(s) {
  return { 0: 'info', 1: 'warning', 2: 'success', 3: '', 4: 'danger' }[s] ?? ''
}

onMounted(load)
</script>
