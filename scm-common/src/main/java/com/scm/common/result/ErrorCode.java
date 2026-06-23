package com.scm.common.result;

public enum ErrorCode {
    // === 通用 (1xxx) ===
    SUCCESS(200, "成功"),
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未授权，请先登录"),
    FORBIDDEN(403, "无权限访问"),
    NOT_FOUND(404, "资源不存在"),
    METHOD_NOT_ALLOWED(405, "请求方法不允许"),
    TOO_MANY_REQUESTS(429, "请求过于频繁"),
    INTERNAL_ERROR(500, "系统内部错误"),
    SERVICE_UNAVAILABLE(503, "服务暂不可用"),

    // === 订单模块 (3xxx) ===
    ORDER_NOT_FOUND(3000, "订单不存在"),
    ORDER_STATUS_INVALID(3001, "订单状态不允许此操作"),
    ORDER_AMOUNT_INVALID(3002, "订单金额异常"),
    ORDER_ITEM_EMPTY(3003, "订单明细不能为空"),
    ORDER_SUPPLIER_INVALID(3004, "供应商信息异常"),
    ORDER_LOCK_FAIL(3005, "订单被其他操作锁定，请稍后重试"),
    ORDER_DUPLICATE_SUBMIT(3006, "请勿重复提交"),
    ORDER_NO_GEN_FAIL(3007, "订单编号生成失败"),
    ORDER_NOT_YOURS(3008, "无权操作此订单"),
    ORDER_CANCEL_INVALID(3009, "当前状态不允许取消"),

    // === 审批模块 (31xx) ===
    APPROVAL_NOT_FOUND(3100, "审批记录不存在"),
    APPROVAL_NOT_YOUR_TURN(3101, "当前不是您的审批节点"),
    APPROVAL_ALREADY_PROCESSED(3102, "该审批已被处理"),
    APPROVAL_FLOW_ERROR(3103, "审批流配置异常"),

    // === 库存模块 (32xx) ===
    INVENTORY_SHORTAGE(3200, "库存不足"),
    INVENTORY_LOCK_FAIL(3201, "库存锁定失败"),
    INVENTORY_SERVICE_ERROR(3202, "库存服务调用异常"),

    // === 供应商模块 (33xx) ===
    SUPPLIER_NOT_FOUND(3300, "供应商不存在"),
    SUPPLIER_INACTIVE(3301, "供应商已禁用"),
    SUPPLIER_SERVICE_ERROR(3302, "供应商服务调用异常"),

    // === 财务模块 (34xx) ===
    FINANCE_SERVICE_ERROR(3400, "财务服务调用异常"),
    RECONCILIATION_FAIL(3401, "对账数据推送失败"),

    // === 收货模块 (35xx) ===
    RECEIPT_QUANTITY_EXCEED(3500, "收货数量超过采购数量"),
    RECEIPT_DUPLICATE(3501, "请勿重复收货"),
    RECEIPT_NOT_FOUND(3502, "收货记录不存在"),
    ;

    private final int code;
    private final String message;

    ErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}
