package com.scm.purchaseorder.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class InquiryQuoteRequest {

    @NotNull(message = "询价单ID不能为空")
    private Long inquiryId;

    @NotNull(message = "报价金额不能为空")
    private BigDecimal quoteAmount;

    private Integer deliveryDays;
    private String paymentTerms;
    private LocalDateTime validUntil;
    private String remark;
}
