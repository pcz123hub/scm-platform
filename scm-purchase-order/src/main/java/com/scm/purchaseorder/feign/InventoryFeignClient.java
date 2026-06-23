package com.scm.purchaseorder.feign;

import com.scm.purchaseorder.feign.fallback.InventoryFeignFallbackFactory;
import com.scm.common.result.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

@FeignClient(name = "scm-inventory", fallbackFactory = InventoryFeignFallbackFactory.class)
public interface InventoryFeignClient {

    @PostMapping("/inventory/pre-occupy")
    Result<Void> preOccupy(@RequestBody Map<String, Object> request);

    @PostMapping("/inventory/release")
    Result<Void> release(@RequestBody Map<String, Object> request);

    @PostMapping("/inventory/inbound")
    Result<Void> inbound(@RequestBody Map<String, Object> request);
}
