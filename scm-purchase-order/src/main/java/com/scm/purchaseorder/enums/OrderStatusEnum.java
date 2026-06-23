package com.scm.purchaseorder.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum OrderStatusEnum {
    DRAFT(0, "草稿"),
    PENDING_APPROVAL(1, "审批中"),
    PENDING_SUPPLIER_CONFIRM(2, "待供应商确认"),
    PENDING_SHIP(3, "待发货"),
    SHIPPING(4, "发货中"),
    RECEIVED(5, "已收货"),
    WAREHOUSED(6, "已入库"),
    COMPLETED(7, "已完成"),
    CANCELLED(8, "已取消"),
    REJECTED(9, "已驳回");

    private final int code;
    private final String name;

    public static OrderStatusEnum of(int code) {
        for (OrderStatusEnum e : values()) {
            if (e.code == code) return e;
        }
        return null;
    }
}
