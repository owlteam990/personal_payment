package com.payment.controller;

import com.payment.dto.resp.CommonResp;
import com.payment.dto.resp.OrderDetailResp;
import com.payment.enums.OrderStatus;
import com.payment.repository.OrderRepository;
import com.payment.service.OrderService;
import com.payment.util.MerchantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * 商家端订单接口
 *
 * @author dev
 * @date 2026-04-22
 */
@RestController
@RequestMapping("/api/merchant/order")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('MERCHANT', 'ADMIN')")
public class MerchantOrderController {

    private final OrderService orderService;
    private final OrderRepository orderRepository;

    /**
     * 查询待确认订单列表（管理端首页核心接口）
     * 商户只查自己的，Admin 需传 merchantId 参数
     *
     * @return 待确认订单列表，按下单时间正序排列
     */
    @GetMapping("/pending")
    public CommonResp<java.util.List<OrderDetailResp>> listPending(
            @RequestParam(required = false) Long merchantId) {
        Long mid = resolveId(merchantId);
        return CommonResp.success(orderService.listPendingOrders(mid));
    }

    /**
     * 商家确认收款，触发系统自动发货
     *
     * @param orderNo 订单号
     * @return 操作结果
     */
    @PostMapping("/{orderNo}/confirm")
    public CommonResp<Void> confirm(@PathVariable String orderNo) {
        orderService.confirmOrder(orderNo);
        return CommonResp.success(null);
    }

    /**
     * 商家主动关闭订单
     *
     * @param orderNo 订单号
     * @return 操作结果
     */
    @PostMapping("/{orderNo}/close")
    public CommonResp<Void> close(@PathVariable String orderNo) {
        orderService.closeOrder(orderNo);
        return CommonResp.success(null);
    }

    /**
     * 查询历史订单（支持状态筛选）
     * 商户只查自己的；Admin 可传 merchantId 指定商户，不传则查全部
     *
     * @param merchantId Admin 专用，指定商户 ID（可选）
     * @param status     订单状态（可选）
     * @param pageable   分页参数
     * @return 分页订单列表
     */
    @GetMapping("/list")
    public CommonResp<Page<OrderDetailResp>> listOrders(
            @RequestParam(required = false) Long merchantId,
            @RequestParam(required = false) Integer status,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        Long mid = MerchantContext.isAdmin() ? merchantId : MerchantContext.requireMerchantId();
        return CommonResp.success(orderService.listOrders(mid, status, pageable));
    }

    /**
     * 区间统计：成交笔数 + 收款总额
     *
     * @param merchantId Admin 专用，指定商户 ID（可选，不传查全部）
     * @param start      起始日期（yyyy-MM-dd），不传默认今日
     * @param end        结束日期（yyyy-MM-dd，含当天），不传默认今日
     * @return { count, amount }
     */
    @GetMapping("/stats")
    @Transactional(readOnly = true)
    public CommonResp<Map<String, Object>> stats(
            @RequestParam(required = false) Long merchantId,
            @RequestParam(required = false) String start,
            @RequestParam(required = false) String end) {
        Long mid = MerchantContext.isAdmin() ? merchantId : MerchantContext.requireMerchantId();
        int completedCode = OrderStatus.COMPLETED.getCode();

        // 默认今日
        LocalDateTime from = (start != null ? LocalDate.parse(start) : LocalDate.now()).atStartOfDay();
        // end 日期取次日零点，实现"含当天"语义
        LocalDateTime to = (end != null ? LocalDate.parse(end) : LocalDate.now()).plusDays(1).atStartOfDay();

        long count;
        BigDecimal amount;
        if (mid != null) {
            count  = orderRepository.countRangeByMerchantIdAndStatus(mid, completedCode, from, to);
            amount = orderRepository.sumRangeAmountByMerchantIdAndStatus(mid, completedCode, from, to);
        } else {
            count  = orderRepository.countRangeByStatus(completedCode, from, to);
            amount = orderRepository.sumRangeAmountByStatus(completedCode, from, to);
        }

        return CommonResp.success(Map.of(
                "count",  count,
                "amount", amount
        ));
    }

    /**
     * 解析商户 ID：商户角色取 token 中的 id，Admin 取请求参数（不传则返回 null 表示查全部）
     */
    private Long resolveId(Long paramId) {
        if (MerchantContext.isAdmin()) {
            return paramId; // null = 全部商户
        }
        return MerchantContext.requireMerchantId();
    }
}
