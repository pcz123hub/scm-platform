package com.scm.purchaseorder.service.impl;

import com.scm.purchaseorder.config.RabbitMqConfig;
import com.scm.purchaseorder.listener.OrderEvent;
import com.scm.purchaseorder.service.PurchaseOrderAsyncService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class PurchaseOrderAsyncServiceImpl implements PurchaseOrderAsyncService {

    private final RabbitTemplate rabbitTemplate;

    @Async
    @Override
    public void sendOrderStatusEvent(OrderEvent event) {
        try {
            rabbitTemplate.convertAndSend(
                    RabbitMqConfig.ORDER_DIRECT_EXCHANGE,
                    RabbitMqConfig.RK_ORDER_STATUS,
                    event
            );
            log.info("发送订单状态变更消息: orderId={}, event={}", event.getBusinessId(), event.getEventType());
        } catch (Exception e) {
            log.error("发送订单状态变更消息失败: {}", e.getMessage(), e);
        }
    }

    @Async
    @Override
    public void sendFinanceReconciliationEvent(OrderEvent event) {
        try {
            rabbitTemplate.convertAndSend(
                    RabbitMqConfig.NOTIFICATION_TOPIC_EXCHANGE,
                    RabbitMqConfig.RK_FINANCE_RECONCILIATION,
                    event
            );
            log.info("发送对账提醒消息: orderId={}", event.getBusinessId());
        } catch (Exception e) {
            log.error("发送对账提醒消息失败: {}", e.getMessage(), e);
        }
    }

    @Async
    @Override
    public void sendShipmentNotificationEvent(OrderEvent event) {
        try {
            rabbitTemplate.convertAndSend(
                    RabbitMqConfig.ORDER_DIRECT_EXCHANGE,
                    RabbitMqConfig.RK_ORDER_SHIPPED,
                    event
            );
            log.info("发送发货通知消息: orderId={}", event.getBusinessId());
        } catch (Exception e) {
            log.error("发送发货通知消息失败: {}", e.getMessage(), e);
        }
    }
}
