package com.scm.purchaseorder.feign.fallback;

import com.scm.common.result.ErrorCode;
import com.scm.common.result.Result;
import com.scm.purchaseorder.feign.ApprovalFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Slf4j
@Component
public class ApprovalFeignFallbackFactory implements FallbackFactory<ApprovalFeignClient> {

    @Override
    public ApprovalFeignClient create(Throwable cause) {
        log.error("审批服务调用失败: {}", cause.getMessage());
        return new ApprovalFeignClient() {
            @Override
            public Result<Map<String, Object>> getApprovalFlow(Map<String, Object> request) {
                return Result.error(ErrorCode.APPROVAL_FLOW_ERROR);
            }

            @Override
            public Result<Void> submit(Map<String, Object> request) {
                return Result.error(ErrorCode.APPROVAL_FLOW_ERROR);
            }

            @Override
            public Result<Map<String, Object>> approve(Map<String, Object> request) {
                return Result.error(ErrorCode.APPROVAL_FLOW_ERROR);
            }

            @Override
            public Result<Void> reject(Map<String, Object> request) {
                return Result.error(ErrorCode.APPROVAL_FLOW_ERROR);
            }

            @Override
            public Result<List<Map<String, Object>>> getApprovalRecords(Map<String, Object> request) {
                return Result.error(ErrorCode.APPROVAL_FLOW_ERROR);
            }
        };
    }
}
