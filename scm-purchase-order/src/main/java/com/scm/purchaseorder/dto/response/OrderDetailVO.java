package com.scm.purchaseorder.dto.response;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class OrderDetailVO {
    private Long id;
    private String orderNo;
    private Integer orderType;
    private String orderTypeName;
    private String title;
    private Long supplierId;
    private String supplierName;
    private Long buyerId;
    private String buyerName;
    private Long departmentId;
    private String departmentName;
    private BigDecimal totalAmount;
    private BigDecimal taxAmount;
    private String currency;
    private String paymentTerms;
    private LocalDateTime expectedDeliveryDate;
    private String deliveryAddress;
    private String remark;
    private Integer status;
    private String statusName;
    private Integer approvalStatus;
    private String approvalStatusName;
    private String currentApprovalNode;
    private Integer sourceType;
    private String sourceNo;
    private Integer version;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    private List<OrderItemVO> items;
    private List<ApprovalRecordVO> approvalRecords;
}
