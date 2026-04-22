package com.payment.controller;

import com.payment.dto.resp.CommonResp;
import com.payment.entity.CardKey;
import com.payment.repository.CardKeyRepository;
import com.payment.util.MerchantContext;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 管理端卡密接口
 *
 * @author dev
 * @date 2026-04-22
 */
@RestController
@RequestMapping("/api/admin/card-key")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('MERCHANT', 'ADMIN')")
public class AdminCardKeyController {

    private final CardKeyRepository cardKeyRepository;

    /**
     * 分页查询卡密列表（按商户隔离）
     *
     * @param merchantId Admin 专用
     * @param productId  商品 ID（可选）
     * @param status     状态（可选）
     * @param page       页码（0起）
     * @param size       每页条数
     * @return 分页卡密列表
     */
    @GetMapping("/list")
    @Transactional(readOnly = true)
    public CommonResp<Page<CardKey>> list(
            @RequestParam(required = false) Long merchantId,
            @RequestParam(required = false) Long productId,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Long mid = resolveMerchantId(merchantId);
        var pageable = PageRequest.of(page, size, Sort.by("id").descending());

        Page<CardKey> result;
        if (mid == null) {
            // Admin 不传 merchantId：查全部
            if (productId != null && status != null) {
                result = cardKeyRepository.findByProductIdAndStatus(productId, status, pageable);
            } else if (productId != null) {
                result = cardKeyRepository.findByProductId(productId, pageable);
            } else if (status != null) {
                result = cardKeyRepository.findByStatus(status, pageable);
            } else {
                result = cardKeyRepository.findAll(pageable);
            }
        } else if (productId != null && status != null) {
            result = cardKeyRepository.findByMerchantIdAndProductIdAndStatus(mid, productId, status, pageable);
        } else if (productId != null) {
            result = cardKeyRepository.findByMerchantIdAndProductId(mid, productId, pageable);
        } else if (status != null) {
            result = cardKeyRepository.findByMerchantIdAndStatus(mid, status, pageable);
        } else {
            result = cardKeyRepository.findByMerchantId(mid, pageable);
        }

        return CommonResp.success(result);
    }

    /**
     * 批量导入卡密
     *
     * @param req 包含 productId 和 keys 列表
     * @return 成功导入的数量
     */
    @PostMapping("/import")
    @Transactional(rollbackFor = Exception.class)
    public CommonResp<Map<String, Integer>> importKeys(@RequestBody ImportReq req) {
        if (req.getKeys() == null || req.getKeys().isEmpty()) {
            return CommonResp.fail(400, "卡密列表不能为空");
        }

        Long mid = resolveMerchantId(req.getMerchantId());

        List<CardKey> entities = req.getKeys().stream()
                .filter(k -> k != null && !k.isBlank())
                .map(k -> {
                    CardKey ck = new CardKey();
                    ck.setMerchantId(mid);
                    ck.setProductId(req.getProductId());
                    ck.setCardKey(k.trim());
                    ck.setStatus(0);
                    return ck;
                }).toList();

        cardKeyRepository.saveAll(entities);
        return CommonResp.success(Map.of("count", entities.size()));
    }

    /**
     * 查询商品剩余卡密数量
     *
     * @param productId 商品 ID
     * @return 剩余数量
     */
    @GetMapping("/remain/{productId}")
    @Transactional(readOnly = true)
    public CommonResp<Map<String, Long>> remain(@PathVariable Long productId) {
        long count = cardKeyRepository.countByProductIdAndStatus(productId, 0);
        return CommonResp.success(Map.of("count", count));
    }

    /** Admin 不传 merchantId 返回 null（查全部），商户取 token 中的 id */
    private Long resolveMerchantId(Long paramId) {
        if (MerchantContext.isAdmin()) {
            return paramId;
        }
        return MerchantContext.requireMerchantId();
    }

    @Data
    static class ImportReq {
        private Long merchantId;
        private Long productId;
        private List<String> keys;
    }
}
