package com.scm.purchaseorder.dto.response;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class OrderItemVO {
    private Long id;
    private Long orderId;
    private Integer lineNo;
    private Long materialId;
    private String materialCode;
    private String materialName;
    private String specification;
    private String unit;
    private BigDecimal quantity;
    private BigDecimal receivedQuantity;
    private BigDecimal qualifiedQuantity;
    private BigDecimal unitPrice;
    private BigDecimal taxRate;
    private BigDecimal lineTotal;
    private LocalDateTime expectedDate;
    private String remark;
}
