package com.payment.repository;

import com.payment.entity.Product;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * 商品 Repository
 *
 * @author dev
 * @date 2026-04-22
 */
public interface ProductRepository extends JpaRepository<Product, Long> {

    /**
     * 查询指定商户的上架商品，按 sortOrder 倒序
     */
    List<Product> findByMerchantIdAndStatusOrderBySortOrderDesc(Long merchantId, Integer status);

    /**
     * 查询指定商户的所有商品
     */
    List<Product> findByMerchantId(Long merchantId, Sort sort);

    /**
     * Admin 用：查询全部商品（原有方法保留）
     */
    List<Product> findByStatusOrderBySortOrderDesc(Integer status);
}
