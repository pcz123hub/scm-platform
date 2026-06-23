package com.scm.purchaseorder.feign.fallback;

import com.scm.common.result.ErrorCode;
import com.scm.common.result.Result;
import com.scm.purchaseorder.feign.InventoryFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

import java.util.Map;

@Slf4j
@Component
public class InventoryFeignFallbackFactory implements FallbackFactory<InventoryFeignClient> {

    @Override
    public InventoryFeignClient create(Throwable cause) {
        log.error("库存服务调用失败: {}", cause.getMessage());
        return new InventoryFeignClient() {
            @Override
            public Result<Void> preOccupy(Map<String, Object> request) {
                return Result.error(ErrorCode.INVENTORY_SERVICE_ERROR);
            }

            @Override
            public Result<Void> release(Map<String, Object> request) {
                return Result.error(ErrorCode.INVENTORY_SERVICE_ERROR);
            }

            @Override
            public Result<Void> inbound(Map<String, Object> request) {
                return Result.error(ErrorCode.INVENTORY_SERVICE_ERROR);
            }
        };
    }
}
