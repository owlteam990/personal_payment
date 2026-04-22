import hashlib, time, uuid
import requests

APP_ID     = "APPBE358B6025934848"
APP_SECRET = "6a1ca4b181844260b70b4c33e34e6b65"
BASE_URL   = "http://localhost:8080"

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
result = create_order("ORDER_004", "98.00", "年度VIP", "https://example.com/notify")
print(result)
if result["code"] == 0:
    print("订单号:", result["data"]["tradeNo"])
    print("实付金额:", result["data"]["payAmount"])
    print("支付链接:", result["data"]["payUrl"])