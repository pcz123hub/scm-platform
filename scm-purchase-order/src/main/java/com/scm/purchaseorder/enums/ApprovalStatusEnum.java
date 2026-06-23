package com.scm.purchaseorder.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ApprovalStatusEnum {
    NOT_SUBMITTED(0, "未提交"),
    IN_PROGRESS(1, "审批中"),
    APPROVED(2, "通过"),
    REJECTED(3, "驳回"),
    WITHDRAWN(4, "撤回");

    private final int code;
    private final String name;

    public static ApprovalStatusEnum of(int code) {
        for (ApprovalStatusEnum e : values()) {
            if (e.code == code) return e;
        }
        return null;
    }
}
