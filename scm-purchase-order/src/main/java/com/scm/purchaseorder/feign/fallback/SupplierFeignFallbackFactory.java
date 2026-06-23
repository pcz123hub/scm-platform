package com.scm.purchaseorder.feign.fallback;

import com.scm.common.result.ErrorCode;
import com.scm.common.result.Result;
import com.scm.purchaseorder.feign.SupplierFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

import java.util.Map;

@Slf4j
@Component
public class SupplierFeignFallbackFactory implements FallbackFactory<SupplierFeignClient> {

    @Override
    public SupplierFeignClient create(Throwable cause) {
        log.error("供应商服务调用失败: {}", cause.getMessage());
        return new SupplierFeignClient() {
            @Override
            public Result<Map<String, Object>> getSupplierById(Long id) {
                return Result.error(ErrorCode.SUPPLIER_SERVICE_ERROR);
            }

            @Override
            public Result<Boolean> isSupplierActive(Long id) {
                return Result.error(ErrorCode.SUPPLIER_SERVICE_ERROR);
            }
        };
    }
}
