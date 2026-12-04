package com.example.order_service;

import com.example.order_service.config.RabbitMQConfig;
import com.example.order_service.dto.EmailMessage;
import com.example.order_service.dto.OrderInventoryEvent;
import com.example.order_service.dto.OrderInventoryItemEvent;
import com.example.order_service.messaging.EmailProducer;
import com.example.order_service.messaging.OrderInventoryProducer;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class Lab04RabbitMQTest {

    @Test
    void testRabbitMQConfigBeans() {
        RabbitMQConfig config = new RabbitMQConfig();

        Queue emailQueue = config.emailQueue();
        assertEquals("email.queue", emailQueue.getName());
        assertTrue(emailQueue.isDurable());

        DirectExchange exchange = config.orderExchange();
        assertEquals("order.exchange", exchange.getName());
        assertTrue(exchange.isDurable());

        Queue invQueue = config.inventoryOrderQueue();
        assertEquals("inventory.order.queue", invQueue.getName());
        assertTrue(invQueue.isDurable());

        Binding binding = config.inventoryOrderBinding(invQueue, exchange);
        assertEquals("order.inventory.process", binding.getRoutingKey());
        assertEquals("inventory.order.queue", binding.getDestination());

        MessageConverter converter = config.jsonMessageConverter();
        assertInstanceOf(JacksonJsonMessageConverter.class, converter);
    }

    @Test
    void testEmailProducerSendsJsonDtoToEmailQueue() {
        RabbitTemplate rabbitTemplate = mock(RabbitTemplate.class);
        EmailProducer producer = new EmailProducer(rabbitTemplate);
        EmailMessage msg = new EmailMessage("test@example.com", "Xác nhận", "Đơn hàng thành công");

        producer.sendMessage(msg);

        verify(rabbitTemplate, times(1)).convertAndSend(RabbitMQConfig.QUEUE_NAME, msg);
    }

    @Test
    void testOrderInventoryProducerSendsEventToExchangeWithRoutingKey() {
        RabbitTemplate rabbitTemplate = mock(RabbitTemplate.class);
        OrderInventoryProducer producer = new OrderInventoryProducer(rabbitTemplate);
        OrderInventoryEvent event = new OrderInventoryEvent(
                10,
                "PO-2026-110",
                "NCC Hoàng Gia",
                "INBOUND_ORDER",
                List.of(new OrderInventoryItemEvent(1, "Mouse Logitech G102", 5))
        );

        producer.sendOrderInventoryEvent(event);

        verify(rabbitTemplate, times(1)).convertAndSend(
                RabbitMQConfig.ORDER_EXCHANGE,
                RabbitMQConfig.INVENTORY_ROUTING_KEY,
                event
        );
    }
}
