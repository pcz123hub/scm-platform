package com.scm.purchaseorder.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("scm_inquiry_sheet")
public class InquirySheet {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String inquiryNo;

    private String title;

    private Integer status;

    private Long buyerId;

    private Long bidSupplierId;

    private BigDecimal bidAmount;

    private String bidReason;

    private Long orderId;

    private LocalDateTime deadline;

    private LocalDateTime createTime;
}
