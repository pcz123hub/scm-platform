package com.scm.purchaseorder.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("scm_order_log")
public class PurchaseOrderLog {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long orderId;

    private String action;

    private String operator;

    private Long operatorId;

    private String content;

    private String detail;

    private LocalDateTime createTime;
}
