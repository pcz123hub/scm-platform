package com.scm.purchaseorder.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMqConfig {

    // === 交换机 ===
    public static final String ORDER_DIRECT_EXCHANGE = "order.direct";
    public static final String NOTIFICATION_TOPIC_EXCHANGE = "notification.topic";

    // === 队列 ===
    public static final String ORDER_STATUS_QUEUE = "order.status.changed";
    public static final String ORDER_APPROVED_QUEUE = "order.approved";
    public static final String ORDER_SHIPPED_QUEUE = "order.shipped";
    public static final String FINANCE_RECONCILIATION_QUEUE = "finance.reconciliation";
    public static final String NOTIFICATION_QUEUE = "notification.order";

    // === RoutingKey ===
    public static final String RK_ORDER_STATUS = "order.status.changed";
    public static final String RK_ORDER_APPROVED = "order.approved";
    public static final String RK_ORDER_SHIPPED = "order.shipped";
    public static final String RK_FINANCE_RECONCILIATION = "finance.reconciliation";

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(jsonMessageConverter());
        return template;
    }

    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(ConnectionFactory connectionFactory) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(jsonMessageConverter());
        factory.setAcknowledgeMode(AcknowledgeMode.MANUAL);
        factory.setPrefetchCount(10);
        return factory;
    }

    // === 声明交换机 ===
    @Bean
    public DirectExchange orderDirectExchange() {
        return new DirectExchange(ORDER_DIRECT_EXCHANGE, true, false);
    }

    @Bean
    public TopicExchange notificationTopicExchange() {
        return new TopicExchange(NOTIFICATION_TOPIC_EXCHANGE, true, false);
    }

    // === 声明队列 ===
    @Bean
    public Queue orderStatusQueue() {
        return QueueBuilder.durable(ORDER_STATUS_QUEUE).build();
    }

    @Bean
    public Queue orderApprovedQueue() {
        return QueueBuilder.durable(ORDER_APPROVED_QUEUE).build();
    }

    @Bean
    public Queue orderShippedQueue() {
        return QueueBuilder.durable(ORDER_SHIPPED_QUEUE).build();
    }

    @Bean
    public Queue financeReconciliationQueue() {
        return QueueBuilder.durable(FINANCE_RECONCILIATION_QUEUE).build();
    }

    @Bean
    public Queue notificationQueue() {
        return QueueBuilder.durable(NOTIFICATION_QUEUE).build();
    }

    // === 绑定 ===
    @Bean
    public Binding orderStatusBinding() {
        return BindingBuilder.bind(orderStatusQueue()).to(orderDirectExchange()).with(RK_ORDER_STATUS);
    }

    @Bean
    public Binding orderApprovedBinding() {
        return BindingBuilder.bind(orderApprovedQueue()).to(orderDirectExchange()).with(RK_ORDER_APPROVED);
    }

    @Bean
    public Binding orderShippedBinding() {
        return BindingBuilder.bind(orderShippedQueue()).to(orderDirectExchange()).with(RK_ORDER_SHIPPED);
    }

    @Bean
    public Binding financeReconciliationBinding() {
        return BindingBuilder.bind(financeReconciliationQueue()).to(notificationTopicExchange()).with(RK_FINANCE_RECONCILIATION);
    }

    @Bean
    public Binding notificationBinding() {
        return BindingBuilder.bind(notificationQueue()).to(orderDirectExchange()).with(RK_ORDER_STATUS);
    }
}
