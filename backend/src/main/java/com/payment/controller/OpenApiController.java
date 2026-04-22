package com.payment.controller;

import com.payment.dto.req.OpenCreateOrderReq;
import com.payment.dto.resp.CommonResp;
import com.payment.dto.resp.OpenOrderResp;
import com.payment.dto.resp.OpenQueryResp;
import com.payment.repository.MerchantRepository;
import com.payment.service.OpenApiService;
import com.payment.util.SignUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 开放 API 接口（供第三方商户集成，无需 JWT 鉴权，通过签名验证身份）
 *
 * @author dev
 * @date 2026-04-22
 */
@RestController
@RequestMapping("/open/api/v1")
@RequiredArgsConstructor
public class OpenApiController {

    private final OpenApiService openApiService;
    private final MerchantRepository merchantRepository;

    /**
     * 创建支付订单
     * <p>请求参数需按签名算法生成 sign，接口返回二维码和支付链接</p>
     *
     * @param req 创建订单请求（含签名）
     * @return 订单信息
     */
    @PostMapping("/order/create")
    public CommonResp<OpenOrderResp> create(@Valid @RequestBody OpenCreateOrderReq req) {
        return CommonResp.success(openApiService.createOrder(req));
    }

    /**
     * 查询订单状态
     * <p>tradeNo（系统订单号）和 outTradeNo（商户侧订单号）二选一传入</p>
     *
     * @param appId      商户 App ID
     * @param timestamp  毫秒时间戳
     * @param nonce      随机字符串
     * @param sign       请求签名
     * @param tradeNo    系统订单号（与 outTradeNo 二选一）
     * @param outTradeNo 商户侧订单号（与 tradeNo 二选一）
     * @return 订单状态详情
     */
    @GetMapping("/order/query")
    public CommonResp<OpenQueryResp> query(
            @RequestParam String appId,
            @RequestParam String timestamp,
            @RequestParam String nonce,
            @RequestParam String sign,
            @RequestParam(required = false) String tradeNo,
            @RequestParam(required = false) String outTradeNo) {

        // 1. 验证商户存在
        String appSecret = merchantRepository.findByAppId(appId)
                .filter(m -> m.getEnabled() == 1)
                .map(m -> m.getAppSecret())
                .orElseThrow(() -> new IllegalArgumentException("appId 无效"));

        // 2. 验签
        Map<String, String> params = new HashMap<>();
        params.put("appId", appId);
        params.put("timestamp", timestamp);
        params.put("nonce", nonce);
        if (tradeNo != null && !tradeNo.isEmpty()) {
            params.put("tradeNo", tradeNo);
        }
        if (outTradeNo != null && !outTradeNo.isEmpty()) {
            params.put("outTradeNo", outTradeNo);
        }
        if (!SignUtil.verify(params, sign, appSecret)) {
            return CommonResp.fail(401, "签名验证失败");
        }

        return CommonResp.success(openApiService.queryOrder(appId, tradeNo, outTradeNo));
    }
}
