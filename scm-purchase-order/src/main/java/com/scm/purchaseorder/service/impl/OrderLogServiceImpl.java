package com.scm.purchaseorder.service.impl;

import com.scm.purchaseorder.entity.PurchaseOrderLog;
import com.scm.purchaseorder.mapper.PurchaseOrderLogMapper;
import com.scm.purchaseorder.service.OrderLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderLogServiceImpl implements OrderLogService {

    private final PurchaseOrderLogMapper logMapper;

    @Override
    public void log(Long orderId, String action, Long operatorId, String operatorName, String content) {
        log(orderId, action, operatorId, operatorName, content, null);
    }

    @Override
    public void log(Long orderId, String action, Long operatorId, String operatorName, String content, String detail) {
        PurchaseOrderLog orderLog = new PurchaseOrderLog();
        orderLog.setOrderId(orderId);
        orderLog.setAction(action);
        orderLog.setOperator(operatorName != null ? operatorName : "系统");
        orderLog.setOperatorId(operatorId != null ? operatorId : 0L);
        orderLog.setContent(content);
        orderLog.setDetail(detail);
        orderLog.setCreateTime(LocalDateTime.now());
        logMapper.insert(orderLog);
    }

    @Override
    public List<PurchaseOrderLog> getByOrderId(Long orderId) {
        return logMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<PurchaseOrderLog>()
                        .eq(PurchaseOrderLog::getOrderId, orderId)
                        .orderByDesc(PurchaseOrderLog::getCreateTime)
        );
    }
}
