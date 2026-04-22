<template>
  <el-card shadow="never">
    <template #header>
      <div style="display:flex;justify-content:space-between;align-items:center">
        <span>卡密管理</span>
        <el-button type="primary" @click="importDialog = true">批量导入</el-button>
      </div>
    </template>

    <div style="margin-bottom:16px">
      <el-select v-model="filter.productId" placeholder="选择商品" clearable style="width:200px" @change="load">
        <el-option v-for="p in products" :key="p.id" :label="p.name" :value="p.id" />
      </el-select>
      <el-select v-model="filter.status" placeholder="全部状态" clearable style="width:130px;margin-left:12px" @change="load">
        <el-option label="未使用" :value="0" />
        <el-option label="已使用" :value="1" />
      </el-select>
    </div>

    <el-table :data="cardKeys" stripe v-loading="loading">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="cardKey" label="卡密内容" show-overflow-tooltip />
      <el-table-column prop="status" label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="row.status ? 'info' : 'success'" size="small">
            {{ row.status ? '已使用' : '未使用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="orderId" label="使用订单" width="120" />
      <el-table-column prop="createdAt" label="录入时间" width="170" />
    </el-table>

    <div style="margin-top:16px;display:flex;justify-content:flex-end">
      <el-pagination v-model:current-page="page.current" :total="page.total"
        layout="total, prev, pager, next" @current-change="load" />
    </div>
  </el-card>

  <el-dialog v-model="importDialog" title="批量导入卡密" width="500px">
    <el-form label-width="90px">
      <el-form-item label="选择商品">
        <el-select v-model="importForm.productId" placeholder="请选择" style="width:100%">
          <el-option v-for="p in products" :key="p.id" :label="p.name" :value="p.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="卡密内容">
        <el-input v-model="importForm.content" type="textarea" :rows="8"
          placeholder="每行一条卡密" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="importDialog = false">取消</el-button>
      <el-button type="primary" @click="doImport">导入</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { adminApi } from '../api'
import { ElMessage } from 'element-plus'

const cardKeys = ref([])
const products = ref([])
const loading = ref(false)
const importDialog = ref(false)
const filter = reactive({ productId: null, status: null })
const page = reactive({ current: 1, total: 0 })
const importForm = reactive({ productId: null, content: '' })

async function load() {
  loading.value = true
  try {
    const params = { page: page.current - 1, size: 20 }
    if (filter.productId != null) params.productId = filter.productId
    if (filter.status != null) params.status = filter.status
    const res = await adminApi.getCardKeys(params)
    cardKeys.value = res.data.content
    page.total = res.data.totalElements
  } catch { cardKeys.value = [] } finally { loading.value = false }
}

async function loadProducts() {
  try {
    const res = await adminApi.getProducts()
    products.value = res.data
  } catch { products.value = [] }
}

async function doImport() {
  if (!importForm.productId || !importForm.content.trim()) {
    ElMessage.warning('请选择商品并填写卡密')
    return
  }
  try {
    const keys = importForm.content.split('\n').map(s => s.trim()).filter(Boolean)
    await adminApi.importCardKeys({ productId: importForm.productId, keys })
    ElMessage.success(`导入 ${keys.length} 条`)
    importDialog.value = false
    load()
  } catch { ElMessage.info('接口待实现') }
}

onMounted(() => { loadProducts(); load() })
</script>
