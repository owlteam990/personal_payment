package com.payment.controller;

import com.payment.dto.resp.CommonResp;
import com.payment.entity.Product;
import com.payment.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 买家端商品接口（无需鉴权）
 *
 * @author dev
 * @date 2026-04-22
 */
@RestController
@RequestMapping("/api/m/{merchantId}")
@RequiredArgsConstructor
public class ProductController {

    private final ProductRepository productRepository;

    /**
     * 查询指定商户的所有上架商品
     *
     * @param merchantId 商户 ID
     * @return 上架商品列表，按排序权重倒序
     */
    @GetMapping("/product/list")
    @Transactional(readOnly = true)
    public CommonResp<List<Product>> list(@PathVariable Long merchantId) {
        return CommonResp.success(
                productRepository.findByMerchantIdAndStatusOrderBySortOrderDesc(merchantId, 1));
    }
}
