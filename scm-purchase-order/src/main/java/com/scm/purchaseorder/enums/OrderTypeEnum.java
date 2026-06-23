package com.scm.purchaseorder.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum OrderTypeEnum {
    STANDARD(1, "标准采购"),
    URGENT(2, "紧急采购"),
    CONSIGNMENT(3, "寄售采购"),
    CROSS_COMPANY(4, "跨公司采购");

    private final int code;
    private final String name;

    public static OrderTypeEnum of(int code) {
        for (OrderTypeEnum e : values()) {
            if (e.code == code) return e;
        }
        return null;
    }
}
