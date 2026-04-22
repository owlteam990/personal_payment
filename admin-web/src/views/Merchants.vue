<template>
  <el-card shadow="never">
    <template #header>
      <div style="display:flex;justify-content:space-between;align-items:center">
        <span>商户管理</span>
        <el-button type="primary" @click="openCreate">新建商户</el-button>
      </div>
    </template>

    <el-table :data="merchants" stripe v-loading="loading">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="username" label="登录账号" width="140" />
      <el-table-column prop="name" label="商户名称" />
      <el-table-column prop="enabled" label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="row.enabled ? 'success' : 'info'" size="small">
            {{ row.enabled ? '启用' : '禁用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="店铺链接" min-width="260">
        <template #default="{ row }">
          <el-input readonly :value="storeUrl(row.id)" size="small">
            <template #append>
              <el-button size="small" @click="copyUrl(row.id)">复制</el-button>
            </template>
          </el-input>
        </template>
      </el-table-column>
      <el-table-column prop="createdAt" label="创建时间" width="170" />
      <el-table-column label="操作" width="300" fixed="right">
        <template #default="{ row }">
          <el-button size="small" @click="openEdit(row)">编辑</el-button>
          <el-button size="small" :type="row.enabled ? 'warning' : 'success'"
            @click="toggleEnabled(row)">
            {{ row.enabled ? '禁用' : '启用' }}
          </el-button>
          <el-button size="small" type="danger" plain @click="openResetPwd(row)">重置密码</el-button>
          <el-button size="small" type="info" plain @click="openCredentials(row)">API密钥</el-button>
        </template>
      </el-table-column>
    </el-table>
  </el-card>

  <!-- 新建/编辑商户 -->
  <el-dialog v-model="dialog.visible" :title="dialog.id ? '编辑商户' : '新建商户'" width="440px">
    <el-form :model="form" label-width="90px">
      <el-form-item label="登录账号">
        <el-input v-model="form.username" placeholder="唯一，不可重复" clearable />
      </el-form-item>
      <el-form-item label="商户名称">
        <el-input v-model="form.name" clearable />
      </el-form-item>
      <el-form-item v-if="!dialog.id" label="初始密码">
        <el-input v-model="form.password" type="password" show-password clearable />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="dialog.visible = false">取消</el-button>
      <el-button type="primary" :loading="saving" @click="save">保存</el-button>
    </template>
  </el-dialog>

  <!-- API 密钥 -->
  <el-dialog v-model="credDialog.visible" :title="`API 密钥 — ${credDialog.name}`" width="520px">
    <el-alert type="info" :closable="false" style="margin-bottom:16px"
      description="App ID 和 App Secret 用于开放 API 签名验证。Secret 仅在此处可见，请妥善保管。" />
    <el-form label-width="110px">
      <el-form-item label="App ID">
        <el-input readonly :value="credDialog.appId">
          <template #append>
            <el-button @click="copy(credDialog.appId)">复制</el-button>
          </template>
        </el-input>
      </el-form-item>
      <el-form-item label="App Secret">
        <el-input readonly :value="credDialog.appSecret" type="password" show-password>
          <template #append>
            <el-button @click="copy(credDialog.appSecret)">复制</el-button>
          </template>
        </el-input>
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="credDialog.visible = false">关闭</el-button>
      <el-button type="warning" :loading="credDialog.resetting" @click="doResetSecret">重置 Secret</el-button>
    </template>
  </el-dialog>

  <!-- 重置密码 -->
  <el-dialog v-model="resetDialog.visible" title="重置密码" width="380px">
    <el-form label-width="80px">
      <el-form-item label="新密码">
        <el-input v-model="resetDialog.password" type="password" show-password clearable />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="resetDialog.visible = false">取消</el-button>
      <el-button type="primary" @click="doResetPwd">确认重置</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { adminApi, getPublicConfig } from '../api'

const merchants = ref([])
const loading = ref(false)
const saving = ref(false)
const dialog = reactive({ visible: false, id: null })
const form = reactive({ username: '', name: '', password: '' })
const resetDialog = reactive({ visible: false, id: null, password: '' })
const credDialog = reactive({
  visible: false, id: null, name: '', appId: '', appSecret: '', resetting: false
})

const buyerBaseUrl = ref('')
getPublicConfig().then(cfg => { buyerBaseUrl.value = cfg.buyerBaseUrl })

function storeUrl(merchantId) {
  return `${buyerBaseUrl.value}/s/${merchantId}`
}

function copyUrl(merchantId) {
  navigator.clipboard.writeText(storeUrl(merchantId))
  ElMessage.success('店铺链接已复制')
}

async function load() {
  loading.value = true
  try {
    const res = await adminApi.getMerchants()
    merchants.value = res.data
  } finally { loading.value = false }
}

function openCreate() {
  dialog.id = null
  form.username = ''
  form.name = ''
  form.password = ''
  dialog.visible = true
}

function openEdit(row) {
  dialog.id = row.id
  form.username = row.username
  form.name = row.name
  form.password = ''
  dialog.visible = true
}

async function save() {
  if (!form.username || !form.name) {
    ElMessage.warning('请填写账号和商户名称')
    return
  }
  saving.value = true
  try {
    await adminApi.saveMerchant({ id: dialog.id, ...form })
    ElMessage.success('保存成功')
    dialog.visible = false
    load()
  } finally { saving.value = false }
}

async function toggleEnabled(row) {
  const label = row.enabled ? '禁用' : '启用'
  await ElMessageBox.confirm(`确认${label}商户「${row.name}」？`, label)
  await adminApi.toggleMerchant(row.id, !row.enabled)
  ElMessage.success(`已${label}`)
  load()
}

function openResetPwd(row) {
  resetDialog.id = row.id
  resetDialog.password = ''
  resetDialog.visible = true
}

async function doResetPwd() {
  if (!resetDialog.password) {
    ElMessage.warning('请输入新密码')
    return
  }
  await adminApi.resetMerchantPassword(resetDialog.id, resetDialog.password)
  ElMessage.success('密码已重置')
  resetDialog.visible = false
}

async function openCredentials(row) {
  credDialog.id = row.id
  credDialog.name = row.name
  credDialog.appId = ''
  credDialog.appSecret = ''
  credDialog.visible = true
  const res = await adminApi.getMerchantCredentials(row.id)
  credDialog.appId = res.data.appId
  credDialog.appSecret = res.data.appSecret
}

async function doResetSecret() {
  await ElMessageBox.confirm('重置后旧 Secret 立即失效，已集成的系统需同步更新，确认重置？', '重置 Secret', { type: 'warning' })
  credDialog.resetting = true
  try {
    const res = await adminApi.resetMerchantSecret(credDialog.id)
    credDialog.appSecret = res.data.appSecret
    ElMessage.success('Secret 已重置')
  } finally { credDialog.resetting = false }
}

function copy(text) {
  navigator.clipboard.writeText(text)
  ElMessage.success('已复制')
}

onMounted(load)
</script>
