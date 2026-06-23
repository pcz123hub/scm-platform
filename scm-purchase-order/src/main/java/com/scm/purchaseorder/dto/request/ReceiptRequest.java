package com.scm.purchaseorder.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ReceiptRequest {

    @NotNull(message = "订单ID不能为空")
    private Long orderId;

    @NotNull(message = "订单明细ID不能为空")
    private Long orderItemId;

    @NotNull(message = "收货数量不能为空")
    private BigDecimal receiptQuantity;

    private Long warehouseId;
    private String warehouseName;
}
