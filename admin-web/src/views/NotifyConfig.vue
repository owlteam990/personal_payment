<template>
  <el-row :gutter="24">
    <!-- 飞书配置 -->
    <el-col :span="12">
      <el-card shadow="never" header="飞书通知配置" v-loading="loading">
        <el-alert type="info" :closable="false" style="margin-bottom:16px"
          description="商家点击飞书卡片按钮后，飞书回调 /api/notify/feishu/callback 完成确认" />
        <el-form :model="feishu" label-width="120px">
          <el-form-item label="启用飞书通知">
            <el-switch v-model="feishu.enabled" @change="saveFeishu" />
          </el-form-item>
          <el-form-item label="App ID">
            <el-input v-model="feishu.appId" placeholder="cli_xxxxxxxx" clearable />
          </el-form-item>
          <el-form-item label="App Secret">
            <el-input v-model="feishu.appSecret" type="password"
              placeholder="已保存（留空则不修改）" show-password clearable />
          </el-form-item>
          <el-form-item label="接收人 open_id">
            <el-input v-model="feishu.receiveId" placeholder="ou_xxxxxxxx" clearable />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :loading="feishu.saving" @click="saveFeishu">保存配置</el-button>
            <el-button :loading="feishu.testing" @click="testFeishu">发送测试消息</el-button>
          </el-form-item>
        </el-form>
      </el-card>
    </el-col>

    <!-- Telegram 配置 -->
    <el-col :span="12">
      <el-card shadow="never" header="Telegram Bot 配置" v-loading="loading">
        <el-alert type="info" :closable="false" style="margin-bottom:16px"
          description="商家点击 Inline Keyboard 按钮后，Telegram 回调 /api/notify/telegram/callback 完成确认" />
        <el-form :model="telegram" label-width="120px">
          <el-form-item label="启用 Telegram">
            <el-switch v-model="telegram.enabled" @change="saveTelegram" />
          </el-form-item>
          <el-form-item label="Bot Token">
            <el-input v-model="telegram.botToken" type="password"
              placeholder="已保存（留空则不修改）" show-password clearable />
          </el-form-item>
          <el-form-item label="Chat ID">
            <el-input v-model="telegram.chatId" placeholder="你的 chat_id" clearable />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :loading="telegram.saving" @click="saveTelegram">保存配置</el-button>
            <el-button :loading="telegram.testing" @click="testTelegram">发送测试消息</el-button>
          </el-form-item>
        </el-form>
      </el-card>
    </el-col>

    <!-- Webhook 地址 -->
    <el-col :span="24" style="margin-top:24px">
      <el-card shadow="never" header="Webhook 回调地址（告知通知平台）">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="飞书事件订阅 URL">
            <el-input readonly :value="`${backendOrigin}/api/notify/feishu/callback`">
              <template #append>
                <el-button @click="copy(`${backendOrigin}/api/notify/feishu/callback`)">复制</el-button>
              </template>
            </el-input>
          </el-descriptions-item>
          <el-descriptions-item label="Telegram Webhook URL">
            <el-input readonly :value="`${backendOrigin}/api/notify/telegram/callback`">
              <template #append>
                <el-button @click="copy(`${backendOrigin}/api/notify/telegram/callback`)">复制</el-button>
              </template>
            </el-input>
          </el-descriptions-item>
        </el-descriptions>
      </el-card>
    </el-col>
  </el-row>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { adminApi } from '../api'

const backendOrigin = window.location.origin.replace(':3002', ':8080')
const loading = ref(false)

const feishu = reactive({
  enabled: false, appId: '', appSecret: '', receiveId: '',
  saving: false, testing: false
})
const telegram = reactive({
  enabled: false, botToken: '', chatId: '',
  saving: false, testing: false
})

async function load() {
  loading.value = true
  try {
    const res = await adminApi.getNotifyConfig()
    const f = res.data.feishu || {}
    feishu.enabled = !!f.enabled
    feishu.appId = f.appId || ''
    feishu.appSecret = f.appSecret || ''
    feishu.receiveId = f.receiveId || ''

    const t = res.data.telegram || {}
    telegram.enabled = !!t.enabled
    telegram.botToken = t.botToken || ''
    telegram.chatId = t.chatId || ''
  } catch {
    // 未配置时静默忽略
  } finally {
    loading.value = false
  }
}

async function saveFeishu() {
  feishu.saving = true
  try {
    await adminApi.saveFeishuConfig({
      enabled: feishu.enabled,
      appId: feishu.appId,
      appSecret: feishu.appSecret,
      receiveId: feishu.receiveId
    })
    ElMessage.success('飞书配置已保存')
    load()
  } finally {
    feishu.saving = false
  }
}

async function saveTelegram() {
  telegram.saving = true
  try {
    await adminApi.saveTelegramConfig({
      enabled: telegram.enabled,
      botToken: telegram.botToken,
      chatId: telegram.chatId
    })
    ElMessage.success('Telegram 配置已保存')
    load()
  } finally {
    telegram.saving = false
  }
}

async function testFeishu() {
  feishu.testing = true
  try {
    await adminApi.testFeishu()
    ElMessage.success('测试消息已发送，请在飞书查收')
  } finally {
    feishu.testing = false
  }
}

async function testTelegram() {
  telegram.testing = true
  try {
    await adminApi.testTelegram()
    ElMessage.success('测试消息已发送，请在 Telegram 查收')
  } finally {
    telegram.testing = false
  }
}

function copy(text) {
  navigator.clipboard.writeText(text)
  ElMessage.success('已复制')
}

onMounted(load)
</script>
