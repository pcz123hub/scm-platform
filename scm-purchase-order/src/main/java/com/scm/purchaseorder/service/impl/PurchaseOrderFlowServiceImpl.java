package com.scm.purchaseorder.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.scm.common.exception.BusinessException;
import com.scm.common.result.ErrorCode;
import com.scm.purchaseorder.dto.request.ApprovalRequest;
import com.scm.purchaseorder.dto.request.ReceiptRequest;
import com.scm.purchaseorder.dto.request.ShipRequest;
import com.scm.purchaseorder.entity.PurchaseOrder;
import com.scm.purchaseorder.entity.PurchaseOrderItem;
import com.scm.purchaseorder.entity.ReceiptRecord;
import com.scm.purchaseorder.enums.OrderActionEnum;
import com.scm.purchaseorder.enums.OrderStatusEnum;
import com.scm.purchaseorder.feign.ApprovalFeignClient;
import com.scm.purchaseorder.feign.InventoryFeignClient;
import com.scm.purchaseorder.handler.DistributedLockHandler;
import com.scm.purchaseorder.handler.IdempotentHandler;
import com.scm.purchaseorder.handler.OrderNoGenerator;
import com.scm.purchaseorder.listener.OrderEvent;
import com.scm.purchaseorder.mapper.PurchaseOrderItemMapper;
import com.scm.purchaseorder.mapper.PurchaseOrderMapper;
import com.scm.purchaseorder.mapper.ReceiptRecordMapper;
import com.scm.purchaseorder.service.OrderLogService;
import com.scm.purchaseorder.service.PurchaseOrderAsyncService;
import com.scm.purchaseorder.service.PurchaseOrderFlowService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class PurchaseOrderFlowServiceImpl implements PurchaseOrderFlowService {

    private final PurchaseOrderMapper orderMapper;
    private final PurchaseOrderItemMapper itemMapper;
    private final ReceiptRecordMapper receiptRecordMapper;
    private final ApprovalFeignClient approvalFeignClient;
    private final InventoryFeignClient inventoryFeignClient;
    private final DistributedLockHandler lockHandler;
    private final IdempotentHandler idempotentHandler;
    private final OrderLogService orderLogService;
    private final PurchaseOrderAsyncService asyncService;
    private final OrderNoGenerator orderNoGenerator;
    private final RedisTemplate<String, Object> redisTemplate;

    private static final String CACHE_PREFIX = "cache:order:";

    @Override
    public void submitApproval(Long orderId, Long operatorId, String operatorName) {
        String lockKey = "lock:order:submit:" + orderId;
        lockHandler.executeWithLock(lockKey, 5, 10, () -> {
            PurchaseOrder order = getOrderById(orderId);

            if (order.getStatus() != OrderStatusEnum.DRAFT.getCode() &&
                    order.getStatus() != OrderStatusEnum.REJECTED.getCode()) {
                throw new BusinessException(ErrorCode.ORDER_STATUS_INVALID);
            }

            // 幂等校验
            if (!idempotentHandler.tryAcquire("submit:" + orderId)) {
                throw new BusinessException(ErrorCode.ORDER_DUPLICATE_SUBMIT);
            }

            // 获取物料类别（用于审批流判断）
            List<String> materialCategories = getMaterialCategories(orderId);

            // 调用审批服务获取审批流
            Map<String, Object> flowRequest = new HashMap<>();
            flowRequest.put("businessType", "PURCHASE_ORDER");
            flowRequest.put("amount", order.getTotalAmount());
            flowRequest.put("departmentId", order.getDepartmentId());
            flowRequest.put("materialCategories", materialCategories);
            var flowResult = approvalFeignClient.getApprovalFlow(flowRequest);

            if (flowResult.getCode() != 200) {
                throw new BusinessException(ErrorCode.APPROVAL_FLOW_ERROR);
            }

            Map<String, Object> flowData = flowResult.getData();

            // 如果金额 < 5000 自动通过
            if (order.getTotalAmount().compareTo(BigDecimal.valueOf(5000)) < 0) {
                order.setStatus(OrderStatusEnum.PENDING_SUPPLIER_CONFIRM.getCode());
                order.setApprovalStatus(2);
                order.setCurrentApprovalNode(null);
                orderMapper.updateById(order);
                evictCache(orderId);

                orderLogService.log(orderId, OrderActionEnum.APPROVE.getCode(), operatorId, operatorName,
                        "金额小于5000元，自动审批通过");
                return;
            }

            // 提交审批
            Map<String, Object> submitRequest = new HashMap<>();
            submitRequest.put("businessType", "PURCHASE_ORDER");
            submitRequest.put("businessId", orderId);
            submitRequest.put("businessNo", order.getOrderNo());
            submitRequest.put("submitterId", operatorId);
            submitRequest.put("submitterName", operatorName);
            submitRequest.put("nodes", flowData.get("nodes"));
            var submitResult = approvalFeignClient.submit(submitRequest);

            if (submitResult.getCode() != 200) {
                throw new BusinessException(ErrorCode.APPROVAL_FLOW_ERROR);
            }

            // 更新订单状态
            order.setStatus(OrderStatusEnum.PENDING_APPROVAL.getCode());
            order.setApprovalStatus(1);
            order.setCurrentApprovalNode(flowData.get("currentNodeName") != null ?
                    flowData.get("currentNodeName").toString() : null);
            orderMapper.updateById(order);
            evictCache(orderId);

            orderLogService.log(orderId, OrderActionEnum.SUBMIT.getCode(), operatorId, operatorName,
                    "提交审批，当前节点：" + order.getCurrentApprovalNode());

            // 异步通知
            asyncService.sendOrderStatusEvent(buildEvent(order, OrderStatusEnum.DRAFT,
                    OrderStatusEnum.PENDING_APPROVAL, operatorId, operatorName, "SUBMIT"));
        });
    }

    @Override
    public void approve(ApprovalRequest request, Long operatorId, String operatorName) {
        String lockKey = "lock:order:approve:" + request.getOrderId();
        lockHandler.executeWithLock(lockKey, 5, 10, () -> {
            PurchaseOrder order = getOrderById(request.getOrderId());
            if (order.getStatus() != OrderStatusEnum.PENDING_APPROVAL.getCode()) {
                throw new BusinessException(ErrorCode.ORDER_STATUS_INVALID);
            }

            // 调用审批服务审批
            Map<String, Object> approveRequest = new HashMap<>();
            approveRequest.put("businessType", "PURCHASE_ORDER");
            approveRequest.put("businessId", request.getOrderId());
            approveRequest.put("approverId", operatorId);
            approveRequest.put("approverName", operatorName);
            approveRequest.put("comment", request.getApprovalComment());
            var result = approvalFeignClient.approve(approveRequest);

            if (result.getCode() != 200) {
                throw new BusinessException(ErrorCode.APPROVAL_NOT_YOUR_TURN);
            }

            Map<String, Object> resultData = result.getData();
            boolean isLastNode = resultData != null && Boolean.TRUE.equals(resultData.get("isLastNode"));

            if (isLastNode) {
                // 审批全部通过 → 待供应商确认
                order.setStatus(OrderStatusEnum.PENDING_SUPPLIER_CONFIRM.getCode());
                order.setApprovalStatus(2);
                order.setCurrentApprovalNode(null);
                orderMapper.updateById(order);

                // 审批通过后预占库存
                preOccupyInventory(order);

                orderLogService.log(order.getId(), OrderActionEnum.APPROVE.getCode(), operatorId, operatorName,
                        "审批通过，订单流转至待供应商确认");
            } else {
                // 还有下一审批节点
                String nextNode = resultData != null && resultData.get("nextNodeName") != null ?
                        resultData.get("nextNodeName").toString() : null;
                order.setCurrentApprovalNode(nextNode);
                orderMapper.updateById(order);

                orderLogService.log(order.getId(), OrderActionEnum.APPROVE.getCode(), operatorId, operatorName,
                        "审批通过，流转至：" + nextNode);
            }

            evictCache(order.getId());

            asyncService.sendOrderStatusEvent(buildEvent(order, OrderStatusEnum.PENDING_APPROVAL,
                    OrderStatusEnum.of(order.getStatus()), operatorId, operatorName, "APPROVE"));
        });
    }

    @Override
    public void reject(ApprovalRequest request, Long operatorId, String operatorName) {
        PurchaseOrder order = getOrderById(request.getOrderId());
        if (order.getStatus() != OrderStatusEnum.PENDING_APPROVAL.getCode()) {
            throw new BusinessException(ErrorCode.ORDER_STATUS_INVALID);
        }

        Map<String, Object> rejectRequest = new HashMap<>();
        rejectRequest.put("businessType", "PURCHASE_ORDER");
        rejectRequest.put("businessId", request.getOrderId());
        rejectRequest.put("approverId", operatorId);
        rejectRequest.put("approverName", operatorName);
        rejectRequest.put("comment", request.getApprovalComment());
        approvalFeignClient.reject(rejectRequest);

        order.setStatus(OrderStatusEnum.REJECTED.getCode());
        order.setApprovalStatus(3);
        order.setCurrentApprovalNode(null);
        orderMapper.updateById(order);
        evictCache(order.getId());

        orderLogService.log(order.getId(), OrderActionEnum.REJECT.getCode(), operatorId, operatorName,
                "审批驳回：" + request.getApprovalComment());

        asyncService.sendOrderStatusEvent(buildEvent(order, OrderStatusEnum.PENDING_APPROVAL,
                OrderStatusEnum.REJECTED, operatorId, operatorName, "REJECT"));
    }

    @Override
    public void withdraw(Long orderId, Long operatorId, String operatorName) {
        PurchaseOrder order = getOrderById(orderId);
        if (order.getStatus() != OrderStatusEnum.PENDING_APPROVAL.getCode()) {
            throw new BusinessException(ErrorCode.ORDER_STATUS_INVALID);
        }

        order.setStatus(OrderStatusEnum.DRAFT.getCode());
        order.setApprovalStatus(4);
        order.setCurrentApprovalNode(null);
        orderMapper.updateById(order);
        evictCache(orderId);

        orderLogService.log(orderId, OrderActionEnum.WITHDRAW.getCode(), operatorId, operatorName, "撤回审批");
    }

    @Override
    public void cancel(Long orderId, Long operatorId, String operatorName) {
        PurchaseOrder order = getOrderById(orderId);
        if (order.getStatus() == OrderStatusEnum.COMPLETED.getCode() ||
                order.getStatus() == OrderStatusEnum.CANCELLED.getCode()) {
            throw new BusinessException(ErrorCode.ORDER_CANCEL_INVALID);
        }

        // 如果审批通过后取消，需要释放预占库存
        if (order.getStatus() >= OrderStatusEnum.PENDING_SUPPLIER_CONFIRM.getCode() &&
                order.getStatus() < OrderStatusEnum.WAREHOUSED.getCode()) {
            releaseInventory(order);
        }

        order.setStatus(OrderStatusEnum.CANCELLED.getCode());
        orderMapper.updateById(order);
        evictCache(orderId);

        orderLogService.log(orderId, OrderActionEnum.CANCEL.getCode(), operatorId, operatorName, "取消订单");
    }

    @Override
    public void supplierConfirm(Long orderId, Long supplierId) {
        PurchaseOrder order = getOrderById(orderId);
        if (order.getStatus() != OrderStatusEnum.PENDING_SUPPLIER_CONFIRM.getCode()) {
            throw new BusinessException(ErrorCode.ORDER_STATUS_INVALID);
        }
        if (!order.getSupplierId().equals(supplierId)) {
            throw new BusinessException(ErrorCode.ORDER_NOT_YOURS);
        }

        order.setStatus(OrderStatusEnum.PENDING_SHIP.getCode());
        orderMapper.updateById(order);
        evictCache(orderId);

        orderLogService.log(orderId, OrderActionEnum.CONFIRM.getCode(), null, "供应商",
                "供应商确认订单");
    }

    @Override
    public void ship(ShipRequest request, Long operatorId, String operatorName) {
        PurchaseOrder order = getOrderById(request.getOrderId());
        if (order.getStatus() != OrderStatusEnum.PENDING_SHIP.getCode() &&
                order.getStatus() != OrderStatusEnum.SHIPPING.getCode()) {
            throw new BusinessException(ErrorCode.ORDER_STATUS_INVALID);
        }

        order.setStatus(OrderStatusEnum.SHIPPING.getCode());
        orderMapper.updateById(order);
        evictCache(order.getId());

        orderLogService.log(order.getId(), OrderActionEnum.SHIP.getCode(), operatorId, operatorName,
                "发货通知，物流单号：" + request.getTrackingNo());

        // 异步通知仓储部门
        asyncService.sendShipmentNotificationEvent(buildEvent(order,
                OrderStatusEnum.PENDING_SHIP, OrderStatusEnum.SHIPPING, operatorId, operatorName, "SHIP"));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void receive(ReceiptRequest request, Long operatorId, String operatorName) {
        String lockKey = "lock:order:receive:" + request.getOrderItemId();
        lockHandler.executeWithLock(lockKey, 5, 10, () -> {
            PurchaseOrder order = getOrderById(request.getOrderId());
            if (order.getStatus() != OrderStatusEnum.SHIPPING.getCode() &&
                    order.getStatus() != OrderStatusEnum.RECEIVED.getCode()) {
                throw new BusinessException(ErrorCode.ORDER_STATUS_INVALID);
            }

            PurchaseOrderItem item = itemMapper.selectById(request.getOrderItemId());
            if (item == null) {
                throw new BusinessException(ErrorCode.ORDER_NOT_FOUND, "订单明细不存在");
            }

            // 校验收货数量
            BigDecimal newReceived = item.getReceivedQuantity().add(request.getReceiptQuantity());
            if (newReceived.compareTo(item.getQuantity()) > 0) {
                throw new BusinessException(ErrorCode.RECEIPT_QUANTITY_EXCEED);
            }

            // 幂等校验
            if (!idempotentHandler.tryAcquire("receive:" + request.getOrderItemId() + ":" + request.getReceiptQuantity())) {
                throw new BusinessException(ErrorCode.RECEIPT_DUPLICATE);
            }

            // 保存收货记录
            ReceiptRecord record = new ReceiptRecord();
            record.setReceiptNo("RC" + System.currentTimeMillis());
            record.setOrderId(order.getId());
            record.setOrderItemId(item.getId());
            record.setSupplierId(order.getSupplierId());
            record.setMaterialId(item.getMaterialId());
            record.setReceiptQuantity(request.getReceiptQuantity());
            record.setWarehouseId(request.getWarehouseId());
            record.setWarehouseName(request.getWarehouseName());
            record.setStatus(0);
            record.setReceivedBy(operatorName);
            record.setReceiveTime(LocalDateTime.now());
            receiptRecordMapper.insert(record);

            // 更新明细已收货数量
            item.setReceivedQuantity(newReceived);
            itemMapper.updateById(item);

            // 判断是否全部收货
            boolean allReceived = isAllItemsReceived(order.getId());
            if (allReceived) {
                order.setStatus(OrderStatusEnum.RECEIVED.getCode());
                orderMapper.updateById(order);
            } else if (order.getStatus() == OrderStatusEnum.SHIPPING.getCode()) {
                order.setStatus(OrderStatusEnum.SHIPPING.getCode());
                orderMapper.updateById(order);
            }

            evictCache(order.getId());

            orderLogService.log(order.getId(), OrderActionEnum.RECEIVE.getCode(), operatorId, operatorName,
                    "收货确认，物料：" + item.getMaterialName() + "，数量：" + request.getReceiptQuantity());

            asyncService.sendOrderStatusEvent(buildEvent(order, OrderStatusEnum.SHIPPING,
                    OrderStatusEnum.of(order.getStatus()), operatorId, operatorName, "RECEIVE"));
        });
    }

    // === 私有方法 ===

    private PurchaseOrder getOrderById(Long orderId) {
        PurchaseOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND);
        }
        return order;
    }

    private List<String> getMaterialCategories(Long orderId) {
        List<PurchaseOrderItem> items = itemMapper.selectByOrderId(orderId);
        return items.stream().map(PurchaseOrderItem::getMaterialCode).distinct().toList();
    }

    private boolean isAllItemsReceived(Long orderId) {
        List<PurchaseOrderItem> items = itemMapper.selectByOrderId(orderId);
        return items.stream().allMatch(i -> i.getReceivedQuantity().compareTo(i.getQuantity()) >= 0);
    }

    private void preOccupyInventory(PurchaseOrder order) {
        try {
            List<PurchaseOrderItem> items = itemMapper.selectByOrderId(order.getId());
            for (PurchaseOrderItem item : items) {
                Map<String, Object> req = new HashMap<>();
                req.put("materialId", item.getMaterialId());
                req.put("quantity", item.getQuantity());
                req.put("businessType", "PURCHASE_ORDER");
                req.put("businessId", order.getId());
                req.put("businessNo", order.getOrderNo());
                inventoryFeignClient.preOccupy(req);
            }
        } catch (Exception e) {
            log.error("预占库存失败，订单ID={}: {}", order.getId(), e.getMessage());
            // 预占失败不影响主流程，异步补偿
        }
    }

    private void releaseInventory(PurchaseOrder order) {
        try {
            List<PurchaseOrderItem> items = itemMapper.selectByOrderId(order.getId());
            for (PurchaseOrderItem item : items) {
                Map<String, Object> req = new HashMap<>();
                req.put("materialId", item.getMaterialId());
                req.put("quantity", item.getQuantity());
                req.put("businessType", "PURCHASE_ORDER");
                req.put("businessId", order.getId());
                inventoryFeignClient.release(req);
            }
        } catch (Exception e) {
            log.error("释放库存失败，订单ID={}: {}", order.getId(), e.getMessage());
        }
    }

    private OrderEvent buildEvent(PurchaseOrder order, OrderStatusEnum from, OrderStatusEnum to,
                                  Long operatorId, String operatorName, String eventType) {
        OrderEvent event = new OrderEvent();
        event.setMessageId(java.util.UUID.randomUUID().toString());
        event.setBusinessType("ORDER_STATUS_CHANGE");
        event.setBusinessId(order.getId());
        event.setBusinessNo(order.getOrderNo());
        event.setEventType(eventType);
        event.setFromStatus(from != null ? from.getCode() : null);
        event.setToStatus(to != null ? to.getCode() : null);
        event.setOperatorId(operatorId);
        event.setOperatorName(operatorName);
        event.setOperateTime(System.currentTimeMillis());
        event.setTotalAmount(order.getTotalAmount());
        event.setSupplierId(order.getSupplierId());
        return event;
    }

    private void evictCache(Long id) {
        redisTemplate.delete(CACHE_PREFIX + id);
    }
}
