<template>
  <div>
    <!-- 统计卡片区 -->
    <el-card shadow="never" style="margin-bottom:24px">
      <div style="display:flex;align-items:center;justify-content:space-between;flex-wrap:wrap;gap:12px;margin-bottom:16px">
        <el-radio-group v-model="period" @change="onPeriodChange">
          <el-radio-button value="today">今日</el-radio-button>
          <el-radio-button value="week">本周</el-radio-button>
          <el-radio-button value="month">本月</el-radio-button>
          <el-radio-button value="custom">自定义</el-radio-button>
        </el-radio-group>
        <el-date-picker
          v-if="period === 'custom'"
          v-model="customRange"
          type="daterange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          format="YYYY-MM-DD"
          value-format="YYYY-MM-DD"
          style="width:260px"
          @change="loadStats"
        />
      </div>
      <el-row :gutter="16">
        <el-col :span="6">
          <div class="stat-card">
            <div class="stat-value" style="color:#e6a23c">{{ pendingCount }}</div>
            <div class="stat-label">待确认订单</div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card">
            <div class="stat-value" style="color:#303133">{{ statsCount }}</div>
            <div class="stat-label">{{ periodLabel }}成交笔数</div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card">
            <div class="stat-value" style="color:#67c23a">{{ statsAmount }}</div>
            <div class="stat-label">{{ periodLabel }}收款金额</div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card">
            <div class="stat-value" style="color:#409eff">运行中</div>
            <div class="stat-label">服务状态</div>
          </div>
        </el-col>
      </el-row>
    </el-card>

    <!-- 待确认订单 -->
    <el-card shadow="never">
      <template #header>
        <div style="display:flex;justify-content:space-between;align-items:center">
          <span>待确认订单 <el-badge :value="pending.length" type="danger" /></span>
          <el-button size="small" @click="loadPending">刷新</el-button>
        </div>
      </template>

      <el-empty v-if="!loading && pending.length === 0" description="暂无待确认订单" />

      <el-table v-else :data="pending" stripe v-loading="loading">
        <el-table-column prop="orderNo" label="订单号" width="200" />
        <el-table-column prop="productName" label="商品" />
        <el-table-column label="金额" width="100">
          <template #default="{ row }">
            <span style="font-weight:600;color:#e6a23c">¥{{ row.payAmount }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="payTypeDesc" label="支付方式" width="90" />
        <el-table-column prop="buyerContact" label="买家" width="160" />
        <el-table-column prop="createdAt" label="下单时间" width="170" />
        <el-table-column label="剩余时间" width="100">
          <template #default="{ row }">
            <el-tag :type="getTimeTagType(row.expiredAt)" size="small">
              {{ getRemaining(row.expiredAt) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button type="success" size="small" @click="confirm(row)" :loading="row._loading">
              确认收款
            </el-button>
            <el-button type="danger" size="small" plain @click="closeOrder(row)">关闭</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { adminApi } from '../api'
import { ElMessage, ElMessageBox } from 'element-plus'

const pending = ref([])
const pendingCount = ref(0)
const loading = ref(false)
let timer = null

const period = ref('today')
const customRange = ref(null)
const statsCount = ref('-')
const statsAmount = ref('-')

const periodLabel = computed(() => {
  const map = { today: '今日', week: '本周', month: '本月', custom: '自定义' }
  return map[period.value]
})

function getDateRange() {
  const fmt = (d) => d.toISOString().slice(0, 10)
  const today = new Date()
  if (period.value === 'today') {
    const s = fmt(today)
    return { start: s, end: s }
  }
  if (period.value === 'week') {
    const day = today.getDay() || 7
    const mon = new Date(today)
    mon.setDate(today.getDate() - day + 1)
    return { start: fmt(mon), end: fmt(today) }
  }
  if (period.value === 'month') {
    const first = new Date(today.getFullYear(), today.getMonth(), 1)
    return { start: fmt(first), end: fmt(today) }
  }
  if (period.value === 'custom' && customRange.value?.length === 2) {
    return { start: customRange.value[0], end: customRange.value[1] }
  }
  return null
}

async function loadStats() {
  const range = getDateRange()
  if (!range) { return }
  try {
    const res = await adminApi.getOrderStats(range)
    statsCount.value = res.data.count
    statsAmount.value = '¥' + Number(res.data.amount).toFixed(2)
  } catch {
    statsCount.value = '-'
    statsAmount.value = '-'
  }
}

function onPeriodChange() {
  if (period.value !== 'custom') { loadStats() }
}

async function loadPending() {
  loading.value = true
  try {
    const res = await adminApi.getPendingOrders()
    pending.value = res.data
    pendingCount.value = res.data.length
  } finally {
    loading.value = false
  }
}

async function confirm(row) {
  await ElMessageBox.confirm(`确认已收到 ¥${row.payAmount}？`, '确认收款', {
    confirmButtonText: '确认收款',
    cancelButtonText: '取消',
    type: 'warning'
  })
  row._loading = true
  try {
    await adminApi.confirmOrder(row.orderNo)
    ElMessage.success('已确认，系统正在发货')
    await loadPending()
  } finally {
    row._loading = false
  }
}

async function closeOrder(row) {
  await ElMessageBox.confirm(`确认关闭订单？买家已付款请谨慎操作。`, '关闭订单', {
    type: 'warning',
    confirmButtonText: '确认关闭',
    confirmButtonClass: 'el-button--danger'
  })
  await adminApi.closeOrder(row.orderNo)
  ElMessage.success('订单已关闭')
  await loadPending()
}

function getRemaining(expiredAt) {
  if (!expiredAt) { return '-' }
  const diff = Math.floor((new Date(expiredAt) - Date.now()) / 1000)
  if (diff <= 0) { return '已超时' }
  const m = Math.floor(diff / 60)
  const s = diff % 60
  return `${m}:${String(s).padStart(2, '0')}`
}

function getTimeTagType(expiredAt) {
  if (!expiredAt) { return 'info' }
  const diff = Math.floor((new Date(expiredAt) - Date.now()) / 60000)
  if (diff <= 0) { return 'danger' }
  if (diff <= 3) { return 'warning' }
  return 'success'
}

onMounted(() => {
  loadPending()
  loadStats()
  timer = setInterval(() => { loadPending(); loadStats() }, 10000)
})
onUnmounted(() => clearInterval(timer))
</script>

<style scoped>
.stat-card { text-align: center; padding: 12px 0; }
.stat-value { font-size: 32px; font-weight: 700; line-height: 1.2; }
.stat-label { font-size: 13px; color: #909399; margin-top: 6px; }
</style>
