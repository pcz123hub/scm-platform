package com.scm.purchaseorder.service;

import com.scm.purchaseorder.dto.request.OrderCreateRequest;
import com.scm.purchaseorder.dto.request.OrderQueryRequest;
import com.scm.purchaseorder.dto.request.OrderUpdateRequest;
import com.scm.purchaseorder.dto.response.OrderDetailVO;
import com.scm.purchaseorder.dto.response.OrderVO;
import com.scm.common.result.PageResult;

public interface PurchaseOrderService {

    Long createOrder(OrderCreateRequest request, Long operatorId, String operatorName);

    void updateOrder(OrderUpdateRequest request, Long operatorId);

    OrderDetailVO getOrderDetail(Long id);

    PageResult<OrderVO> pageQuery(OrderQueryRequest request);

    void deleteOrder(Long id, Long operatorId);
}
