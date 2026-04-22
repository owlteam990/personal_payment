package com.payment.repository;

import com.payment.entity.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 订单 Repository
 *
 * @author dev
 * @date 2026-04-22
 */
public interface OrderRepository extends JpaRepository<Order, Long> {

    Optional<Order> findByOrderNo(String orderNo);

    /**
     * 查询指定商户的待确认订单，按下单时间正序
     */
    List<Order> findByMerchantIdAndStatusOrderByCreatedAtAsc(Long merchantId, Integer status);

    /**
     * 查询全部商户的待确认订单（Admin 用），按下单时间正序
     */
    List<Order> findByStatusOrderByCreatedAtAsc(Integer status);

    /**
     * 按商户 + 状态分页查询
     */
    Page<Order> findByMerchantIdAndStatus(Long merchantId, Integer status, Pageable pageable);

    /**
     * 按商户分页查询全部订单
     */
    Page<Order> findByMerchantId(Long merchantId, Pageable pageable);

    /**
     * Admin 用：按状态分页查询（全商户）
     */
    Page<Order> findByStatus(Integer status, Pageable pageable);

    /**
     * 查询指定商品当前待付款订单的已占用金额
     */
    List<BigDecimal> findPayAmountByProductIdAndStatus(Long productId, Integer status);

    /**
     * 查询所有已超时且仍为待付款状态的订单
     */
    List<Order> findByStatusAndExpiredAtBefore(Integer status, LocalDateTime now);

    /**
     * 按商户 ID 和商户侧订单号查询（开放 API 去重 & 查询使用）
     */
    Optional<Order> findByMerchantIdAndOutTradeNo(Long merchantId, String outTradeNo);

    /**
     * 统计指定商户区间内已完成订单笔数
     */
    @Query("SELECT COUNT(o) FROM Order o WHERE o.merchantId = :merchantId AND o.status = :status AND o.confirmedAt >= :from AND o.confirmedAt < :to")
    long countRangeByMerchantIdAndStatus(Long merchantId, Integer status, LocalDateTime from, LocalDateTime to);

    /**
     * 统计全部商户区间内已完成订单笔数（Admin 用）
     */
    @Query("SELECT COUNT(o) FROM Order o WHERE o.status = :status AND o.confirmedAt >= :from AND o.confirmedAt < :to")
    long countRangeByStatus(Integer status, LocalDateTime from, LocalDateTime to);

    /**
     * 统计指定商户区间内已完成订单收款总额
     */
    @Query("SELECT COALESCE(SUM(o.payAmount), 0) FROM Order o WHERE o.merchantId = :merchantId AND o.status = :status AND o.confirmedAt >= :from AND o.confirmedAt < :to")
    BigDecimal sumRangeAmountByMerchantIdAndStatus(Long merchantId, Integer status, LocalDateTime from, LocalDateTime to);

    /**
     * 统计全部商户区间内已完成订单收款总额（Admin 用）
     */
    @Query("SELECT COALESCE(SUM(o.payAmount), 0) FROM Order o WHERE o.status = :status AND o.confirmedAt >= :from AND o.confirmedAt < :to")
    BigDecimal sumRangeAmountByStatus(Integer status, LocalDateTime from, LocalDateTime to);
}
