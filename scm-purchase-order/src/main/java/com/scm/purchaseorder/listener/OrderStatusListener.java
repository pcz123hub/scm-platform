package com.scm.purchaseorder.listener;

import com.rabbitmq.client.Channel;
import com.scm.purchaseorder.config.RabbitMqConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.Duration;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderStatusListener {

    private final StringRedisTemplate redisTemplate;

    /**
     * 消费审批通过消息 → 预占库存
     */
    @RabbitListener(queues = RabbitMqConfig.ORDER_APPROVED_QUEUE)
    public void onOrderApproved(OrderEvent event, Message message, Channel channel) throws IOException {
        try {
            if (!checkIdempotent(event.getMessageId())) {
                channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
                return;
            }
            log.info("收到审批通过消息: orderId={}", event.getBusinessId());
            // 库存预占由 FlowService 同步完成，此处可作为补偿机制
            channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
        } catch (Exception e) {
            log.error("处理审批通过消息失败: {}", e.getMessage(), e);
            channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, true);
        }
    }

    /**
     * 消费发货通知 → 通知仓储
     */
    @RabbitListener(queues = RabbitMqConfig.ORDER_SHIPPED_QUEUE)
    public void onOrderShipped(OrderEvent event, Message message, Channel channel) throws IOException {
        try {
            if (!checkIdempotent(event.getMessageId())) {
                channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
                return;
            }
            log.info("收到发货通知: orderId={}, 通知仓储部门准备收货", event.getBusinessId());
            // 仓储部门实时接收发货通知的业务逻辑
            channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
        } catch (Exception e) {
            log.error("处理发货通知失败: {}", e.getMessage(), e);
            channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, true);
        }
    }

    /**
     * 消费订单状态变更 → 通用通知
     */
    @RabbitListener(queues = RabbitMqConfig.NOTIFICATION_QUEUE)
    public void onOrderStatusChanged(OrderEvent event, Message message, Channel channel) throws IOException {
        try {
            if (!checkIdempotent(event.getMessageId())) {
                channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
                return;
            }
            log.info("订单状态变更通知: orderNo={}, {} → {}",
                    event.getBusinessNo(), event.getFromStatus(), event.getToStatus());
            // 通知服务发送站内信/邮件
            channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
        } catch (Exception e) {
            log.error("处理状态变更通知失败: {}", e.getMessage(), e);
            channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, true);
        }
    }

    private boolean checkIdempotent(String messageId) {
        String key = "order:msg:" + messageId;
        Boolean success = redisTemplate.opsForValue().setIfAbsent(key, "1", Duration.ofHours(24));
        return Boolean.TRUE.equals(success);
    }
}
