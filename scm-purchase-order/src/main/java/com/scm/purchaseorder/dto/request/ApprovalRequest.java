package com.scm.purchaseorder.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ApprovalRequest {

    @NotNull(message = "订单ID不能为空")
    private Long orderId;

    private String approvalComment;
}
