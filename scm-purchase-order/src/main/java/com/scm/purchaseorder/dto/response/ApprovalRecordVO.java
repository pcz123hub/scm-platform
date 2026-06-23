package com.scm.purchaseorder.dto.response;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ApprovalRecordVO {
    private Long id;
    private String nodeName;
    private Integer nodeOrder;
    private Long approverId;
    private String approverName;
    private Integer approvalStatus;
    private String approvalStatusName;
    private String approvalComment;
    private LocalDateTime operatedAt;
}
