package com.scm.purchaseorder.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("scm_inquiry_quote")
public class InquiryQuote {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long inquiryId;

    private Long supplierId;

    private String supplierName;

    private BigDecimal quoteAmount;

    private Integer deliveryDays;

    private String paymentTerms;

    private LocalDateTime validUntil;

    private String remark;

    private Integer status;

    private LocalDateTime createTime;
}
