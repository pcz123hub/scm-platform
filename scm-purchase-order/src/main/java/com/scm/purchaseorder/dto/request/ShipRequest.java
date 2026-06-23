package com.scm.purchaseorder.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class ShipRequest {

    @NotNull(message = "订单ID不能为空")
    private Long orderId;

    @NotBlank(message = "物流单号不能为空")
    private String trackingNo;

    private String logisticsCompany;
    private LocalDateTime estimatedArrival;
    private String remark;
}
