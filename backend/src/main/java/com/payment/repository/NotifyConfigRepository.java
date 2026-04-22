package com.payment.repository;

import com.payment.entity.NotifyConfig;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * 通知配置 Repository
 *
 * @author dev
 * @date 2026-04-22
 */
public interface NotifyConfigRepository extends JpaRepository<NotifyConfig, Long> {

    /**
     * 查询指定商户的指定渠道配置
     */
    Optional<NotifyConfig> findByMerchantIdAndChannel(Long merchantId, String channel);

    /**
     * 查询指定商户的全部渠道配置
     */
    List<NotifyConfig> findByMerchantId(Long merchantId);
}
