package com.scm.purchaseorder.service;

import com.scm.purchaseorder.dto.request.ApprovalRequest;
import com.scm.purchaseorder.dto.request.ReceiptRequest;
import com.scm.purchaseorder.dto.request.ShipRequest;

public interface PurchaseOrderFlowService {

    void submitApproval(Long orderId, Long operatorId, String operatorName);

    void approve(ApprovalRequest request, Long operatorId, String operatorName);

    void reject(ApprovalRequest request, Long operatorId, String operatorName);

    void withdraw(Long orderId, Long operatorId, String operatorName);

    void cancel(Long orderId, Long operatorId, String operatorName);

    void supplierConfirm(Long orderId, Long supplierId);

    void ship(ShipRequest request, Long operatorId, String operatorName);

    void receive(ReceiptRequest request, Long operatorId, String operatorName);
}
