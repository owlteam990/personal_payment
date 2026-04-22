package com.payment;

import com.payment.entity.PaymentCode;
import com.payment.entity.Product;
import com.payment.repository.PaymentCodeRepository;
import com.payment.repository.ProductRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 订单核心流程接口测试
 *
 * @author dev
 * @date 2026-04-22
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class OrderApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private PaymentCodeRepository paymentCodeRepository;

    private Long productId;

    @BeforeEach
    void setUp() {
        // 准备测试商品
        Product product = new Product();
        product.setName("测试商品-月付");
        product.setPrice(new BigDecimal("29.00"));
        product.setDeliveryType(2); // 固定内容
        product.setDeliveryConfig("{\"content\":\"测试发货内容\"}");
        product.setStatus(1);
        product.setSortOrder(1);
        productId = productRepository.save(product).getId();

        // 准备测试收款码（支付宝）
        if (paymentCodeRepository.findByPayTypeAndEnabled(2, 1).isEmpty()) {
            PaymentCode code = new PaymentCode();
            code.setPayType(2);
            code.setImageUrl("https://example.com/alipay-qr.png");
            code.setQrContent("https://qr.alipay.com/test123456");
            code.setEnabled(1);
            paymentCodeRepository.save(code);
        }
    }

    @Test
    @DisplayName("商家登录 - 成功返回 JWT")
    void testMerchantLogin() throws Exception {
        mockMvc.perform(post("/api/merchant/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                Map.of("username", "admin", "password", "admin123"))))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.token").isNotEmpty());
    }

    @Test
    @DisplayName("买家创建订单 - 支付宝，返回含金额的动态二维码")
    void testCreateOrder() throws Exception {
        Map<String, Object> req = Map.of(
                "productId", productId,
                "payType", 2,
                "buyerContact", "test@example.com"
        );

        mockMvc.perform(post("/api/order/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.orderNo").isNotEmpty())
                .andExpect(jsonPath("$.data.payAmount").isNotEmpty())
                .andExpect(jsonPath("$.data.dynamicQr").value(true))
                .andExpect(jsonPath("$.data.qrImageUrl").value(org.hamcrest.Matchers.startsWith("data:image/png;base64,")));
    }

    @Test
    @DisplayName("查询订单状态 - 新建订单为待付款状态")
    void testGetOrderStatus() throws Exception {
        // 先创建订单
        Map<String, Object> req = Map.of(
                "productId", productId,
                "payType", 2,
                "buyerContact", "status-test@example.com"
        );

        String createResult = mockMvc.perform(post("/api/order/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andReturn().getResponse().getContentAsString();

        String orderNo = objectMapper.readTree(createResult)
                .path("data").path("orderNo").asText();

        // 查询状态
        mockMvc.perform(get("/api/order/{orderNo}/status", orderNo))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.status").value(0))
                .andExpect(jsonPath("$.data.statusDesc").value("待付款"));
    }

    @Test
    @DisplayName("创建订单 - 参数校验，联系方式格式错误返回 400")
    void testCreateOrderValidation() throws Exception {
        Map<String, Object> req = Map.of(
                "productId", productId,
                "payType", 2,
                "buyerContact", "not-a-valid-contact"
        );

        mockMvc.perform(post("/api/order/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andDo(print())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400));
    }
}
