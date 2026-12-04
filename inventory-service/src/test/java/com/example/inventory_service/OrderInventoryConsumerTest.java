package com.example.inventory_service;

import com.example.inventory_service.dto.InboundStockRequest;
import com.example.inventory_service.dto.OrderInventoryEvent;
import com.example.inventory_service.dto.OrderInventoryItemEvent;
import com.example.inventory_service.messaging.OrderInventoryConsumer;
import com.example.inventory_service.service.InventoryService;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class OrderInventoryConsumerTest {

    @Test
    void testHandleValidOrderInventoryEventUpdatesStock() {
        InventoryService inventoryService = mock(InventoryService.class);
        OrderInventoryConsumer consumer = new OrderInventoryConsumer(inventoryService);

        OrderInventoryEvent validEvent = new OrderInventoryEvent(
                15,
                "PO-2026-115",
                "NCC GearVN",
                "INBOUND_ORDER",
                List.of(
                        new OrderInventoryItemEvent(1, "Mouse Logitech G102", 5),
                        new OrderInventoryItemEvent(2, "Keychron K2 Pro", 3)
                )
        );

        consumer.handleOrderInventoryEvent(validEvent);

        verify(inventoryService, times(1)).addInboundStock(
                new InboundStockRequest(1, 5, "KHO-A-KE-01", "PO-2026-115")
        );
        verify(inventoryService, times(1)).addInboundStock(
                new InboundStockRequest(2, 3, "KHO-A-KE-01", "PO-2026-115")
        );
    }

    @Test
    void testHandleInvalidEventRejectsWithoutRequeue() {
        InventoryService inventoryService = mock(InventoryService.class);
        OrderInventoryConsumer consumer = new OrderInventoryConsumer(inventoryService);

        OrderInventoryEvent invalidOrderId = new OrderInventoryEvent(
                -1, "PO-2026-999", "NCC", "INBOUND_ORDER",
                List.of(new OrderInventoryItemEvent(1, "SP1", 2))
        );
        OrderInventoryEvent emptyItems = new OrderInventoryEvent(
                20, "PO-2026-120", "NCC", "INBOUND_ORDER", List.of()
        );
        OrderInventoryEvent invalidQuantity = new OrderInventoryEvent(
                21, "PO-2026-121", "NCC", "INBOUND_ORDER",
                List.of(new OrderInventoryItemEvent(1, "SP1", 0))
        );

        assertThrows(AmqpRejectAndDontRequeueException.class, () -> consumer.handleOrderInventoryEvent(null));
        assertThrows(AmqpRejectAndDontRequeueException.class, () -> consumer.handleOrderInventoryEvent(invalidOrderId));
        assertThrows(AmqpRejectAndDontRequeueException.class, () -> consumer.handleOrderInventoryEvent(emptyItems));
        assertThrows(AmqpRejectAndDontRequeueException.class, () -> consumer.handleOrderInventoryEvent(invalidQuantity));

        verifyNoInteractions(inventoryService);
    }
}
