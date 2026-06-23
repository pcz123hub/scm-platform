package com.scm.purchaseorder.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class InquiryCreateRequest {

    @NotBlank(message = "询价标题不能为空")
    private String title;

    @NotNull(message = "截止时间不能为空")
    private LocalDateTime deadline;

    @NotEmpty(message = "供应商列表不能为空")
    private List<Long> supplierIds;

    @Valid
    @NotEmpty(message = "询价物料不能为空")
    private List<InquiryItemDTO> items;

    @Data
    public static class InquiryItemDTO {
        @NotNull(message = "物料ID不能为空")
        private Long materialId;
        private String materialCode;
        private String materialName;
        private String specification;
        private String unit;
        private java.math.BigDecimal quantity;
    }
}
