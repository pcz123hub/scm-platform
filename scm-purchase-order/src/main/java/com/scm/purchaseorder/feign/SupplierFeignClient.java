package com.scm.purchaseorder.feign;

import com.scm.purchaseorder.feign.fallback.SupplierFeignFallbackFactory;
import com.scm.common.result.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.Map;

@FeignClient(name = "scm-supplier", fallbackFactory = SupplierFeignFallbackFactory.class)
public interface SupplierFeignClient {

    @GetMapping("/supplier/{id}")
    Result<Map<String, Object>> getSupplierById(@PathVariable("id") Long id);

    @GetMapping("/supplier/{id}/status")
    Result<Boolean> isSupplierActive(@PathVariable("id") Long id);
}
