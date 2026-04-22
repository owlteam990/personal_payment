package com.payment.controller;

import com.payment.dto.resp.CommonResp;
import com.payment.entity.PaymentCode;
import com.payment.repository.PaymentCodeRepository;
import com.payment.util.MerchantContext;
import com.payment.util.QrCodeUtil;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

/**
 * 管理端收款码接口（支持同类型多码 + 权重分配）
 *
 * @author dev
 * @date 2026-04-22
 */
@RestController
@RequestMapping("/api/admin/payment-code")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('MERCHANT', 'ADMIN')")
public class AdminPaymentCodeController {

    private final PaymentCodeRepository paymentCodeRepository;

    @Value("${upload.path}")
    private String uploadPath;

    @Value("${upload.url-prefix}")
    private String urlPrefix;

    @Value("${server.base-url}")
    private String baseUrl;

    /**
     * 查询收款码列表（Admin 不传 merchantId 返回全部）
     *
     * @param merchantId Admin 专用
     * @return 收款码列表
     */
    @GetMapping("/list")
    @Transactional(readOnly = true)
    public CommonResp<List<PaymentCode>> list(@RequestParam(required = false) Long merchantId) {
        Long mid = resolveMerchantId(merchantId);
        if (mid == null) {
            return CommonResp.success(paymentCodeRepository.findAll());
        }
        return CommonResp.success(paymentCodeRepository.findByMerchantId(mid));
    }

    /**
     * 上传收款码图片，解析二维码后新增一条记录（支持同类型多码）
     *
     * @param file       收款码图片
     * @param payType    支付方式：1=微信 2=支付宝
     * @param weight     分配权重，默认 1
     * @param merchantId Admin 专用
     * @return 保存后的收款码
     */
    @PostMapping("/upload")
    @Transactional(rollbackFor = Exception.class)
    public CommonResp<PaymentCode> upload(
            @RequestParam("file") MultipartFile file,
            @RequestParam("payType") Integer payType,
            @RequestParam(value = "weight", defaultValue = "1") Integer weight,
            @RequestParam(value = "merchantId", required = false) Long merchantId) {

        Long mid = resolveMerchantId(merchantId);

        // 1. 解析图片中的二维码内容
        String qrContent;
        try {
            qrContent = QrCodeUtil.decode(file.getInputStream());
        } catch (Exception e) {
            return CommonResp.fail(400, "二维码解析失败，请上传清晰的收款码图片");
        }

        // 2. 保存图片到本地磁盘
        String imageUrl;
        try {
            Path dir = Paths.get(uploadPath).toAbsolutePath();
            Files.createDirectories(dir);
            String ext = getExtension(file.getOriginalFilename());
            String filename = UUID.randomUUID().toString().replace("-", "") + ext;
            Files.write(dir.resolve(filename), file.getBytes());
            imageUrl = baseUrl + urlPrefix + filename;
        } catch (IOException e) {
            return CommonResp.fail(500, "图片保存失败");
        }

        // 3. 新增收款码记录（不做 upsert，同类型可多条）
        PaymentCode code = new PaymentCode();
        code.setMerchantId(mid);
        code.setPayType(payType);
        code.setImageUrl(imageUrl);
        code.setQrContent(qrContent);
        code.setWeight(weight > 0 ? weight : 1);
        code.setEnabled(1);

        return CommonResp.success(paymentCodeRepository.save(code));
    }

    /**
     * 修改收款码权重
     *
     * @param id  收款码 ID
     * @param req 权重值
     * @return 操作结果
     */
    @PostMapping("/{id}/weight")
    @Transactional(rollbackFor = Exception.class)
    public CommonResp<Void> updateWeight(@PathVariable Long id, @RequestBody WeightReq req) {
        paymentCodeRepository.findById(id).ifPresent(code -> {
            code.setWeight(req.getWeight() > 0 ? req.getWeight() : 1);
            paymentCodeRepository.save(code);
        });
        return CommonResp.success(null);
    }

    /**
     * 切换收款码启用/关闭状态
     *
     * @param id  收款码 ID
     * @param req 启用状态
     * @return 操作结果
     */
    @PostMapping("/{id}/toggle")
    @Transactional(rollbackFor = Exception.class)
    public CommonResp<Void> toggle(@PathVariable Long id, @RequestBody ToggleReq req) {
        paymentCodeRepository.findById(id).ifPresent(code -> {
            code.setEnabled(req.getEnabled() ? 1 : 0);
            paymentCodeRepository.save(code);
        });
        return CommonResp.success(null);
    }

    /**
     * 删除收款码
     *
     * @param id 收款码 ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    @Transactional(rollbackFor = Exception.class)
    public CommonResp<Void> delete(@PathVariable Long id) {
        paymentCodeRepository.deleteById(id);
        return CommonResp.success(null);
    }

    /** Admin 不传 merchantId 返回 null（查全部），商户取 token 中的 id */
    private Long resolveMerchantId(Long paramId) {
        if (MerchantContext.isAdmin()) {
            return paramId;
        }
        return MerchantContext.requireMerchantId();
    }

    private String getExtension(String filename) {
        if (filename == null) {
            return ".png";
        }
        int dot = filename.lastIndexOf('.');
        return dot >= 0 ? filename.substring(dot) : ".png";
    }

    @Data
    static class WeightReq {
        private Integer weight;
    }

    @Data
    static class ToggleReq {
        private Boolean enabled;
    }
}
