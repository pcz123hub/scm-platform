package com.scm.purchaseorder.service;

import com.scm.purchaseorder.entity.PurchaseOrderLog;

import java.util.List;

public interface OrderLogService {

    void log(Long orderId, String action, Long operatorId, String operatorName, String content);

    void log(Long orderId, String action, Long operatorId, String operatorName, String content, String detail);

    List<PurchaseOrderLog> getByOrderId(Long orderId);
}
