package com.example.inventory_service.messaging;

import com.example.inventory_service.config.RabbitMQConfig;
import com.example.inventory_service.dto.InboundStockRequest;
import com.example.inventory_service.dto.OrderInventoryEvent;
import com.example.inventory_service.dto.OrderInventoryItemEvent;
import com.example.inventory_service.service.InventoryService;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class OrderInventoryConsumer {

    private final InventoryService inventoryService;

    public OrderInventoryConsumer(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @RabbitListener(queues = RabbitMQConfig.INVENTORY_QUEUE)
    public void handleOrderInventoryEvent(OrderInventoryEvent event) {
        System.out.println("[InventoryConsumer] Nhận Message từ RabbitMQ: " + event);
        System.out.println("[InventoryConsumer] Thread: " + Thread.currentThread().getName());

        // 1. Kiểm tra tính hợp lệ của dữ liệu trước khi xử lý nghiệp vụ
        validateEvent(event);

        // 2. Thực hiện cập nhật tồn kho và ghi nhận lịch sử giao dịch vào CSDL
        for (OrderInventoryItemEvent item : event.items()) {
            InboundStockRequest stockRequest = new InboundStockRequest(
                    item.productId(),
                    item.quantity(),
                    "KHO-A-KE-01",
                    event.orderCode()
            );
            inventoryService.addInboundStock(stockRequest);
            System.out.println(
                    "[InventoryConsumer] Đã cập nhật tồn kho cho sản phẩm ID=" + item.productId()
                            + " (+" + item.quantity() + ") từ đơn hàng " + event.orderCode()
            );
        }

        System.out.println("[InventoryConsumer] Hoàn tất xử lý đơn hàng: " + event.orderCode());
    }

    private void validateEvent(OrderInventoryEvent event) {
        if (event == null) {
            rejectInvalid("Message rỗng (null)");
        }
        if (event.orderId() == null || event.orderId() <= 0) {
            rejectInvalid("orderId không hợp lệ: " + event.orderId());
        }
        if (event.orderCode() == null || event.orderCode().isBlank()) {
            rejectInvalid("orderCode không được để trống");
        }
        if (event.items() == null || event.items().isEmpty()) {
            rejectInvalid("Danh sách sản phẩm (items) không được để trống cho đơn " + event.orderCode());
        }
        for (OrderInventoryItemEvent item : event.items()) {
            if (item == null || item.productId() == null || item.productId() <= 0) {
                rejectInvalid("productId không hợp lệ trong đơn " + event.orderCode());
            }
            if (item.quantity() == null || item.quantity() <= 0) {
                rejectInvalid("quantity phải lớn hơn 0 cho sản phẩm ID=" + item.productId()
                        + " trong đơn " + event.orderCode());
            }
        }
    }

    private void rejectInvalid(String reason) {
        System.err.println("[InventoryConsumer] [VALIDATION ERROR] Từ chối Message không hợp lệ: " + reason);
        throw new AmqpRejectAndDontRequeueException("Dữ liệu Message không hợp lệ: " + reason);
    }
}
