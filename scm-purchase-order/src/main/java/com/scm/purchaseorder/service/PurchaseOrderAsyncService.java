package com.scm.purchaseorder.service;

import com.scm.purchaseorder.listener.OrderEvent;

public interface PurchaseOrderAsyncService {

    void sendOrderStatusEvent(OrderEvent event);

    void sendFinanceReconciliationEvent(OrderEvent event);

    void sendShipmentNotificationEvent(OrderEvent event);
}
