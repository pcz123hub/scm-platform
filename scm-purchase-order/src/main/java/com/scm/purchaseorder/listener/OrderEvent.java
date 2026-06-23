package com.scm.purchaseorder.listener;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderEvent implements Serializable {

    private String messageId;
    private String businessType;
    private Long businessId;
    private String businessNo;
    private String eventType;
    private Integer fromStatus;
    private Integer toStatus;
    private Long operatorId;
    private String operatorName;
    private Long operateTime;
    private BigDecimal totalAmount;
    private Long supplierId;
}
