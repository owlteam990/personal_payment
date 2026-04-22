# 收款系统 · 开放 API 接入文档

> 版本：v1.0 · 更新日期：2026-04-22

---

## 目录

1. [快速开始](#1-快速开始)
2. [接入流程](#2-接入流程)
3. [通用规范](#3-通用规范)
4. [签名算法](#4-签名算法)
5. [创建订单](#5-创建订单)
6. [查询订单](#6-查询订单)
7. [异步回调](#7-异步回调)
8. [状态码说明](#8-状态码说明)
9. [常见错误](#9-常见错误)
10. [代码示例](#10-代码示例)

---

## 1. 快速开始

**三步完成接入：**

```
① 登录管理后台 → 商户管理 → 点击「API密钥」→ 获取 appId 和 appSecret
② 商户服务端调用「创建订单」接口，获取支付二维码
③ 配置「异步回调」接收支付结果
```

**接口基础地址**

```
https://your-domain.com
```

> 所有接口路径均以 `/open/api/v1` 为前缀，无需携带 JWT Token。

---

## 2. 接入流程

```
商户服务端                    收款系统                    买家
    │                            │                         │
    │── POST /order/create ──────▶│                         │
    │◀─ {tradeNo, qrCode, ...} ──│                         │
    │                            │                         │
    │── 将 qrCode 展示给买家 ────────────────────────────────▶│
    │                            │                         │
    │                            │◀── 买家扫码付款 ──────────│
    │                            │                         │
    │                            │── 商家确认收款 ──────────▶│（管理后台操作）
    │                            │                         │
    │◀─ POST {notifyUrl} ────────│                         │
    │   status=2 已完成           │                         │
    │                            │                         │
    │── GET /order/query ────────▶│                         │
    │◀─ {status:2, paidAt:...} ──│                         │
```

---

## 3. 通用规范

### 请求格式

| 项目 | 说明 |
|------|------|
| 通信协议 | HTTPS（开发调试可用 HTTP） |
| 字符编码 | UTF-8 |
| 创建订单 | `Content-Type: application/json`，POST Body 传参 |
| 查询订单 | GET QueryString 传参 |
| 时间格式 | 时间戳统一使用**毫秒级**（13 位整数字符串） |
| 金额格式 | 字符串类型，单位**元**，保留两位小数，如 `"9.90"` |

### 通用响应结构

```json
{
  "code": 0,
  "message": "success",
  "data": { ... }
}
```

| 字段 | 类型 | 说明 |
|------|------|------|
| code | int | `0` 表示成功，非 `0` 表示失败 |
| message | string | 成功时为 `"success"`，失败时为错误描述 |
| data | object | 业务数据，失败时为 `null` |

### 公共请求参数

以下参数**每个请求都必须携带**：

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| appId | string | 是 | 管理后台分配的 App ID |
| timestamp | string | 是 | 当前毫秒时间戳，与服务器时差不超过 **5 分钟** |
| nonce | string | 是 | 随机字符串，建议使用 UUID（去掉连字符），长度 8~32 位 |
| sign | string | 是 | 请求签名，算法见第 4 节 |

---

## 4. 签名算法

### 算法步骤

```
第一步：收集参数
  取本次请求所有参数（包含公共参数），去掉 sign 字段，去掉值为空的字段。

第二步：排序拼接
  将剩余参数按 key 的 ASCII 字典序升序排列，
  拼接成 key1=value1&key2=value2&... 格式。

第三步：追加密钥
  在上一步结果末尾追加 &key={appSecret}

第四步：计算签名
  对第三步的字符串做 MD5，取 32 位小写十六进制字符串。
```

### 示例

假设请求参数为：

```
appId      = APPabc123
timestamp  = 1714000000000
nonce      = d8f3a1b2
outTradeNo = ORDER_001
amount     = 9.90
payType    = 1
subject    = VIP会员
notifyUrl  = https://example.com/notify
```

排序后拼接（字典序）：

```
amount=9.90&appId=APPabc123&nonce=d8f3a1b2&notifyUrl=https://example.com/notify&outTradeNo=ORDER_001&payType=1&subject=VIP会员&timestamp=1714000000000
```

追加密钥（假设 appSecret = `your_app_secret`）：

```
amount=9.90&appId=APPabc123&nonce=d8f3a1b2&...&timestamp=1714000000000&key=your_app_secret
```

计算 MD5 → 得到签名字符串（小写）。

### 注意事项

- `sign` 字段本身**不参与**签名计算
- 值为空字符串或 `null` 的字段**不参与**签名
- 签名中的参数值**不做 URL 编码**
- 签名字符串统一使用 **UTF-8** 编码

---

## 5. 创建订单

### 接口信息

```
POST /open/api/v1/order/create
Content-Type: application/json
```

### 请求参数

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| appId | string | 是 | App ID |
| timestamp | string | 是 | 毫秒时间戳 |
| nonce | string | 是 | 随机字符串 |
| sign | string | 是 | 请求签名 |
| outTradeNo | string | 是 | 商户侧唯一订单号，同一商户下不可重复，建议 `{业务前缀}_{UUID}` |
| amount | string | 是 | 订单金额（元），如 `"9.90"` |
| payType | int | 是 | 支付方式：`1`=微信 `2`=支付宝 |
| subject | string | 是 | 商品名称，最长 200 字符 |
| notifyUrl | string | 是 | 支付结果异步回调地址，必须为可公网访问的 HTTPS/HTTP 地址 |
| buyerContact | string | 否 | 买家联系方式（邮箱或手机号），用于发货通知 |

### 响应参数

| 参数 | 类型 | 说明 |
|------|------|------|
| tradeNo | string | 系统订单号（全局唯一），用于后续查询和对账 |
| outTradeNo | string | 商户侧订单号（原样返回） |
| payAmount | string | 实际应付金额（元），含系统自动添加的尾差，**买家必须按此金额付款** |
| payType | int | 支付方式 |
| qrCode | string | 支付二维码（Base64 格式：`data:image/png;base64,...`），可直接用于 `<img>` 标签 |
| payUrl | string | 买家支付页面链接，可直接跳转或发给买家 |
| expireTime | string | 订单过期时间，格式 `yyyy-MM-dd HH:mm:ss`，默认 **15 分钟** |

### 请求示例

```json
POST /open/api/v1/order/create

{
  "appId": "APPabc123456",
  "timestamp": "1714000000000",
  "nonce": "d8f3a1b2c4e5f6a7",
  "sign": "a1b2c3d4e5f6a7b8c9d0e1f2a3b4c5d6",
  "outTradeNo": "VIP_20260422_001",
  "amount": "98.00",
  "payType": 1,
  "subject": "年度VIP会员",
  "notifyUrl": "https://your-server.com/pay/notify",
  "buyerContact": "user@example.com"
}
```

### 响应示例

```json
{
  "code": 0,
  "message": "success",
  "data": {
    "tradeNo": "20260422160532847181",
    "outTradeNo": "VIP_20260422_001",
    "payAmount": "98.02",
    "payType": 1,
    "qrCode": "data:image/png;base64,iVBORw0KGgoAAAANSUhEUg...",
    "payUrl": "https://your-domain.com/order/20260422160532847181/pay",
    "expireTime": "2026-04-22 16:20:32"
  }
}
```

### 尾差说明

> 系统通过在原始金额上增加 0.01~0.99 元的尾差来唯一识别每笔订单（如原价 98.00 元，实付可能是 98.02 元）。**展示给买家的金额必须以 `payAmount` 为准**，原始 `amount` 仅用于商户侧记录。

---

## 6. 查询订单

### 接口信息

```
GET /open/api/v1/order/query
```

### 请求参数

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| appId | string | 是 | App ID |
| timestamp | string | 是 | 毫秒时间戳 |
| nonce | string | 是 | 随机字符串 |
| sign | string | 是 | 请求签名 |
| tradeNo | string | 二选一 | 系统订单号 |
| outTradeNo | string | 二选一 | 商户侧订单号 |

> `tradeNo` 和 `outTradeNo` 至少传其一，同时传入时以 `tradeNo` 优先。

### 响应参数

| 参数 | 类型 | 说明 |
|------|------|------|
| tradeNo | string | 系统订单号 |
| outTradeNo | string | 商户侧订单号 |
| status | int | 订单状态，见[状态码说明](#8-状态码说明) |
| statusDesc | string | 状态描述 |
| payAmount | string | 实际应付金额（元） |
| payType | int | 支付方式 |
| subject | string | 商品名称 |
| createdAt | string | 创建时间 |
| paidAt | string | 商家确认收款时间，未确认时为 `null` |

### 请求示例

```
GET /open/api/v1/order/query?appId=APPabc123456&timestamp=1714000000000&nonce=xyz789&sign=xxx&tradeNo=20260422160532847181
```

### 响应示例

```json
{
  "code": 0,
  "message": "success",
  "data": {
    "tradeNo": "20260422160532847181",
    "outTradeNo": "VIP_20260422_001",
    "status": 2,
    "statusDesc": "已完成",
    "payAmount": "98.02",
    "payType": 1,
    "subject": "年度VIP会员",
    "createdAt": "2026-04-22 16:05:32",
    "paidAt": "2026-04-22 16:08:15"
  }
}
```

---

## 7. 异步回调

### 触发时机

商家在管理后台确认收款，或系统自动关闭超时订单时，会向创建订单时传入的 `notifyUrl` 发送 POST 请求。

### 回调格式

```
POST {notifyUrl}
Content-Type: application/json
```

### 回调参数

| 参数 | 类型 | 说明 |
|------|------|------|
| appId | string | App ID |
| tradeNo | string | 系统订单号 |
| outTradeNo | string | 商户侧订单号 |
| status | int | 订单最终状态（`2`=已完成 `3`=已关闭） |
| statusDesc | string | 状态描述 |
| payAmount | string | 实际应付金额（元） |
| timestamp | string | 回调发送时间的毫秒时间戳 |
| nonce | string | 随机字符串 |
| sign | string | 回调签名，**商户必须验签后再处理业务** |

### 回调示例

```json
{
  "appId": "APPabc123456",
  "tradeNo": "20260422160532847181",
  "outTradeNo": "VIP_20260422_001",
  "status": 2,
  "statusDesc": "已完成",
  "payAmount": "98.02",
  "timestamp": "1714000200000",
  "nonce": "ab12cd34ef56",
  "sign": "a1b2c3d4e5f6a7b8c9d0e1f2a3b4c5d6"
}
```

### 处理要求

1. **必须验签**：按第 4 节签名算法验证 `sign` 字段，防止伪造回调
2. **幂等处理**：同一订单可能收到多次回调，请用 `tradeNo` 做幂等去重
3. **快速响应**：业务处理完成后，**无论成功与否，必须返回 HTTP 200**；若超时未响应，系统会重试（最多 3 次，间隔 30 秒）
4. **验证金额**：以 `payAmount` 为准核对实际到账金额

```json
// 成功响应（HTTP 200，Body 内容不限）
{"code": 0}
```

---

## 8. 状态码说明

### 订单状态（status）

| 值 | 描述 | 说明 |
|----|------|------|
| 0 | 待付款 | 订单已创建，等待买家扫码付款 |
| 1 | 待确认 | 买家已点击"我已付款"，等待商家在管理后台确认 |
| 2 | 已完成 | 商家已确认收款，订单成功 |
| 3 | 已关闭 | 订单已关闭（超时未付款或商家主动关闭） |

### 接口响应码（code）

| 值 | 说明 |
|----|------|
| 0 | 成功 |
| 400 | 参数错误（签名失败、参数缺失、格式不正确等） |
| 401 | 签名验证失败 |
| 500 | 服务端异常，请稍后重试 |

---

## 9. 常见错误

| 错误信息 | 原因 | 解决方法 |
|----------|------|----------|
| `appId 无效或商户已禁用` | appId 不存在或商户被禁用 | 检查 appId 是否正确；联系管理员确认商户状态 |
| `签名验证失败，请检查签名算法` | 签名计算有误 | 检查参数排序、空值过滤、appSecret 是否正确 |
| `timestamp 与服务器时差超过 5 分钟` | 本地时间不准 | 同步服务器时间，或使用 NTP 校时 |
| `outTradeNo 已存在，请勿重复提交` | 商户订单号重复 | 每次创建新订单须使用不同的 outTradeNo |
| `该支付方式暂未开放` | 商户未配置对应收款码 | 登录管理后台，在「收款码管理」上传对应支付方式的收款码 |
| `当前下单人数过多，请稍后再试` | 同一金额并发订单超过 99 笔 | 稍后重试，或联系管理员 |

---

## 10. 代码示例

### Python

```python
import hashlib, json, time, uuid
import requests

APP_ID = "APPabc123456"
APP_SECRET = "your_app_secret"
BASE_URL = "https://your-domain.com"

def sign(params: dict, secret: str) -> str:
    """生成签名"""
    filtered = {k: v for k, v in params.items() if v is not None and v != ""}
    sorted_str = "&".join(f"{k}={v}" for k, v in sorted(filtered.items()))
    raw = sorted_str + f"&key={secret}"
    return hashlib.md5(raw.encode("utf-8")).hexdigest()

def create_order(out_trade_no: str, amount: str, subject: str, notify_url: str):
    params = {
        "appId": APP_ID,
        "timestamp": str(int(time.time() * 1000)),
        "nonce": uuid.uuid4().hex,
        "outTradeNo": out_trade_no,
        "amount": amount,
        "payType": "1",          # 1=微信 2=支付宝
        "subject": subject,
        "notifyUrl": notify_url,
    }
    params["sign"] = sign(params, APP_SECRET)
    resp = requests.post(f"{BASE_URL}/open/api/v1/order/create", json=params)
    return resp.json()

def query_order(trade_no: str):
    params = {
        "appId": APP_ID,
        "timestamp": str(int(time.time() * 1000)),
        "nonce": uuid.uuid4().hex,
        "tradeNo": trade_no,
    }
    params["sign"] = sign(params, APP_SECRET)
    resp = requests.get(f"{BASE_URL}/open/api/v1/order/query", params=params)
    return resp.json()

def verify_notify(payload: dict) -> bool:
    """验证回调签名"""
    received_sign = payload.pop("sign", "")
    params = {k: str(v) for k, v in payload.items() if v is not None and v != ""}
    expected = sign(params, APP_SECRET)
    return received_sign == expected

# 示例
result = create_order("ORDER_001", "98.00", "年度VIP", "https://example.com/notify")
print(result)
```

### PHP

```php
<?php
define('APP_ID', 'APPabc123456');
define('APP_SECRET', 'your_app_secret');
define('BASE_URL', 'https://your-domain.com');

function makeSign(array $params, string $secret): string {
    // 过滤空值
    $filtered = array_filter($params, fn($v) => $v !== null && $v !== '');
    ksort($filtered);
    $str = http_build_query($filtered, '', '&', PHP_QUERY_RFC3986);
    // http_build_query 会 URL 编码，签名不需要编码，手动拼接
    $parts = [];
    foreach ($filtered as $k => $v) {
        $parts[] = "$k=$v";
    }
    $raw = implode('&', $parts) . "&key=$secret";
    return md5($raw);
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

function verifyNotify(array $payload): bool {
    $receivedSign = $payload['sign'] ?? '';
    unset($payload['sign']);
    $filtered = array_filter($payload, fn($v) => $v !== null && $v !== '');
    return $receivedSign === makeSign($filtered, APP_SECRET);
}

// 回调处理示例
$payload = json_decode(file_get_contents('php://input'), true);
if (!verifyNotify($payload)) {
    http_response_code(400);
    exit('invalid sign');
}
if ($payload['status'] == 2) {
    // 支付成功，执行业务逻辑
    // ...
}
echo json_encode(['code' => 0]);
```

### Java

```java
import java.math.BigInteger;
import java.net.http.*;
import java.net.URI;
import java.security.MessageDigest;
import java.util.*;

public class PayClient {

    private static final String APP_ID     = "APPabc123456";
    private static final String APP_SECRET = "your_app_secret";
    private static final String BASE_URL   = "https://your-domain.com";

    /** 生成签名 */
    public static String sign(Map<String, String> params, String secret) throws Exception {
        TreeMap<String, String> sorted = new TreeMap<>();
        params.forEach((k, v) -> {
            if (v != null && !v.isEmpty()) sorted.put(k, v);
        });
        StringBuilder sb = new StringBuilder();
        sorted.forEach((k, v) -> {
            if (sb.length() > 0) sb.append('&');
            sb.append(k).append('=').append(v);
        });
        sb.append("&key=").append(secret);
        MessageDigest md = MessageDigest.getInstance("MD5");
        byte[] bytes = md.digest(sb.toString().getBytes("UTF-8"));
        return String.format("%032x", new BigInteger(1, bytes));
    }

    /** 创建订单 */
    public static String createOrder(String outTradeNo, String amount,
                                     String subject, String notifyUrl) throws Exception {
        Map<String, String> params = new LinkedHashMap<>();
        params.put("appId",      APP_ID);
        params.put("timestamp",  String.valueOf(System.currentTimeMillis()));
        params.put("nonce",      UUID.randomUUID().toString().replace("-", ""));
        params.put("outTradeNo", outTradeNo);
        params.put("amount",     amount);
        params.put("payType",    "1");
        params.put("subject",    subject);
        params.put("notifyUrl",  notifyUrl);
        params.put("sign",       sign(params, APP_SECRET));

        String body = toJson(params);
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/open/api/v1/order/create"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();
        return client.send(request, HttpResponse.BodyHandlers.ofString()).body();
    }

    private static String toJson(Map<String, String> map) {
        StringBuilder sb = new StringBuilder("{");
        map.forEach((k, v) -> sb.append("\"").append(k).append("\":\"").append(v).append("\","));
        sb.setLength(sb.length() - 1);
        return sb.append("}").toString();
    }
}
```

### Node.js

```javascript
const crypto = require('crypto');
const https  = require('https');

const APP_ID     = 'APPabc123456';
const APP_SECRET = 'your_app_secret';
const BASE_URL   = 'https://your-domain.com';

function sign(params, secret) {
  const filtered = Object.fromEntries(
    Object.entries(params).filter(([, v]) => v !== null && v !== undefined && v !== '')
  );
  const sorted = Object.keys(filtered).sort()
    .map(k => `${k}=${filtered[k]}`).join('&');
  const raw = sorted + `&key=${secret}`;
  return crypto.createHash('md5').update(raw, 'utf8').digest('hex');
}

async function createOrder({ outTradeNo, amount, subject, notifyUrl }) {
  const params = {
    appId:      APP_ID,
    timestamp:  String(Date.now()),
    nonce:      crypto.randomBytes(8).toString('hex'),
    outTradeNo,
    amount,
    payType:    '1',
    subject,
    notifyUrl,
  };
  params.sign = sign(params, APP_SECRET);

  const res = await fetch(`${BASE_URL}/open/api/v1/order/create`, {
    method:  'POST',
    headers: { 'Content-Type': 'application/json' },
    body:    JSON.stringify(params),
  });
  return res.json();
}

function verifyNotify(payload) {
  const { sign: receivedSign, ...rest } = payload;
  const params = Object.fromEntries(
    Object.entries(rest).filter(([, v]) => v !== null && v !== '')
  );
  return sign(params, APP_SECRET) === receivedSign;
}

// Express 回调处理示例
// app.post('/pay/notify', (req, res) => {
//   if (!verifyNotify(req.body)) return res.status(400).send('invalid sign');
//   if (req.body.status === 2) { /* 支付成功 */ }
//   res.json({ code: 0 });
// });
```

---

## 附录：签名验证工具

在管理后台「通知配置」页面，可以查看飞书 / Telegram 的 Webhook 回调地址，便于测试系统连通性。

如需调试签名，可在本地运行以下 Python 脚本生成签名并对比：

```python
import hashlib

def sign(params: dict, secret: str) -> str:
    filtered = {k: v for k, v in params.items() if v}
    sorted_str = "&".join(f"{k}={v}" for k, v in sorted(filtered.items()))
    raw = sorted_str + f"&key={secret}"
    print("待签名字符串:", raw)
    return hashlib.md5(raw.encode("utf-8")).hexdigest()

# 将实际请求参数填入此处
params = {
    "appId": "你的AppID",
    "timestamp": "毫秒时间戳",
    "nonce": "随机字符串",
    # ... 其他参数
}
print("签名结果:", sign(params, "你的AppSecret"))
```

---

*如有问题请联系系统管理员。*
