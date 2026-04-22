package com.payment.controller;

import com.payment.dto.resp.CommonResp;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 前端配置查询接口（无需鉴权，仅返回非敏感配置）
 *
 * @author dev
 * @date 2026-04-22
 */
@RestController
@RequestMapping("/api/config")
@RequiredArgsConstructor
public class ConfigController {

    /** 买家端店铺地址前缀，来自 application.yml open-api.buyer-base-url */
    @Value("${open-api.buyer-base-url:http://localhost:3000}")
    private String buyerBaseUrl;

    /**
     * 返回前端所需的公共配置
     *
     * @return { buyerBaseUrl }
     */
    @GetMapping("/public")
    public CommonResp<Map<String, String>> publicConfig() {
        return CommonResp.success(Map.of("buyerBaseUrl", buyerBaseUrl));
    }
}
