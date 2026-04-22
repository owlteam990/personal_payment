<template>
  <el-card shadow="never">
    <template #header>
      <div style="display:flex;justify-content:space-between;align-items:center">
        <span>收款码管理</span>
        <el-button type="primary" @click="openUpload">上传收款码</el-button>
      </div>
    </template>

    <el-alert type="info" :closable="false" style="margin-bottom:20px"
      description="同一支付类型可上传多个收款码，权重越大被买家分配到的概率越高。微信为静态图片；支付宝会自动拼接金额生成动态二维码。" />

    <el-table :data="codes" stripe v-loading="loading">
      <el-table-column label="类型" width="100">
        <template #default="{ row }">
          <el-tag :type="row.payType === 1 ? 'success' : 'primary'" size="small">
            {{ row.payType === 1 ? '微信' : '支付宝' }}
          </el-tag>
        </template>
      </el-table-column>

      <el-table-column label="收款码" width="90">
        <template #default="{ row }">
          <el-image :src="row.imageUrl" style="width:60px;height:60px;object-fit:contain"
            :preview-src-list="[row.imageUrl]" preview-teleported fit="contain" />
        </template>
      </el-table-column>

      <el-table-column label="二维码内容" min-width="200" show-overflow-tooltip>
        <template #default="{ row }">
          <span style="font-size:12px;color:#909399">{{ row.qrContent }}</span>
        </template>
      </el-table-column>

      <el-table-column label="权重" width="130">
        <template #default="{ row }">
          <div style="display:flex;align-items:center;gap:6px">
            <el-input-number v-if="row._editing" v-model="row._tmpWeight"
              :min="1" :max="100" size="small" style="width:90px" />
            <span v-else>{{ row.weight }}</span>
            <el-button v-if="row._editing" type="primary" size="small" link
              @click="saveWeight(row)">保存</el-button>
            <el-button v-else size="small" link @click="startEditWeight(row)">
              <el-icon><Edit /></el-icon>
            </el-button>
          </div>
        </template>
      </el-table-column>

      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="row.enabled ? 'success' : 'info'" size="small">
            {{ row.enabled ? '启用' : '关闭' }}
          </el-tag>
        </template>
      </el-table-column>

      <el-table-column label="操作" width="150" fixed="right">
        <template #default="{ row }">
          <el-button size="small" :type="row.enabled ? 'warning' : 'success'"
            @click="toggle(row)">
            {{ row.enabled ? '关闭' : '启用' }}
          </el-button>
          <el-button size="small" type="danger" plain @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
  </el-card>

  <!-- 上传收款码 -->
  <el-dialog v-model="uploadDialog.visible" title="上传收款码" width="420px">
    <el-form :model="uploadDialog" label-width="90px">
      <el-form-item label="支付类型">
        <el-radio-group v-model="uploadDialog.payType">
          <el-radio :value="1">微信</el-radio>
          <el-radio :value="2">支付宝</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="权重">
        <el-input-number v-model="uploadDialog.weight" :min="1" :max="100" />
        <span style="margin-left:8px;font-size:12px;color:#909399">数值越大分配概率越高</span>
      </el-form-item>
      <el-form-item label="收款码图片">
        <el-upload :auto-upload="false" :show-file-list="true" :limit="1" accept="image/*"
          :on-change="onFileChange" :on-remove="() => uploadDialog.file = null">
          <el-button>选择图片</el-button>
        </el-upload>
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="uploadDialog.visible = false">取消</el-button>
      <el-button type="primary" :loading="uploadDialog.loading" @click="doUpload">上传</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { adminApi } from '../api'
import { ElMessage, ElMessageBox } from 'element-plus'

const codes = ref([])
const loading = ref(false)

const uploadDialog = reactive({
  visible: false,
  payType: 1,
  weight: 1,
  file: null,
  loading: false
})

async function load() {
  loading.value = true
  try {
    const res = await adminApi.getPaymentCodes()
    codes.value = res.data.map(c => ({ ...c, _editing: false, _tmpWeight: c.weight }))
  } finally {
    loading.value = false
  }
}

function openUpload() {
  uploadDialog.visible = true
  uploadDialog.payType = 1
  uploadDialog.weight = 1
  uploadDialog.file = null
}

function onFileChange(file) {
  uploadDialog.file = file.raw
}

async function doUpload() {
  if (!uploadDialog.file) {
    ElMessage.warning('请选择收款码图片')
    return
  }
  uploadDialog.loading = true
  try {
    const formData = new FormData()
    formData.append('file', uploadDialog.file)
    formData.append('payType', uploadDialog.payType)
    formData.append('weight', uploadDialog.weight)
    await adminApi.uploadPaymentCode(formData)
    ElMessage.success('上传成功')
    uploadDialog.visible = false
    load()
  } finally {
    uploadDialog.loading = false
  }
}

function startEditWeight(row) {
  row._tmpWeight = row.weight
  row._editing = true
}

async function saveWeight(row) {
  await adminApi.updatePaymentCodeWeight(row.id, row._tmpWeight)
  row.weight = row._tmpWeight
  row._editing = false
  ElMessage.success('权重已更新')
}

async function toggle(row) {
  await adminApi.togglePaymentCode(row.id, !row.enabled)
  row.enabled = !row.enabled
}

async function remove(row) {
  await ElMessageBox.confirm('确认删除该收款码？', '删除确认', { type: 'warning' })
  await adminApi.deletePaymentCode(row.id)
  ElMessage.success('已删除')
  load()
}

onMounted(load)
</script>
