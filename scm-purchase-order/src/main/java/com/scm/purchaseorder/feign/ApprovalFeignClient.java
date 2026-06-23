package com.scm.purchaseorder.feign;

import com.scm.purchaseorder.feign.fallback.ApprovalFeignFallbackFactory;
import com.scm.common.result.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;
import java.util.Map;

@FeignClient(name = "scm-approval", fallbackFactory = ApprovalFeignFallbackFactory.class)
public interface ApprovalFeignClient {

    @PostMapping("/approval/flow")
    Result<Map<String, Object>> getApprovalFlow(@RequestBody Map<String, Object> request);

    @PostMapping("/approval/submit")
    Result<Void> submit(@RequestBody Map<String, Object> request);

    @PostMapping("/approval/approve")
    Result<Map<String, Object>> approve(@RequestBody Map<String, Object> request);

    @PostMapping("/approval/reject")
    Result<Void> reject(@RequestBody Map<String, Object> request);

    @PostMapping("/approval/records")
    Result<List<Map<String, Object>>> getApprovalRecords(@RequestBody Map<String, Object> request);
}
