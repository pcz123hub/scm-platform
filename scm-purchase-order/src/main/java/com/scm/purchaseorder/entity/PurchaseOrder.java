package com.scm.purchaseorder.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.scm.common.model.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("scm_purchase_order")
public class PurchaseOrder extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String orderNo;

    private Integer orderType;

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

    private Integer approvalStatus;

    private String currentApprovalNode;

    private Integer sourceType;

    private String sourceNo;

    @Version
    private Integer version;
}
