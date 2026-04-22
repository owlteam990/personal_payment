package com.payment.config;

import com.payment.dto.resp.CommonResp;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.stream.Collectors;

/**
 * 全局异常处理
 *
 * @author dev
 * @date 2026-04-22
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 参数校验失败
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public CommonResp<Void> handleValidation(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining("; "));
        return CommonResp.fail(400, message);
    }

    /**
     * 请求参数类型转换失败（如传入 "undefined" 给 Long 类型参数）
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public CommonResp<Void> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        return CommonResp.fail(400, "参数 " + ex.getName() + " 值无效：" + ex.getValue());
    }

    /**
     * 业务异常（参数错误、库存不足等）
     */
    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public CommonResp<Void> handleIllegalArgument(IllegalArgumentException ex) {
        return CommonResp.fail(400, ex.getMessage());
    }

    /**
     * 业务状态异常（订单状态不允许操作等）
     */
    @ExceptionHandler(IllegalStateException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public CommonResp<Void> handleIllegalState(IllegalStateException ex) {
        return CommonResp.fail(409, ex.getMessage());
    }

    /**
     * 未预期的系统异常
     */
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public CommonResp<Void> handleException(Exception ex) {
        log.error("系统异常", ex);
        return CommonResp.fail(500, "系统繁忙，请稍后再试");
    }
}
