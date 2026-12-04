package com.example.order_service.messaging;

import com.example.order_service.config.RabbitMQConfig;
import com.example.order_service.dto.OrderInventoryEvent;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class OrderInventoryProducer {

    private final RabbitTemplate rabbitTemplate;

    public OrderInventoryProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void sendOrderInventoryEvent(OrderInventoryEvent event) {
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.ORDER_EXCHANGE,
                RabbitMQConfig.INVENTORY_ROUTING_KEY,
                event
        );
        System.out.println("[OrderProducer] Đã gửi sự kiện xử lý tồn kho sang RabbitMQ: " + event);
    }
}
