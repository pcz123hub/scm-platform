package com.scm.purchaseorder.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum OrderActionEnum {
    CREATE("CREATE", "创建"),
    UPDATE("UPDATE", "修改"),
    SUBMIT("SUBMIT", "提交审批"),
    APPROVE("APPROVE", "审批通过"),
    REJECT("REJECT", "审批驳回"),
    WITHDRAW("WITHDRAW", "撤回"),
    CONFIRM("CONFIRM", "供应商确认"),
    SHIP("SHIP", "发货"),
    RECEIVE("RECEIVE", "收货"),
    CANCEL("CANCEL", "取消"),
    CLOSE("CLOSE", "关闭");

    private final String code;
    private final String name;
}
