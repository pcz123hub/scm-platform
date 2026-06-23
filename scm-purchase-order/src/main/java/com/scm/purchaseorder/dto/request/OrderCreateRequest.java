package com.scm.purchaseorder.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class OrderCreateRequest {

    @NotNull(message = "采购类型不能为空")
    private Integer orderType;

    @NotBlank(message = "订单标题不能为空")
    private String title;

    @NotNull(message = "供应商ID不能为空")
    private Long supplierId;

    @NotBlank(message = "供应商名称不能为空")
    private String supplierName;

    @NotNull(message = "部门ID不能为空")
    private Long departmentId;

    @NotBlank(message = "部门名称不能为空")
    private String departmentName;

    private String paymentTerms;
    private LocalDateTime expectedDeliveryDate;
    private String deliveryAddress;
    private String remark;

    private Integer sourceType;
    private String sourceNo;

    @Valid
    @NotEmpty(message = "订单明细不能为空")
    private List<OrderItemDTO> items;

    @Data
    public static class OrderItemDTO {
        @NotNull(message = "物料ID不能为空")
        private Long materialId;

        @NotBlank(message = "物料编码不能为空")
        private String materialCode;

        @NotBlank(message = "物料名称不能为空")
        private String materialName;

        private String specification;
        private String unit;

        @NotNull(message = "采购数量不能为空")
        private BigDecimal quantity;

        @NotNull(message = "单价不能为空")
        private BigDecimal unitPrice;

        private BigDecimal taxRate = new BigDecimal("13.00");
        private LocalDateTime expectedDate;
        private String remark;
    }
}
