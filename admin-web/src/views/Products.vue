<template>
  <el-card shadow="never">
    <template #header>
      <div style="display:flex;justify-content:space-between;align-items:center">
        <span>商品管理</span>
        <div style="display:flex;gap:8px;align-items:center">
          <el-button :icon="Shop" @click="openStore">进入店铺</el-button>
          <el-button type="primary" @click="openDialog()">新增商品</el-button>
        </div>
      </div>
    </template>

    <el-table :data="products" stripe v-loading="loading">
      <el-table-column prop="name" label="商品名称" />
      <el-table-column prop="price" label="价格" width="100">
        <template #default="{ row }">¥{{ row.price }}</template>
      </el-table-column>
      <el-table-column prop="deliveryType" label="发货方式" width="110">
        <template #default="{ row }">
          {{ deliveryTypeLabel(row.deliveryType) }}
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="row.status ? 'success' : 'info'" size="small">
            {{ row.status ? '上架' : '下架' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="160">
        <template #default="{ row }">
          <el-button size="small" @click="openDialog(row)">编辑</el-button>
          <el-button size="small" :type="row.status ? 'warning' : 'success'"
            @click="toggle(row)">
            {{ row.status ? '下架' : '上架' }}
          </el-button>
        </template>
      </el-table-column>
    </el-table>
  </el-card>

  <el-dialog v-model="dialog.visible" :title="dialog.isEdit ? '编辑商品' : '新增商品'" width="500px">
    <el-form :model="form" :rules="rules" ref="formRef" label-width="90px">
      <el-form-item label="商品名称" prop="name">
        <el-input v-model="form.name" />
      </el-form-item>
      <el-form-item label="价格" prop="price">
        <el-input-number v-model="form.price" :min="0.01" :precision="2" :step="1" />
      </el-form-item>
      <el-form-item label="发货方式" prop="deliveryType">
        <el-select v-model="form.deliveryType">
          <el-option label="卡密发货" :value="1" />
          <el-option label="固定内容" :value="2" />
          <el-option label="Webhook" :value="3" />
          <el-option label="手动发货" :value="4" />
        </el-select>
      </el-form-item>
      <el-form-item label="发货内容" v-if="form.deliveryType === 2">
        <el-input v-model="form.fixedContent" type="textarea" :rows="3" placeholder="如：下载链接、兑换码" />
      </el-form-item>
      <el-form-item label="Webhook URL" v-if="form.deliveryType === 3">
        <el-input v-model="form.webhookUrl" placeholder="https://your-server/deliver" />
      </el-form-item>
      <el-form-item label="商品描述">
        <el-input v-model="form.description" type="textarea" :rows="2" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="dialog.visible = false">取消</el-button>
      <el-button type="primary" @click="save" :loading="saving">保存</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { adminApi, getPublicConfig } from '../api'
import { ElMessage } from 'element-plus'
import { Shop } from '@element-plus/icons-vue'
import { useAdminStore } from '../store/admin'

const store = useAdminStore()

async function openStore() {
  const cfg = await getPublicConfig()
  window.open(`${cfg.buyerBaseUrl}/s/${store.merchantId}`, '_blank')
}

const products = ref([])
const loading = ref(false)
const saving = ref(false)
const formRef = ref()
const dialog = reactive({ visible: false, isEdit: false })
const form = reactive({ name: '', price: 9.9, deliveryType: 1, description: '', fixedContent: '', webhookUrl: '' })
const rules = {
  name: [{ required: true, message: '请输入商品名称' }],
  price: [{ required: true, message: '请输入价格' }],
  deliveryType: [{ required: true, message: '请选择发货方式' }]
}

async function load() {
  loading.value = true
  try {
    const res = await adminApi.getProducts()
    products.value = res.data
  } catch { products.value = [] } finally { loading.value = false }
}

function openDialog(row) {
  dialog.isEdit = !!row
  dialog.visible = true
  Object.assign(form, row || { name: '', price: 9.9, deliveryType: 1, description: '', fixedContent: '', webhookUrl: '' })
}

async function save() {
  await formRef.value.validate()
  saving.value = true
  try {
    await adminApi.saveProduct(form)
    ElMessage.success('保存成功')
    dialog.visible = false
    load()
  } catch { ElMessage.info('接口待实现') } finally { saving.value = false }
}

async function toggle(row) {
  try {
    await adminApi.toggleProduct(row.id, row.status ? 0 : 1)
    row.status = row.status ? 0 : 1
  } catch { ElMessage.info('接口待实现') }
}

function deliveryTypeLabel(t) {
  return { 1: '卡密', 2: '固定内容', 3: 'Webhook', 4: '手动' }[t] ?? '-'
}

onMounted(load)
</script>
