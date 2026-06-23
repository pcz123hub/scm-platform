package com.scm.purchaseorder.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("scm_receipt_record")
public class ReceiptRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String receiptNo;

    private Long orderId;

    private Long orderItemId;

    private Long supplierId;

    private Long materialId;

    private BigDecimal receiptQuantity;

    private BigDecimal qualifiedQuantity;

    private BigDecimal rejectedQuantity;

    private Long warehouseId;

    private String warehouseName;

    private Integer status;

    private String receivedBy;

    private LocalDateTime receiveTime;

    private LocalDateTime createTime;
}
