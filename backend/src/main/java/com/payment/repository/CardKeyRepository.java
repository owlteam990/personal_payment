package com.payment.repository;

import com.payment.entity.CardKey;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * 卡密 Repository
 *
 * @author dev
 * @date 2026-04-22
 */
public interface CardKeyRepository extends JpaRepository<CardKey, Long> {

    /**
     * 取出指定商品最早录入的一条未使用卡密
     */
    Optional<CardKey> findFirstByProductIdAndStatusOrderByIdAsc(Long productId, Integer status);

    /**
     * 统计指定商品剩余可用卡密数量
     */
    long countByProductIdAndStatus(Long productId, Integer status);

    Page<CardKey> findByMerchantIdAndProductIdAndStatus(Long merchantId, Long productId, Integer status, Pageable pageable);

    Page<CardKey> findByMerchantIdAndProductId(Long merchantId, Long productId, Pageable pageable);

    Page<CardKey> findByMerchantIdAndStatus(Long merchantId, Integer status, Pageable pageable);

    Page<CardKey> findByMerchantId(Long merchantId, Pageable pageable);

    // Admin 全局查询（保留）
    Page<CardKey> findByProductIdAndStatus(Long productId, Integer status, Pageable pageable);
    Page<CardKey> findByProductId(Long productId, Pageable pageable);
    Page<CardKey> findByStatus(Integer status, Pageable pageable);
}
