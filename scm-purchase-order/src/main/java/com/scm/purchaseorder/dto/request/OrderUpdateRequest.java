package com.scm.purchaseorder.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class OrderUpdateRequest {

    @NotNull(message = "订单ID不能为空")
    private Long orderId;

    private String title;
    private Long supplierId;
    private String supplierName;
    private String paymentTerms;
    private LocalDateTime expectedDeliveryDate;
    private String deliveryAddress;
    private String remark;

    @Valid
    private List<OrderCreateRequest.OrderItemDTO> items;
}
