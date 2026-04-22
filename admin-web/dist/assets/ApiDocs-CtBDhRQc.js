import{_ as re,F as ne,c as x,i as s,a as t,w as a,Q as oe,E as ie,r as k,o as _,h as o,A as i,v as I,N as pe,l as U,a4 as le,a5 as de,f as ue,g as me,R as ce,x as ye,I as ge,J as fe,a6 as be,a7 as ve,O as _e,P as Te,Z as Pe,a8 as Se,a9 as Ee,aa as ke,ab as Ae,j as we,ac as l}from"./index-CbYPytCF.js";import{a as xe}from"./index-X2H9xioe.js";/* empty css                   *//* empty css                 *//* empty css                   *//* empty css                        *//* empty css                *//* empty css                        *//* empty css                 */import{u as Ie}from"./admin-CYFXaiT1.js";const $e={class:"api-docs"},he={class:"docs-header"},qe={key:0,style:{color:"#888","font-size":"13px"}},Re={class:"toc"},je=["href"],Ce={id:"flow"},Ue={id:"common"},Ne={id:"sign"},De={class:"code-block"},Oe={id:"create"},Be={class:"code-block"},Le={id:"query"},He={class:"code-block"},Me={id:"notify"},Ve={class:"code-block"},Fe={id:"status"},ze={id:"errors"},Je={id:"code"},Ge={class:"code-block"},Ke={class:"code-block"},Qe={class:"code-block"},Ye={class:"code-block"},We=`{
  "code": 0,
  "message": "success",
  "data": { ... }
}`,Ze=`HTTP/1.1 200 OK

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
}`,Xe=`HTTP/1.1 200 OK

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
}`,et=`POST https://your-server.com/pay/notify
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
}`,tt={__name:"ApiDocs",setup(st){const b=Ie(),v=window.location.origin.replace(":3002",":8080"),T=k(!1),A=k(!1),$=k("python"),u=k({appId:"加载中...",appSecret:"加载中..."});async function h(){if(!(b.isAdmin||!b.merchantId)){A.value=!0;try{const g=await xe.getMerchantCredentials(b.merchantId);u.value=g.data}catch{u.value={appId:"获取失败",appSecret:"获取失败"}}finally{A.value=!1}}}function q(g){!g||g==="加载中..."||(navigator.clipboard.writeText(g),we.success("已复制"))}ne(h);const N=[{id:"flow",label:"1. 接入流程"},{id:"common",label:"2. 通用规范"},{id:"sign",label:"3. 签名算法"},{id:"create",label:"4. 创建订单"},{id:"query",label:"5. 查询订单"},{id:"notify",label:"6. 异步回调"},{id:"status",label:"7. 状态码"},{id:"errors",label:"8. 常见错误"},{id:"code",label:"9. 代码示例"}],D=[{k:"通信协议",v:"HTTPS（开发调试可用 HTTP）"},{k:"字符编码",v:"UTF-8"},{k:"创建订单",v:"POST，Body 传 JSON（Content-Type: application/json）"},{k:"查询订单",v:"GET，QueryString 传参"},{k:"时间格式",v:"毫秒级时间戳（13 位整数字符串）"},{k:"金额格式",v:'字符串，单位元，保留两位小数，如 "9.90"'}],O=[{name:"appId",type:"string",required:"是",desc:"管理后台分配的 App ID"},{name:"timestamp",type:"string",required:"是",desc:"当前毫秒时间戳，与服务器时差不超过 5 分钟"},{name:"nonce",type:"string",required:"是",desc:"随机字符串（建议 UUID 去连字符），长度 8~32 位，防重放"},{name:"sign",type:"string",required:"是",desc:"请求签名，算法见第 3 节"}],B=[{name:"appId",type:"string",required:"是",desc:"App ID（公共参数）"},{name:"timestamp",type:"string",required:"是",desc:"毫秒时间戳（公共参数）"},{name:"nonce",type:"string",required:"是",desc:"随机字符串（公共参数）"},{name:"sign",type:"string",required:"是",desc:"请求签名（公共参数）"},{name:"outTradeNo",type:"string",required:"是",desc:"商户侧唯一订单号，同一商户下不可重复，建议 {前缀}_{UUID}"},{name:"amount",type:"string",required:"是",desc:'订单金额（元），如 "98.00"'},{name:"payType",type:"int",required:"是",desc:"支付方式：1=微信  2=支付宝"},{name:"subject",type:"string",required:"是",desc:"商品名称，最长 200 字符"},{name:"notifyUrl",type:"string",required:"是",desc:"支付结果异步回调地址，必须可公网访问"},{name:"buyerContact",type:"string",required:"否",desc:"买家联系方式（邮箱或手机号）"}],L=[{name:"tradeNo",type:"string",desc:"系统订单号（全局唯一），用于查询和对账"},{name:"outTradeNo",type:"string",desc:"商户侧订单号（原样返回）"},{name:"payAmount",type:"string",desc:"实际应付金额（元，含尾差），买家必须按此金额付款"},{name:"payType",type:"int",desc:"支付方式"},{name:"qrCode",type:"string",desc:"支付二维码（data:image/png;base64,… 格式），可直接放入 <img> 标签"},{name:"payUrl",type:"string",desc:"买家支付页面链接，可直接跳转或分享"},{name:"expireTime",type:"string",desc:"订单过期时间（格式 yyyy-MM-dd HH:mm:ss），默认 15 分钟"}],H=[{name:"appId",type:"string",required:"是",desc:"App ID（公共参数）"},{name:"timestamp",type:"string",required:"是",desc:"毫秒时间戳（公共参数）"},{name:"nonce",type:"string",required:"是",desc:"随机字符串（公共参数）"},{name:"sign",type:"string",required:"是",desc:"请求签名（公共参数）"},{name:"tradeNo",type:"string",required:"二选一",desc:"系统订单号"},{name:"outTradeNo",type:"string",required:"二选一",desc:"商户侧订单号"}],M=[{name:"tradeNo",type:"string",desc:"系统订单号"},{name:"outTradeNo",type:"string",desc:"商户侧订单号"},{name:"status",type:"int",desc:"订单状态，见第 7 节"},{name:"statusDesc",type:"string",desc:"状态描述"},{name:"payAmount",type:"string",desc:"实际应付金额（元）"},{name:"payType",type:"int",desc:"支付方式"},{name:"subject",type:"string",desc:"商品名称"},{name:"createdAt",type:"string",desc:"创建时间"},{name:"paidAt",type:"string",desc:"商家确认收款时间，未确认时为 null"}],V=[{name:"appId",type:"string",desc:"App ID"},{name:"tradeNo",type:"string",desc:"系统订单号"},{name:"outTradeNo",type:"string",desc:"商户侧订单号"},{name:"status",type:"int",desc:"订单最终状态：2=已完成  3=已关闭"},{name:"statusDesc",type:"string",desc:"状态描述"},{name:"payAmount",type:"string",desc:"实际应付金额（元）"},{name:"timestamp",type:"string",desc:"回调发送时间的毫秒时间戳"},{name:"nonce",type:"string",desc:"随机字符串"},{name:"sign",type:"string",desc:"回调签名，商户必须验签后再处理业务"}],F=[{value:"0",desc:"待付款",tagType:"info",note:"订单已创建，等待买家扫码付款"},{value:"1",desc:"待确认",tagType:"warning",note:'买家已点击"我已付款"，等待商家在管理后台确认'},{value:"2",desc:"已完成",tagType:"success",note:"商家已确认收款，此状态触发异步回调"},{value:"3",desc:"已关闭",tagType:"danger",note:"超时未付款或商家主动关闭，此状态也触发异步回调"}],z=[{msg:"appId 无效或商户已禁用",reason:"appId 不存在或商户被禁用",fix:"检查 appId；联系管理员确认商户状态"},{msg:"签名验证失败，请检查签名算法",reason:"签名计算错误",fix:"检查参数排序、空值过滤、appSecret 是否正确"},{msg:"timestamp 与服务器时差超过 5 分钟",reason:"本地时间不准",fix:"同步 NTP 时间"},{msg:"outTradeNo 已存在",reason:"商户订单号重复提交",fix:"每次新订单使用不同的 outTradeNo"},{msg:"该支付方式暂未开放",reason:"商户未配置对应收款码",fix:"在「收款码管理」上传对应支付方式的收款码"},{msg:"当前下单人数过多，请稍后再试",reason:"同金额并发订单超过 99 笔",fix:"稍后重试"}],m=l(()=>u.value.appId||"YOUR_APP_ID"),y=l(()=>u.value.appSecret||"YOUR_APP_SECRET"),J=l(()=>`import hashlib

def sign(params: dict, secret: str) -> str:
    # 过滤空值，按 key 字典序排序，拼接，末尾追加密钥
    filtered = {k: v for k, v in params.items() if v}
    sorted_str = "&".join(f"{k}={v}" for k, v in sorted(filtered.items()))
    raw = sorted_str + f"&key={secret}"
    return hashlib.md5(raw.encode("utf-8")).hexdigest()

# 验证
params = {
    "appId":      "${m.value}",
    "timestamp":  "1714000000000",
    "nonce":      "d8f3a1b2c4e5f6a7",
    "outTradeNo": "ORDER_001",
    "amount":     "98.00",
    "payType":    "1",
    "subject":    "VIP会员",
    "notifyUrl":  "https://example.com/notify",
}
print(sign(params, "${y.value}"))`),G=l(()=>`POST /open/api/v1/order/create
Content-Type: application/json

{
  "appId":      "${m.value}",
  "timestamp":  "1714000000000",
  "nonce":      "d8f3a1b2c4e5f6a7",
  "sign":       "<按签名算法计算>",
  "outTradeNo": "VIP_20260422_001",
  "amount":     "98.00",
  "payType":    1,
  "subject":    "年度VIP会员",
  "notifyUrl":  "https://your-server.com/pay/notify",
  "buyerContact": "user@example.com"
}`),K=l(()=>`GET /open/api/v1/order/query?appId=${m.value}&timestamp=1714000000000&nonce=xyz789&sign=<签名>&tradeNo=20260422160532847181`),Q=l(()=>`# Flask 示例
from flask import Flask, request, jsonify
import hashlib

app = Flask(__name__)
APP_SECRET = "${y.value}"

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

    return jsonify({"code": 0})  # 必须返回 HTTP 200`),Y=l(()=>`import hashlib, time, uuid
import requests

APP_ID     = "${m.value}"
APP_SECRET = "${y.value}"
BASE_URL   = "${v}"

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
    print("支付链接:", result["data"]["payUrl"])`),W=l(()=>`<?php
define('APP_ID',     '${m.value}');
define('APP_SECRET', '${y.value}');
define('BASE_URL',   '${v}');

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
}`),Z=l(()=>`import java.math.BigInteger;
import java.net.URI;
import java.net.http.*;
import java.security.MessageDigest;
import java.util.*;

public class PayClient {
    private static final String APP_ID     = "${m.value}";
    private static final String APP_SECRET = "${y.value}";
    private static final String BASE_URL   = "${v}";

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
        m.forEach((k, v) -> sb.append('"').append(k).append("":"").append(v).append("","));
        return sb.deleteCharAt(sb.length()-1).append("}").toString();
    }
}`),X=l(()=>`const crypto = require('crypto');

const APP_ID     = '${m.value}';
const APP_SECRET = '${y.value}';
const BASE_URL   = '${v}';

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
// });`);return(g,e)=>{const f=oe,P=me,R=ue,j=de,ee=le,p=ie,c=ve,C=be,r=Te,d=_e,w=Pe,S=Ee,te=Se,E=Ae,se=ke,ae=ce;return _(),x("div",$e,[s("div",he,[e[4]||(e[4]=s("div",null,[s("h2",{style:{margin:"0 0 4px"}},"开放 API 接入文档"),s("span",{style:{color:"#888","font-size":"13px"}},"v1.0 · 通过 App ID + 签名验证身份，无需 JWT Token")],-1)),t(f,{type:"success",size:"large"},{default:a(()=>[o("base: "+i(I(v))+"/open/api/v1",1)]),_:1})]),t(p,{shadow:"never",class:"key-card"},{header:a(()=>[e[6]||(e[6]=s("span",{style:{"font-weight":"600"}},"你的 API 密钥",-1)),I(b).isAdmin?ye("",!0):(_(),U(P,{key:0,size:"small",style:{float:"right"},onClick:h},{default:a(()=>[...e[5]||(e[5]=[o("刷新",-1)])]),_:1}))]),default:a(()=>[I(b).isAdmin?(_(),x("div",qe," Admin 账号无需直接调用开放 API。请在「商户管理」→「API密钥」查看各商户的密钥。 ")):pe((_(),U(ee,{key:1,column:1,border:""},{default:a(()=>[t(j,{label:"App ID"},{default:a(()=>[t(R,{readonly:"",value:u.value.appId,style:{"max-width":"380px"}},{append:a(()=>[t(P,{onClick:e[0]||(e[0]=n=>q(u.value.appId))},{default:a(()=>[...e[7]||(e[7]=[o("复制",-1)])]),_:1})]),_:1},8,["value"])]),_:1}),t(j,{label:"App Secret"},{default:a(()=>[t(R,{readonly:"",value:u.value.appSecret,type:T.value?"text":"password",style:{"max-width":"380px"}},{append:a(()=>[t(P,{onClick:e[1]||(e[1]=n=>T.value=!T.value)},{default:a(()=>[o(i(T.value?"隐藏":"显示"),1)]),_:1}),t(P,{onClick:e[2]||(e[2]=n=>q(u.value.appSecret))},{default:a(()=>[...e[8]||(e[8]=[o("复制",-1)])]),_:1})]),_:1},8,["value","type"]),e[9]||(e[9]=s("div",{style:{color:"#f56c6c","font-size":"12px","margin-top":"6px"}},"Secret 请勿泄露，如怀疑泄露请联系管理员重置",-1))]),_:1})]),_:1})),[[ae,A.value]])]),_:1}),t(p,{shadow:"never",style:{"margin-bottom":"20px"}},{default:a(()=>[s("div",Re,[(_(),x(ge,null,fe(N,n=>s("a",{key:n.id,href:"#"+n.id},i(n.label),9,je)),64))])]),_:1}),s("section",Ce,[e[10]||(e[10]=s("h3",{class:"section-title"},"1. 接入流程",-1)),t(p,{shadow:"never"},{default:a(()=>[t(C,{direction:"vertical",active:3,"finish-status":"success"},{default:a(()=>[t(c,{title:"获取密钥",description:"在本页顶部复制 App ID 和 App Secret，妥善保存 Secret。"}),t(c,{title:"创建订单",description:"商户服务端调用「创建订单」接口，获取二维码（qrCode）和支付链接（payUrl），展示给买家扫码付款。"}),t(c,{title:"接收回调",description:"在你的服务端部署回调接口，收到系统 POST 请求后验签，status=2 时发货/开通服务。"})]),_:1})]),_:1})]),s("section",Ue,[e[13]||(e[13]=s("h3",{class:"section-title"},"2. 通用规范",-1)),t(p,{shadow:"never"},{default:a(()=>[t(d,{data:D,"show-header":!1,style:{"margin-bottom":"16px"}},{default:a(()=>[t(r,{prop:"k",label:"",width:"160"}),t(r,{prop:"v",label:""})]),_:1}),e[11]||(e[11]=s("div",{class:"sub-title"},"每个请求必须携带的公共参数",-1)),t(d,{data:O,border:"",style:{"margin-top":"8px"}},{default:a(()=>[t(r,{prop:"name",label:"参数",width:"130"}),t(r,{prop:"type",label:"类型",width:"90"}),t(r,{prop:"required",label:"必填",width:"70"}),t(r,{prop:"desc",label:"说明"})]),_:1}),e[12]||(e[12]=s("div",{class:"sub-title",style:{"margin-top":"16px"}},"统一响应结构",-1)),s("pre",{class:"code-block"},i(We))]),_:1})]),s("section",Ne,[e[16]||(e[16]=s("h3",{class:"section-title"},"3. 签名算法",-1)),t(p,{shadow:"never"},{default:a(()=>[t(C,{active:4,simple:""},{default:a(()=>[t(c,{title:"收集参数",description:"去掉 sign，去掉空值"}),t(c,{title:"字典序排序",description:"按 key ASCII 升序"}),t(c,{title:"追加密钥",description:"末尾追加 &key={appSecret}"}),t(c,{title:"MD5",description:"结果取 32 位小写十六进制"})]),_:1}),t(w,{type:"warning",closable:!1,style:{margin:"16px 0"}},{default:a(()=>[...e[14]||(e[14]=[s("ul",{style:{margin:"0","padding-left":"20px","line-height":"2"}},[s("li",null,[s("b",null,"sign 字段本身不参与签名")]),s("li",null,"值为空字符串或 null 的字段不参与签名"),s("li",null,"签名中参数值不做 URL 编码"),s("li",null,"整个字符串统一 UTF-8 编码")],-1)])]),_:1}),e[15]||(e[15]=s("div",{class:"sub-title"},"Python 示例",-1)),s("pre",De,i(J.value),1)]),_:1})]),s("section",Oe,[e[24]||(e[24]=s("h3",{class:"section-title"},"4. 创建订单",-1)),t(p,{shadow:"never"},{default:a(()=>[t(f,{type:"danger",style:{"margin-bottom":"12px"}},{default:a(()=>[...e[17]||(e[17]=[o("POST  /open/api/v1/order/create",-1)])]),_:1}),e[19]||(e[19]=s("div",{style:{color:"#888","font-size":"13px","margin-bottom":"16px"}},"Content-Type: application/json",-1)),e[20]||(e[20]=s("div",{class:"sub-title"},"请求参数",-1)),t(d,{data:B,border:""},{default:a(()=>[t(r,{prop:"name",label:"参数",width:"140"}),t(r,{prop:"type",label:"类型",width:"90"}),t(r,{prop:"required",label:"必填",width:"70"},{default:a(({row:n})=>[t(f,{type:n.required==="是"?"danger":"info",size:"small"},{default:a(()=>[o(i(n.required),1)]),_:2},1032,["type"])]),_:1}),t(r,{prop:"desc",label:"说明"})]),_:1}),e[21]||(e[21]=s("div",{class:"sub-title",style:{"margin-top":"16px"}},"响应参数",-1)),t(d,{data:L,border:""},{default:a(()=>[t(r,{prop:"name",label:"参数",width:"140"}),t(r,{prop:"type",label:"类型",width:"90"}),t(r,{prop:"desc",label:"说明"})]),_:1}),t(w,{type:"info",closable:!1,style:{margin:"16px 0"},title:"尾差说明"},{default:a(()=>[...e[18]||(e[18]=[o(" 系统在原始金额上增加 0.01~0.99 元的尾差来唯一识别每笔订单（如原价 98.00 元，实付可能是 98.02 元）。 ",-1),s("b",null,"展示给买家的金额必须以响应中的 payAmount 为准",-1),o("，原始 amount 仅用于商户侧记录。 ",-1)])]),_:1}),e[22]||(e[22]=s("div",{class:"sub-title"},"请求示例",-1)),s("pre",Be,i(G.value),1),e[23]||(e[23]=s("div",{class:"sub-title",style:{"margin-top":"12px"}},"响应示例",-1)),s("pre",{class:"code-block"},i(Ze))]),_:1})]),s("section",Le,[e[30]||(e[30]=s("h3",{class:"section-title"},"5. 查询订单",-1)),t(p,{shadow:"never"},{default:a(()=>[t(f,{type:"success",style:{"margin-bottom":"12px"}},{default:a(()=>[...e[25]||(e[25]=[o("GET  /open/api/v1/order/query",-1)])]),_:1}),e[26]||(e[26]=s("div",{class:"sub-title"},"请求参数",-1)),t(d,{data:H,border:""},{default:a(()=>[t(r,{prop:"name",label:"参数",width:"140"}),t(r,{prop:"type",label:"类型",width:"90"}),t(r,{prop:"required",label:"必填",width:"90"},{default:a(({row:n})=>[t(f,{type:n.required==="是"?"danger":n.required==="二选一"?"warning":"info",size:"small"},{default:a(()=>[o(i(n.required),1)]),_:2},1032,["type"])]),_:1}),t(r,{prop:"desc",label:"说明"})]),_:1}),e[27]||(e[27]=s("div",{class:"sub-title",style:{"margin-top":"16px"}},"响应参数",-1)),t(d,{data:M,border:""},{default:a(()=>[t(r,{prop:"name",label:"参数",width:"140"}),t(r,{prop:"type",label:"类型",width:"90"}),t(r,{prop:"desc",label:"说明"})]),_:1}),e[28]||(e[28]=s("div",{class:"sub-title",style:{"margin-top":"16px"}},"请求示例",-1)),s("pre",He,i(K.value),1),e[29]||(e[29]=s("div",{class:"sub-title",style:{"margin-top":"12px"}},"响应示例",-1)),s("pre",{class:"code-block"},i(Xe))]),_:1})]),s("section",Me,[e[40]||(e[40]=s("h3",{class:"section-title"},"6. 异步回调",-1)),t(p,{shadow:"never"},{default:a(()=>[t(w,{type:"info",closable:!1,style:{"margin-bottom":"16px"}},{default:a(()=>[...e[31]||(e[31]=[o(" 商家在管理后台确认收款、或系统关闭超时订单时，自动向创建订单时传入的 ",-1),s("b",null,"notifyUrl",-1),o(" 发送 POST 请求。 最多重试 3 次（间隔 30 秒）。 ",-1)])]),_:1}),e[36]||(e[36]=s("div",{class:"sub-title"},"回调参数",-1)),t(d,{data:V,border:""},{default:a(()=>[t(r,{prop:"name",label:"参数",width:"140"}),t(r,{prop:"type",label:"类型",width:"90"}),t(r,{prop:"desc",label:"说明"})]),_:1}),e[37]||(e[37]=s("div",{class:"sub-title",style:{"margin-top":"16px"}},"处理规范",-1)),t(te,{style:{margin:"12px 0 0 12px"}},{default:a(()=>[t(S,{type:"danger",hollow:""},{default:a(()=>[...e[32]||(e[32]=[s("b",null,"必须验签",-1),o("：用相同签名算法验证 sign 字段，防止伪造回调 ",-1)])]),_:1}),t(S,{type:"warning",hollow:""},{default:a(()=>[...e[33]||(e[33]=[s("b",null,"幂等处理",-1),o("：同一 tradeNo 可能收到多次回调，用 tradeNo 做去重 ",-1)])]),_:1}),t(S,{type:"success",hollow:""},{default:a(()=>[...e[34]||(e[34]=[s("b",null,"快速响应",-1),o("：处理完成后必须返回 HTTP 200，否则触发重试 ",-1)])]),_:1}),t(S,{hollow:""},{default:a(()=>[...e[35]||(e[35]=[s("b",null,"验证金额",-1),o("：以回调中 payAmount 为准核对实际到账金额 ",-1)])]),_:1})]),_:1}),e[38]||(e[38]=s("div",{class:"sub-title",style:{"margin-top":"16px"}},"回调示例",-1)),s("pre",{class:"code-block"},i(et)),e[39]||(e[39]=s("div",{class:"sub-title",style:{"margin-top":"12px"}},"回调处理示例（Python / Flask）",-1)),s("pre",Ve,i(Q.value),1)]),_:1})]),s("section",Fe,[e[41]||(e[41]=s("h3",{class:"section-title"},"7. 订单状态码",-1)),t(p,{shadow:"never"},{default:a(()=>[t(d,{data:F,border:""},{default:a(()=>[t(r,{prop:"value",label:"status 值",width:"120"},{default:a(({row:n})=>[t(f,{type:n.tagType,size:"small"},{default:a(()=>[o(i(n.value),1)]),_:2},1032,["type"])]),_:1}),t(r,{prop:"desc",label:"描述",width:"120"}),t(r,{prop:"note",label:"说明"})]),_:1})]),_:1})]),s("section",ze,[e[42]||(e[42]=s("h3",{class:"section-title"},"8. 常见错误",-1)),t(p,{shadow:"never"},{default:a(()=>[t(d,{data:z,border:""},{default:a(()=>[t(r,{prop:"msg",label:"错误信息",width:"300"}),t(r,{prop:"reason",label:"原因",width:"200"}),t(r,{prop:"fix",label:"解决方法"})]),_:1})]),_:1})]),s("section",Je,[e[43]||(e[43]=s("h3",{class:"section-title"},"9. 代码示例",-1)),t(p,{shadow:"never"},{default:a(()=>[t(se,{modelValue:$.value,"onUpdate:modelValue":e[3]||(e[3]=n=>$.value=n)},{default:a(()=>[t(E,{label:"Python",name:"python"},{default:a(()=>[s("pre",Ge,i(Y.value),1)]),_:1}),t(E,{label:"PHP",name:"php"},{default:a(()=>[s("pre",Ke,i(W.value),1)]),_:1}),t(E,{label:"Java",name:"java"},{default:a(()=>[s("pre",Qe,i(Z.value),1)]),_:1}),t(E,{label:"Node.js",name:"node"},{default:a(()=>[s("pre",Ye,i(X.value),1)]),_:1})]),_:1},8,["modelValue"])]),_:1})])])}}},ct=re(tt,[["__scopeId","data-v-9718d329"]]);export{ct as default};
