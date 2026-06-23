package com.scm.purchaseorder.dto.request;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
public class OrderQueryRequest {
    private Integer pageNum = 1;
    private Integer pageSize = 20;

    private String orderNo;
    private Long supplierId;
    private String supplierName;
    private Long buyerId;
    private Long departmentId;
    private Integer orderType;
    private List<Integer> statusList;
    private LocalDate startDate;
    private LocalDate endDate;
    private LocalDate expectedStartDate;
    private LocalDate expectedEndDate;
    private String materialName;
    private BigDecimal amountMin;
    private BigDecimal amountMax;
    private String sortField;
    private String sortOrder;
}
