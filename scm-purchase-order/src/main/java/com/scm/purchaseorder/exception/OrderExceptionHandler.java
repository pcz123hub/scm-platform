package com.scm.purchaseorder.exception;

import com.scm.common.result.ErrorCode;
import com.scm.common.result.Result;
import feign.FeignException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class OrderExceptionHandler {

    @ExceptionHandler(FeignException.class)
    public Result<Void> handleFeign(FeignException e) {
        log.error("服务调用异常: service={}, status={}",
                e.request() != null ? e.request().url() : "unknown", e.status(), e);
        if (e.status() == 503) {
            return Result.error(ErrorCode.SERVICE_UNAVAILABLE);
        }
        return Result.error(ErrorCode.INTERNAL_ERROR.getCode(), "服务调用失败，请稍后重试");
    }
}
