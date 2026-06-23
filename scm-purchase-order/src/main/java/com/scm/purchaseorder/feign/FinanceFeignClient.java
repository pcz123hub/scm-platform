package com.scm.purchaseorder.feign;

import com.scm.purchaseorder.feign.fallback.FinanceFeignFallbackFactory;
import com.scm.common.result.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

@FeignClient(name = "scm-finance", fallbackFactory = FinanceFeignFallbackFactory.class)
public interface FinanceFeignClient {

    @PostMapping("/finance/reconciliation/push")
    Result<Void> pushReconciliationData(@RequestBody Map<String, Object> data);
}
