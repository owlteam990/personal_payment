<template>
  <div class="api-docs">
    <!-- 顶部标题栏 -->
    <div class="docs-header">
      <div>
        <h2 style="margin:0 0 4px">开放 API 接入文档</h2>
        <span style="color:#888;font-size:13px">v1.0 · 通过 App ID + 签名验证身份，无需 JWT Token</span>
      </div>
      <el-tag type="success" size="large">base: {{ baseUrl }}/open/api/v1</el-tag>
    </div>

    <!-- 密钥卡片（核心，放最顶部） -->
    <el-card shadow="never" class="key-card">
      <template #header>
        <span style="font-weight:600">你的 API 密钥</span>
        <el-button v-if="!store.isAdmin" size="small" style="float:right" @click="loadCred">刷新</el-button>
      </template>
      <div v-if="store.isAdmin" style="color:#888;font-size:13px">
        Admin 账号无需直接调用开放 API。请在「商户管理」→「API密钥」查看各商户的密钥。
      </div>
      <el-descriptions v-else :column="1" border v-loading="credLoading">
        <el-descriptions-item label="App ID">
          <el-input readonly :value="cred.appId" style="max-width:380px">
            <template #append><el-button @click="copy(cred.appId)">复制</el-button></template>
          </el-input>
        </el-descriptions-item>
        <el-descriptions-item label="App Secret">
          <el-input readonly :value="cred.appSecret" type="password" show-password style="max-width:380px">
            <template #append>
              <el-button @click="copy(cred.appSecret)">复制</el-button>
            </template>
          </el-input>
          <div style="color:#f56c6c;font-size:12px;margin-top:6px">Secret 请勿泄露，如怀疑泄露请联系管理员重置</div>
        </el-descriptions-item>
      </el-descriptions>
    </el-card>

    <!-- 目录导航 -->
    <el-card shadow="never" style="margin-bottom:20px">
      <div class="toc">
        <a v-for="item in toc" :key="item.id" :href="'#'+item.id">{{ item.label }}</a>
      </div>
    </el-card>

    <!-- 1. 接入流程 -->
    <section id="flow">
      <h3 class="section-title">1. 接入流程</h3>
      <el-card shadow="never">
        <el-steps direction="vertical" :active="3" finish-status="success">
          <el-step title="获取密钥" description="在本页顶部复制 App ID 和 App Secret，妥善保存 Secret。" />
          <el-step title="创建订单" description="商户服务端调用「创建订单」接口，获取二维码（qrCode）和支付链接（payUrl），展示给买家扫码付款。" />
          <el-step title="接收回调" description="在你的服务端部署回调接口，收到系统 POST 请求后验签，status=2 时发货/开通服务。" />
        </el-steps>
      </el-card>
    </section>

    <!-- 2. 通用规范 -->
    <section id="common">
      <h3 class="section-title">2. 通用规范</h3>
      <el-card shadow="never">
        <el-table :data="commonRules" :show-header="false" style="margin-bottom:16px">
          <el-table-column prop="k" label="" width="160" />
          <el-table-column prop="v" label="" />
        </el-table>
        <div class="sub-title">每个请求必须携带的公共参数</div>
        <el-table :data="commonParams" border style="margin-top:8px">
          <el-table-column prop="name" label="参数" width="130" />
          <el-table-column prop="type" label="类型" width="90" />
          <el-table-column prop="required" label="必填" width="70" />
          <el-table-column prop="desc" label="说明" />
        </el-table>
        <div class="sub-title" style="margin-top:16px">统一响应结构</div>
        <pre class="code-block">{{ commonRespExample }}</pre>
      </el-card>
    </section>

    <!-- 3. 签名算法 -->
    <section id="sign">
      <h3 class="section-title">3. 签名算法</h3>
      <el-card shadow="never">
        <el-steps :active="4" simple>
          <el-step title="收集参数" description="去掉 sign，去掉空值" />
          <el-step title="字典序排序" description="按 key ASCII 升序" />
          <el-step title="追加密钥" description='末尾追加 &key={appSecret}' />
          <el-step title="MD5" description="结果取 32 位小写十六进制" />
        </el-steps>
        <el-alert type="warning" :closable="false" style="margin:16px 0">
          <ul style="margin:0;padding-left:20px;line-height:2">
            <li><b>sign 字段本身不参与签名</b></li>
            <li>值为空字符串或 null 的字段不参与签名</li>
            <li>签名中参数值不做 URL 编码</li>
            <li>整个字符串统一 UTF-8 编码</li>
          </ul>
        </el-alert>
        <div class="sub-title">Python 示例</div>
        <pre class="code-block">{{ signExample }}</pre>
      </el-card>
    </section>

    <!-- 4. 创建订单 -->
    <section id="create">
      <h3 class="section-title">4. 创建订单</h3>
      <el-card shadow="never">
        <el-tag type="danger" style="margin-bottom:12px">POST &nbsp;/open/api/v1/order/create</el-tag>
        <div style="color:#888;font-size:13px;margin-bottom:16px">Content-Type: application/json</div>

        <div class="sub-title">请求参数</div>
        <el-table :data="createParams" border>
          <el-table-column prop="name" label="参数" width="140" />
          <el-table-column prop="type" label="类型" width="90" />
          <el-table-column prop="required" label="必填" width="70">
            <template #default="{ row }">
              <el-tag :type="row.required === '是' ? 'danger' : 'info'" size="small">{{ row.required }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="desc" label="说明" />
        </el-table>

        <div class="sub-title" style="margin-top:16px">响应参数</div>
        <el-table :data="createRespParams" border>
          <el-table-column prop="name" label="参数" width="140" />
          <el-table-column prop="type" label="类型" width="90" />
          <el-table-column prop="desc" label="说明" />
        </el-table>

        <el-alert type="info" :closable="false" style="margin:16px 0" title="尾差说明">
          系统在原始金额上增加 0.01~0.99 元的尾差来唯一识别每笔订单（如原价 98.00 元，实付可能是 98.02 元）。
          <b>展示给买家的金额必须以响应中的 payAmount 为准</b>，原始 amount 仅用于商户侧记录。
        </el-alert>

        <div class="sub-title">请求示例</div>
        <pre class="code-block">{{ createReqExample }}</pre>
        <div class="sub-title" style="margin-top:12px">响应示例</div>
        <pre class="code-block">{{ createRespExample }}</pre>
      </el-card>
    </section>

    <!-- 5. 查询订单 -->
    <section id="query">
      <h3 class="section-title">5. 查询订单</h3>
      <el-card shadow="never">
        <el-tag type="success" style="margin-bottom:12px">GET &nbsp;/open/api/v1/order/query</el-tag>

        <div class="sub-title">请求参数</div>
        <el-table :data="queryParams" border>
          <el-table-column prop="name" label="参数" width="140" />
          <el-table-column prop="type" label="类型" width="90" />
          <el-table-column prop="required" label="必填" width="90">
            <template #default="{ row }">
              <el-tag :type="row.required === '是' ? 'danger' : row.required === '二选一' ? 'warning' : 'info'" size="small">{{ row.required }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="desc" label="说明" />
        </el-table>

        <div class="sub-title" style="margin-top:16px">响应参数</div>
        <el-table :data="queryRespParams" border>
          <el-table-column prop="name" label="参数" width="140" />
          <el-table-column prop="type" label="类型" width="90" />
          <el-table-column prop="desc" label="说明" />
        </el-table>

        <div class="sub-title" style="margin-top:16px">请求示例</div>
        <pre class="code-block">{{ queryReqExample }}</pre>
        <div class="sub-title" style="margin-top:12px">响应示例</div>
        <pre class="code-block">{{ queryRespExample }}</pre>
      </el-card>
    </section>

    <!-- 6. 异步回调 -->
    <section id="notify">
      <h3 class="section-title">6. 异步回调</h3>
      <el-card shadow="never">
        <el-alert type="info" :closable="false" style="margin-bottom:16px">
          商家在管理后台确认收款、或系统关闭超时订单时，自动向创建订单时传入的 <b>notifyUrl</b> 发送 POST 请求。
          最多重试 3 次（间隔 30 秒）。
        </el-alert>

        <div class="sub-title">回调参数</div>
        <el-table :data="notifyParams" border>
          <el-table-column prop="name" label="参数" width="140" />
          <el-table-column prop="type" label="类型" width="90" />
          <el-table-column prop="desc" label="说明" />
        </el-table>

        <div class="sub-title" style="margin-top:16px">处理规范</div>
        <el-timeline style="margin:12px 0 0 12px">
          <el-timeline-item type="danger" hollow>
            <b>必须验签</b>：用相同签名算法验证 sign 字段，防止伪造回调
          </el-timeline-item>
          <el-timeline-item type="warning" hollow>
            <b>幂等处理</b>：同一 tradeNo 可能收到多次回调，用 tradeNo 做去重
          </el-timeline-item>
          <el-timeline-item type="success" hollow>
            <b>快速响应</b>：处理完成后必须返回 HTTP 200，否则触发重试
          </el-timeline-item>
          <el-timeline-item hollow>
            <b>验证金额</b>：以回调中 payAmount 为准核对实际到账金额
          </el-timeline-item>
        </el-timeline>

        <div class="sub-title" style="margin-top:16px">回调示例</div>
        <pre class="code-block">{{ notifyExample }}</pre>
        <div class="sub-title" style="margin-top:12px">回调处理示例（Python / Flask）</div>
        <pre class="code-block">{{ notifyHandlerExample }}</pre>
      </el-card>
    </section>

    <!-- 7. 订单状态码 -->
    <section id="status">
      <h3 class="section-title">7. 订单状态码</h3>
      <el-card shadow="never">
        <el-table :data="statusCodes" border>
          <el-table-column prop="value" label="status 值" width="120">
            <template #default="{ row }">
              <el-tag :type="row.tagType" size="small">{{ row.value }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="desc" label="描述" width="120" />
          <el-table-column prop="note" label="说明" />
        </el-table>
      </el-card>
    </section>

    <!-- 8. 常见错误 -->
    <section id="errors">
      <h3 class="section-title">8. 常见错误</h3>
      <el-card shadow="never">
        <el-table :data="errorList" border>
          <el-table-column prop="msg" label="错误信息" width="300" />
          <el-table-column prop="reason" label="原因" width="200" />
          <el-table-column prop="fix" label="解决方法" />
        </el-table>
      </el-card>
    </section>

    <!-- 9. 代码示例 -->
    <section id="code">
      <h3 class="section-title">9. 代码示例</h3>
      <el-card shadow="never">
        <el-tabs v-model="codeTab">
          <el-tab-pane label="Python" name="python">
            <pre class="code-block">{{ pythonCode }}</pre>
          </el-tab-pane>
          <el-tab-pane label="PHP" name="php">
            <pre class="code-block">{{ phpCode }}</pre>
          </el-tab-pane>
          <el-tab-pane label="Java" name="java">
            <pre class="code-block">{{ javaCode }}</pre>
          </el-tab-pane>
          <el-tab-pane label="Node.js" name="node">
            <pre class="code-block">{{ nodeCode }}</pre>
          </el-tab-pane>
        </el-tabs>
      </el-card>
    </section>

  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { adminApi } from '../api'
import { useAdminStore } from '../store/admin'

const store = useAdminStore()
const baseUrl = window.location.origin.replace(':3002', ':8080')
const credLoading = ref(false)
const codeTab = ref('python')
const cred = ref({ appId: '加载中...', appSecret: '加载中...' })

async function loadCred() {
  if (store.isAdmin || !store.merchantId) { return }
  credLoading.value = true
  try {
    const res = await adminApi.getMerchantCredentials(store.merchantId)
    cred.value = res.data
  } catch {
    cred.value = { appId: '获取失败', appSecret: '获取失败' }
  } finally {
    credLoading.value = false
  }
}

function copy(text) {
  if (!text || text === '加载中...') { return }
  navigator.clipboard.writeText(text)
  ElMessage.success('已复制')
}

onMounted(loadCred)

// ─── 目录 ───────────────────────────────────────────
const toc = [
  { id: 'flow',   label: '1. 接入流程' },
  { id: 'common', label: '2. 通用规范' },
  { id: 'sign',   label: '3. 签名算法' },
  { id: 'create', label: '4. 创建订单' },
  { id: 'query',  label: '5. 查询订单' },
  { id: 'notify', label: '6. 异步回调' },
  { id: 'status', label: '7. 状态码' },
  { id: 'errors', label: '8. 常见错误' },
  { id: 'code',   label: '9. 代码示例' },
]

// ─── 数据表格 ─────────────────────────────────────────
const commonRules = [
  { k: '通信协议', v: 'HTTPS（开发调试可用 HTTP）' },
  { k: '字符编码', v: 'UTF-8' },
  { k: '创建订单', v: 'POST，Body 传 JSON（Content-Type: application/json）' },
  { k: '查询订单', v: 'GET，QueryString 传参' },
  { k: '时间格式', v: '毫秒级时间戳（13 位整数字符串）' },
  { k: '金额格式', v: '字符串，单位元，保留两位小数，如 "9.90"' },
]

const commonParams = [
  { name: 'appId',     type: 'string', required: '是', desc: '管理后台分配的 App ID' },
  { name: 'timestamp', type: 'string', required: '是', desc: '当前毫秒时间戳，与服务器时差不超过 5 分钟' },
  { name: 'nonce',     type: 'string', required: '是', desc: '随机字符串（建议 UUID 去连字符），长度 8~32 位，防重放' },
  { name: 'sign',      type: 'string', required: '是', desc: '请求签名，算法见第 3 节' },
]

const createParams = [
  { name: 'appId',        type: 'string', required: '是', desc: 'App ID（公共参数）' },
  { name: 'timestamp',    type: 'string', required: '是', desc: '毫秒时间戳（公共参数）' },
  { name: 'nonce',        type: 'string', required: '是', desc: '随机字符串（公共参数）' },
  { name: 'sign',         type: 'string', required: '是', desc: '请求签名（公共参数）' },
  { name: 'outTradeNo',   type: 'string', required: '是', desc: '商户侧唯一订单号，同一商户下不可重复，建议 {前缀}_{UUID}' },
  { name: 'amount',       type: 'string', required: '是', desc: '订单金额（元），如 "98.00"' },
  { name: 'payType',      type: 'int',    required: '是', desc: '支付方式：1=微信  2=支付宝' },
  { name: 'subject',      type: 'string', required: '是', desc: '商品名称，最长 200 字符' },
  { name: 'notifyUrl',    type: 'string', required: '是', desc: '支付结果异步回调地址，必须可公网访问' },
  { name: 'buyerContact', type: 'string', required: '否', desc: '买家联系方式（邮箱或手机号）' },
]

const createRespParams = [
  { name: 'tradeNo',    type: 'string', desc: '系统订单号（全局唯一），用于查询和对账' },
  { name: 'outTradeNo', type: 'string', desc: '商户侧订单号（原样返回）' },
  { name: 'payAmount',  type: 'string', desc: '实际应付金额（元，含尾差），买家必须按此金额付款' },
  { name: 'payType',    type: 'int',    desc: '支付方式' },
  { name: 'qrCode',     type: 'string', desc: '支付二维码（data:image/png;base64,… 格式），可直接放入 <img> 标签' },
  { name: 'payUrl',     type: 'string', desc: '买家支付页面链接，可直接跳转或分享' },
  { name: 'expireTime', type: 'string', desc: '订单过期时间（格式 yyyy-MM-dd HH:mm:ss），默认 15 分钟' },
]

const queryParams = [
  { name: 'appId',       type: 'string', required: '是',   desc: 'App ID（公共参数）' },
  { name: 'timestamp',   type: 'string', required: '是',   desc: '毫秒时间戳（公共参数）' },
  { name: 'nonce',       type: 'string', required: '是',   desc: '随机字符串（公共参数）' },
  { name: 'sign',        type: 'string', required: '是',   desc: '请求签名（公共参数）' },
  { name: 'tradeNo',     type: 'string', required: '二选一', desc: '系统订单号' },
  { name: 'outTradeNo',  type: 'string', required: '二选一', desc: '商户侧订单号' },
]

const queryRespParams = [
  { name: 'tradeNo',    type: 'string', desc: '系统订单号' },
  { name: 'outTradeNo', type: 'string', desc: '商户侧订单号' },
  { name: 'status',     type: 'int',    desc: '订单状态，见第 7 节' },
  { name: 'statusDesc', type: 'string', desc: '状态描述' },
  { name: 'payAmount',  type: 'string', desc: '实际应付金额（元）' },
  { name: 'payType',    type: 'int',    desc: '支付方式' },
  { name: 'subject',    type: 'string', desc: '商品名称' },
  { name: 'createdAt',  type: 'string', desc: '创建时间' },
  { name: 'paidAt',     type: 'string', desc: '商家确认收款时间，未确认时为 null' },
]

const notifyParams = [
  { name: 'appId',      type: 'string', desc: 'App ID' },
  { name: 'tradeNo',    type: 'string', desc: '系统订单号' },
  { name: 'outTradeNo', type: 'string', desc: '商户侧订单号' },
  { name: 'status',     type: 'int',    desc: '订单最终状态：2=已完成  3=已关闭' },
  { name: 'statusDesc', type: 'string', desc: '状态描述' },
  { name: 'payAmount',  type: 'string', desc: '实际应付金额（元）' },
  { name: 'timestamp',  type: 'string', desc: '回调发送时间的毫秒时间戳' },
  { name: 'nonce',      type: 'string', desc: '随机字符串' },
  { name: 'sign',       type: 'string', desc: '回调签名，商户必须验签后再处理业务' },
]

const statusCodes = [
  { value: '0', desc: '待付款',  tagType: 'info',    note: '订单已创建，等待买家扫码付款' },
  { value: '1', desc: '待确认',  tagType: 'warning', note: '买家已点击"我已付款"，等待商家在管理后台确认' },
  { value: '2', desc: '已完成',  tagType: 'success', note: '商家已确认收款，此状态触发异步回调' },
  { value: '3', desc: '已关闭',  tagType: 'danger',  note: '超时未付款或商家主动关闭，此状态也触发异步回调' },
]

const errorList = [
  { msg: 'appId 无效或商户已禁用',          reason: 'appId 不存在或商户被禁用',      fix: '检查 appId；联系管理员确认商户状态' },
  { msg: '签名验证失败，请检查签名算法',     reason: '签名计算错误',                   fix: '检查参数排序、空值过滤、appSecret 是否正确' },
  { msg: 'timestamp 与服务器时差超过 5 分钟', reason: '本地时间不准',                 fix: '同步 NTP 时间' },
  { msg: 'outTradeNo 已存在',               reason: '商户订单号重复提交',              fix: '每次新订单使用不同的 outTradeNo' },
  { msg: '该支付方式暂未开放',              reason: '商户未配置对应收款码',            fix: '在「收款码管理」上传对应支付方式的收款码' },
  { msg: '当前下单人数过多，请稍后再试',     reason: '同金额并发订单超过 99 笔',       fix: '稍后重试' },
]

// ─── 代码示例（使用真实 appId/appSecret 填充） ────────────────
const appId = computed(() => cred.value.appId || 'YOUR_APP_ID')
const appSecret = computed(() => cred.value.appSecret || 'YOUR_APP_SECRET')

const commonRespExample = `{
  "code": 0,
  "message": "success",
  "data": { ... }
}`

const signExample = computed(() => `import hashlib

def sign(params: dict, secret: str) -> str:
    # 过滤空值，按 key 字典序排序，拼接，末尾追加密钥
    filtered = {k: v for k, v in params.items() if v}
    sorted_str = "&".join(f"{k}={v}" for k, v in sorted(filtered.items()))
    raw = sorted_str + f"&key={secret}"
    return hashlib.md5(raw.encode("utf-8")).hexdigest()

# 验证
params = {
    "appId":      "${appId.value}",
    "timestamp":  "1714000000000",
    "nonce":      "d8f3a1b2c4e5f6a7",
    "outTradeNo": "ORDER_001",
    "amount":     "98.00",
    "payType":    "1",
    "subject":    "VIP会员",
    "notifyUrl":  "https://example.com/notify",
}
print(sign(params, "${appSecret.value}"))`)

const createReqExample = computed(() => `POST /open/api/v1/order/create
Content-Type: application/json

{
  "appId":      "${appId.value}",
  "timestamp":  "1714000000000",
  "nonce":      "d8f3a1b2c4e5f6a7",
  "sign":       "<按签名算法计算>",
  "outTradeNo": "VIP_20260422_001",
  "amount":     "98.00",
  "payType":    1,
  "subject":    "年度VIP会员",
  "notifyUrl":  "https://your-server.com/pay/notify",
  "buyerContact": "user@example.com"
}`)

const createRespExample = `HTTP/1.1 200 OK

{
  "code": 0,
  "message": "success",
  "data": {
    "tradeNo":    "20260422160532847181",
    "outTradeNo": "VIP_20260422_001",
    "payAmount":  "98.02",
    "payType":    1,
    "qrCode":     "data:image/png;base64,iVBORw0KGgo...",
    "payUrl":     "https://your-domain.com/order/20260422160532847181/pay",
    "expireTime": "2026-04-22 16:20:32"
  }
}`

const queryReqExample = computed(() => `GET /open/api/v1/order/query?appId=${appId.value}&timestamp=1714000000000&nonce=xyz789&sign=<签名>&tradeNo=20260422160532847181`)

const queryRespExample = `HTTP/1.1 200 OK

{
  "code": 0,
  "message": "success",
  "data": {
    "tradeNo":    "20260422160532847181",
    "outTradeNo": "VIP_20260422_001",
    "status":     2,
    "statusDesc": "已完成",
    "payAmount":  "98.02",
    "payType":    1,
    "subject":    "年度VIP会员",
    "createdAt":  "2026-04-22 16:05:32",
    "paidAt":     "2026-04-22 16:08:15"
  }
}`

const notifyExample = `POST https://your-server.com/pay/notify
Content-Type: application/json

{
  "appId":      "APPabc123456",
  "tradeNo":    "20260422160532847181",
  "outTradeNo": "VIP_20260422_001",
  "status":     2,
  "statusDesc": "已完成",
  "payAmount":  "98.02",
  "timestamp":  "1714000200000",
  "nonce":      "ab12cd34ef56",
  "sign":       "a1b2c3d4e5f6a7b8c9d0e1f2a3b4c5d6"
}`

const notifyHandlerExample = computed(() => `# Flask 示例
from flask import Flask, request, jsonify
import hashlib

app = Flask(__name__)
APP_SECRET = "${appSecret.value}"

def verify_sign(payload):
    received = payload.pop("sign", "")
    filtered = {k: v for k, v in payload.items() if v}
    raw = "&".join(f"{k}={v}" for k, v in sorted(filtered.items()))
    raw += f"&key={APP_SECRET}"
    expected = hashlib.md5(raw.encode()).hexdigest()
    return received == expected

@app.post("/pay/notify")
def notify():
    data = request.json.copy()
    if not verify_sign(data):
        return jsonify({"code": 1, "message": "invalid sign"}), 400

    trade_no = request.json["tradeNo"]
    status   = request.json["status"]

    if status == 2:
        # 支付成功 → 执行发货/开通服务逻辑
        pass
    elif status == 3:
        # 订单关闭
        pass

    return jsonify({"code": 0})  # 必须返回 HTTP 200`)

const pythonCode = computed(() => `import hashlib, time, uuid
import requests

APP_ID     = "${appId.value}"
APP_SECRET = "${appSecret.value}"
BASE_URL   = "${baseUrl}"

def sign(params: dict, secret: str) -> str:
    filtered = {k: v for k, v in params.items() if v}
    raw = "&".join(f"{k}={v}" for k, v in sorted(filtered.items()))
    return hashlib.md5((raw + f"&key={secret}").encode()).hexdigest()

def create_order(out_trade_no, amount, subject, notify_url, pay_type=1):
    params = {
        "appId":      APP_ID,
        "timestamp":  str(int(time.time() * 1000)),
        "nonce":      uuid.uuid4().hex,
        "outTradeNo": out_trade_no,
        "amount":     amount,
        "payType":    str(pay_type),
        "subject":    subject,
        "notifyUrl":  notify_url,
    }
    params["sign"] = sign(params, APP_SECRET)
    return requests.post(f"{BASE_URL}/open/api/v1/order/create", json=params).json()

def query_order(trade_no):
    params = {
        "appId":     APP_ID,
        "timestamp": str(int(time.time() * 1000)),
        "nonce":     uuid.uuid4().hex,
        "tradeNo":   trade_no,
    }
    params["sign"] = sign(params, APP_SECRET)
    return requests.get(f"{BASE_URL}/open/api/v1/order/query", params=params).json()

# 使用示例
result = create_order("ORDER_001", "98.00", "年度VIP", "https://example.com/notify")
if result["code"] == 0:
    print("订单号:", result["data"]["tradeNo"])
    print("实付金额:", result["data"]["payAmount"])
    print("支付链接:", result["data"]["payUrl"])`)

const phpCode = computed(() => `<?php
define('APP_ID',     '${appId.value}');
define('APP_SECRET', '${appSecret.value}');
define('BASE_URL',   '${baseUrl}');

function makeSign(array $params, string $secret): string {
    $filtered = array_filter($params, fn($v) => $v !== null && $v !== '');
    ksort($filtered);
    $parts = array_map(fn($k, $v) => "$k=$v", array_keys($filtered), $filtered);
    return md5(implode('&', $parts) . "&key=$secret");
}

function createOrder(string $outTradeNo, string $amount, string $subject, string $notifyUrl): array {
    $params = [
        'appId'      => APP_ID,
        'timestamp'  => (string)(int)(microtime(true) * 1000),
        'nonce'      => bin2hex(random_bytes(8)),
        'outTradeNo' => $outTradeNo,
        'amount'     => $amount,
        'payType'    => '1',
        'subject'    => $subject,
        'notifyUrl'  => $notifyUrl,
    ];
    $params['sign'] = makeSign($params, APP_SECRET);

    $ch = curl_init(BASE_URL . '/open/api/v1/order/create');
    curl_setopt_array($ch, [
        CURLOPT_POST           => true,
        CURLOPT_POSTFIELDS     => json_encode($params),
        CURLOPT_HTTPHEADER     => ['Content-Type: application/json'],
        CURLOPT_RETURNTRANSFER => true,
    ]);
    $resp = curl_exec($ch);
    curl_close($ch);
    return json_decode($resp, true);
}

// 回调验签
function verifyNotify(array $payload): bool {
    $sign = $payload['sign'] ?? '';
    unset($payload['sign']);
    return $sign === makeSign($payload, APP_SECRET);
}`)

const javaCode = computed(() => `import java.math.BigInteger;
import java.net.URI;
import java.net.http.*;
import java.security.MessageDigest;
import java.util.*;

public class PayClient {
    private static final String APP_ID     = "${appId.value}";
    private static final String APP_SECRET = "${appSecret.value}";
    private static final String BASE_URL   = "${baseUrl}";

    public static String sign(Map<String, String> params, String secret) throws Exception {
        TreeMap<String, String> sorted = new TreeMap<>();
        params.forEach((k, v) -> { if (v != null && !v.isEmpty()) sorted.put(k, v); });
        StringBuilder sb = new StringBuilder();
        sorted.forEach((k, v) -> { if (sb.length() > 0) sb.append('&'); sb.append(k).append('=').append(v); });
        sb.append("&key=").append(secret);
        byte[] bytes = MessageDigest.getInstance("MD5").digest(sb.toString().getBytes("UTF-8"));
        return String.format("%032x", new BigInteger(1, bytes));
    }

    public static String createOrder(String outTradeNo, String amount,
                                     String subject, String notifyUrl) throws Exception {
        Map<String, String> p = new LinkedHashMap<>();
        p.put("appId",      APP_ID);
        p.put("timestamp",  String.valueOf(System.currentTimeMillis()));
        p.put("nonce",      UUID.randomUUID().toString().replace("-", ""));
        p.put("outTradeNo", outTradeNo);
        p.put("amount",     amount);
        p.put("payType",    "1");
        p.put("subject",    subject);
        p.put("notifyUrl",  notifyUrl);
        p.put("sign",       sign(p, APP_SECRET));

        var req = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/open/api/v1/order/create"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(toJson(p)))
                .build();
        return HttpClient.newHttpClient().send(req, HttpResponse.BodyHandlers.ofString()).body();
    }

    private static String toJson(Map<String, String> m) {
        StringBuilder sb = new StringBuilder("{");
        m.forEach((k, v) -> sb.append('"').append(k).append("\":\"").append(v).append("\","));
        return sb.deleteCharAt(sb.length()-1).append("}").toString();
    }
}`)

const nodeCode = computed(() => `const crypto = require('crypto');

const APP_ID     = '${appId.value}';
const APP_SECRET = '${appSecret.value}';
const BASE_URL   = '${baseUrl}';

function sign(params, secret) {
    const filtered = Object.fromEntries(
        Object.entries(params).filter(([, v]) => v != null && v !== '')
    );
    const raw = Object.keys(filtered).sort()
        .map(k => \`\${k}=\${filtered[k]}\`).join('&') + \`&key=\${secret}\`;
    return crypto.createHash('md5').update(raw, 'utf8').digest('hex');
}

async function createOrder({ outTradeNo, amount, subject, notifyUrl, payType = 1 }) {
    const params = {
        appId:      APP_ID,
        timestamp:  String(Date.now()),
        nonce:      crypto.randomBytes(8).toString('hex'),
        outTradeNo, amount, subject, notifyUrl,
        payType:    String(payType),
    };
    params.sign = sign(params, APP_SECRET);

    const res = await fetch(\`\${BASE_URL}/open/api/v1/order/create\`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(params),
    });
    return res.json();
}

async function queryOrder(tradeNo) {
    const params = {
        appId: APP_ID, timestamp: String(Date.now()),
        nonce: crypto.randomBytes(8).toString('hex'), tradeNo,
    };
    params.sign = sign(params, APP_SECRET);
    const url = new URL(\`\${BASE_URL}/open/api/v1/order/query\`);
    Object.entries(params).forEach(([k, v]) => url.searchParams.set(k, v));
    return (await fetch(url)).json();
}

// Express 回调处理
// app.post('/pay/notify', (req, res) => {
//     const { sign: s, ...rest } = req.body;
//     if (sign(rest, APP_SECRET) !== s) return res.status(400).send('invalid sign');
//     if (req.body.status === 2) { /* 支付成功 */ }
//     res.json({ code: 0 });
// });`)
</script>

<style scoped>
.api-docs { max-width: 1000px; margin: 0 auto; }

.docs-header {
  display: flex; justify-content: space-between; align-items: flex-start;
  margin-bottom: 20px;
}

.key-card { margin-bottom: 20px; border: 2px solid #409eff33; }

.toc {
  display: flex; flex-wrap: wrap; gap: 8px;
}
.toc a {
  text-decoration: none; color: #409eff; font-size: 13px;
  padding: 4px 10px; border-radius: 4px; background: #ecf5ff;
  transition: background .2s;
}
.toc a:hover { background: #d9ecff; }

section { margin-bottom: 24px; }

.section-title {
  font-size: 17px; font-weight: 700; margin: 0 0 12px;
  padding-left: 10px; border-left: 4px solid #409eff;
}

.sub-title {
  font-size: 13px; font-weight: 600; color: #303133; margin-bottom: 8px;
}

.code-block {
  background: #1e1e1e; color: #d4d4d4;
  border-radius: 6px; padding: 16px;
  font-size: 12.5px; line-height: 1.6;
  overflow-x: auto; margin: 0;
  font-family: 'JetBrains Mono', 'Fira Code', Consolas, monospace;
  white-space: pre;
}
</style>
