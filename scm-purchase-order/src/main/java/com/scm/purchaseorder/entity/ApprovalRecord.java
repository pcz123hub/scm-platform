package com.scm.purchaseorder.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("scm_approval_record")
public class ApprovalRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String businessType;

    private Long businessId;

    private String businessNo;

    private String nodeName;

    private Integer nodeOrder;

    private Long approverId;

    private String approverName;

    private Integer approvalStatus;

    private String approvalComment;

    private String assignedBy;

    private LocalDateTime operatedAt;

    private LocalDateTime createTime;
}
