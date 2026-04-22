package com.payment.repository;

import com.payment.entity.PaymentCode;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * 收款码 Repository
 *
 * @author dev
 * @date 2026-04-22
 */
public interface PaymentCodeRepository extends JpaRepository<PaymentCode, Long> {

    /**
     * 查询指定商户的收款码列表
     */
    List<PaymentCode> findByMerchantId(Long merchantId);

    /**
     * 按商户 + 支付类型查询（同类型可多条）
     */
    List<PaymentCode> findByMerchantIdAndPayType(Long merchantId, Integer payType);

    /**
     * 按商户 + 支付类型 + 启用状态查询，用于加权随机选码
     */
    List<PaymentCode> findByMerchantIdAndPayTypeAndEnabled(Long merchantId, Integer payType, Integer enabled);
}
