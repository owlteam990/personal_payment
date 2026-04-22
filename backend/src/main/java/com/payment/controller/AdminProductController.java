package com.payment.controller;

import com.payment.dto.resp.CommonResp;
import com.payment.entity.Product;
import com.payment.repository.ProductRepository;
import com.payment.util.MerchantContext;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * 管理端商品接口
 *
 * @author dev
 * @date 2026-04-22
 */
@RestController
@RequestMapping("/api/admin/product")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('MERCHANT', 'ADMIN')")
public class AdminProductController {

    private final ProductRepository productRepository;

    /**
     * 查询商品列表（商户查自己的，Admin 需传 merchantId）
     *
     * @param merchantId Admin 专用
     * @return 商品列表
     */
    @GetMapping("/list")
    @Transactional(readOnly = true)
    public CommonResp<List<Product>> list(@RequestParam(required = false) Long merchantId) {
        Long mid = resolveMerchantId(merchantId);
        if (mid == null) {
            // Admin 不传 merchantId：返回全部商品
            return CommonResp.success(productRepository.findAll(Sort.by("sortOrder").descending()));
        }
        return CommonResp.success(productRepository.findByMerchantId(mid,
                Sort.by("sortOrder").descending()));
    }

    /**
     * 新增或更新商品
     *
     * @param req 商品信息
     * @return 保存后的商品
     */
    @PostMapping("/save")
    @Transactional(rollbackFor = Exception.class)
    public CommonResp<Product> save(@Valid @RequestBody SaveProductReq req) {
        Long mid = resolveMerchantId(req.getMerchantId());

        Product product = req.getId() != null
                ? productRepository.findById(req.getId()).orElse(new Product())
                : new Product();

        product.setMerchantId(mid);
        product.setName(req.getName());
        product.setDescription(req.getDescription());
        product.setPrice(req.getPrice());
        product.setDeliveryType(req.getDeliveryType());
        product.setSortOrder(req.getSortOrder() != null ? req.getSortOrder() : 0);

        if (req.getDeliveryType() == 2 && req.getFixedContent() != null) {
            product.setDeliveryConfig("{\"content\":\"" + req.getFixedContent().replace("\"", "\\\"") + "\"}");
        } else if (req.getDeliveryType() == 3 && req.getWebhookUrl() != null) {
            product.setDeliveryConfig("{\"url\":\"" + req.getWebhookUrl() + "\"}");
        }

        if (product.getStatus() == null) {
            product.setStatus(1);
        }

        return CommonResp.success(productRepository.save(product));
    }

    /**
     * 切换商品上下架状态
     *
     * @param id  商品 ID
     * @param req 状态请求
     * @return 操作结果
     */
    @PostMapping("/{id}/status")
    @Transactional(rollbackFor = Exception.class)
    public CommonResp<Void> updateStatus(@PathVariable Long id, @RequestBody StatusReq req) {
        productRepository.findById(id).ifPresent(p -> {
            p.setStatus(req.getStatus());
            productRepository.save(p);
        });
        return CommonResp.success(null);
    }

    /** 商户取 token 中的 id，Admin 取请求参数（save 时必填，list 时可选） */
    private Long resolveMerchantId(Long paramId) {
        if (MerchantContext.isAdmin()) {
            return paramId; // null 由调用方决定行为
        }
        return MerchantContext.requireMerchantId();
    }

    @Data
    static class SaveProductReq {
        private Long id;
        private Long merchantId;
        @NotBlank(message = "商品名称不能为空")
        private String name;
        @NotNull(message = "价格不能为空")
        private BigDecimal price;
        @NotNull(message = "请选择发货方式")
        private Integer deliveryType;
        private String description;
        private String fixedContent;
        private String webhookUrl;
        private Integer sortOrder;
    }

    @Data
    static class StatusReq {
        private Integer status;
    }
}
