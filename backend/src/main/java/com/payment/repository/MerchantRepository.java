package com.payment.repository;

import com.payment.entity.Merchant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * 商户 Repository
 *
 * @author dev
 * @date 2026-04-22
 */
public interface MerchantRepository extends JpaRepository<Merchant, Long> {

    /**
     * 按用户名查询商户
     */
    Optional<Merchant> findByUsername(String username);

    /**
     * 按 App ID 查询商户（开放 API 鉴权使用）
     */
    Optional<Merchant> findByAppId(String appId);
}
