package com.example.receiving_service.service;

import com.example.receiving_service.dto.InspectRequest;
import com.example.receiving_service.dto.ReceiptRequest;
import com.example.receiving_service.dto.ReceiptResponse;
import com.example.receiving_service.entity.Receipt;
import com.example.receiving_service.exception.ResourceNotFoundException;
import com.example.receiving_service.repository.ReceiptRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ReceivingService {

    private final RestClient orderClient;
    private final RestClient inventoryClient;
    private final RestClient notificationClient;
    private final RestClient userClient;
    private final ReceiptRepository receiptRepository;

    public ReceivingService(RestClient.Builder builder,
                            @Value("${services.order.url}") String orderUrl,
                            @Value("${services.inventory.url}") String inventoryUrl,
                            @Value("${services.notification.url}") String notificationUrl,
                            @Value("${services.user.url}") String userUrl,
                            ReceiptRepository receiptRepository) {
        this.orderClient = builder.baseUrl(orderUrl).build();
        this.inventoryClient = builder.baseUrl(inventoryUrl).build();
        this.notificationClient = builder.baseUrl(notificationUrl).build();
        this.userClient = builder.baseUrl(userUrl).build();
        this.receiptRepository = receiptRepository;
    }

    @PostConstruct
    public void initSeedData() {
        try {
            if (receiptRepository.count() == 0) {
                receiptRepository.save(new Receipt(
                        "GRN-2026-001", 1, 1, 20, 20, 0,
                        "KHO-A-KE-01", 2, "Thủ kho Nguyễn Văn A",
                        "COMPLETED", LocalDateTime.now().minusDays(1).toString()
                ));
                receiptRepository.save(new Receipt(
                        "GRN-2026-002", 2, 2, 15, 15, 1,
                        "KHO-A-KE-02", 3, "Thủ kho Trần Thị B",
                        "INSPECTING", LocalDateTime.now().toString()
                ));
            }
        } catch (Exception ignored) {
        }
    }

    private ReceiptResponse toResponse(Receipt r) {
        return new ReceiptResponse(
                r.getId(),
                r.getGrnCode(),
                r.getOrderId(),
                r.getProductId(),
                r.getOrderedQty(),
                r.getReceivedQty(),
                r.getRejectedQty(),
                r.getLocation(),
                r.getReceivedByUserId(),
                r.getReceivedBy(),
                r.getStatus(),
                r.getNote(),
                r.getReceivedDate(),
                r.getCompletedAt(),
                r.getCancelledAt()
        );
    }

    public List<ReceiptResponse> getAll() {
        return receiptRepository.findAll().stream().map(this::toResponse).toList();
    }

    public ReceiptResponse getById(Integer id) {
        Receipt r = receiptRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy phiếu nhập kho: " + id));
        return toResponse(r);
    }

    @Transactional
    public ReceiptResponse create(ReceiptRequest request) {
        int receivedByUserId = request.receivedByUserId() != null ? request.receivedByUserId() : 2;
        String receivedBy = (request.receivedBy() != null && !request.receivedBy().isBlank())
                ? request.receivedBy().trim()
                : "Thủ kho";

        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> userInfo = userClient.get()
                    .uri("/api/users/{id}", receivedByUserId)
                    .retrieve()
                    .body(Map.class);
            if (userInfo != null && userInfo.get("fullName") != null) {
                receivedBy = userInfo.get("fullName") + " (" + userInfo.get("role") + ")";
            }
        } catch (Exception ignored) {
        }

        Receipt receipt = new Receipt();
        receipt.setGrnCode(request.grnCode());
        receipt.setOrderId(request.orderId());
        receipt.setProductId(request.productId());
        receipt.setOrderedQty(request.orderedQty());
        receipt.setReceivedQty(request.receivedQty() != null ? request.receivedQty() : request.orderedQty());
        receipt.setRejectedQty(request.rejectedQty() != null ? request.rejectedQty() : 0);
        receipt.setLocation(request.location().trim());
        receipt.setReceivedByUserId(receivedByUserId);
        receipt.setReceivedBy(receivedBy);
        receipt.setStatus("INSPECTING");
        receipt.setReceivedDate(LocalDateTime.now().toString());

        Receipt saved = receiptRepository.save(receipt);
        boolean needsUpdate = false;
        if (saved.getGrnCode() == null || saved.getGrnCode().isBlank()) {
            saved.setGrnCode(String.format("GRN-2026-%03d", saved.getId()));
            needsUpdate = true;
        }
        if (saved.getOrderId() == null) {
            saved.setOrderId(saved.getId());
            needsUpdate = true;
        }
        if (needsUpdate) {
            saved = receiptRepository.save(saved);
        }

        return toResponse(saved);
    }

    public ReceiptResponse update(Integer id, ReceiptRequest request) {
        Receipt receipt = receiptRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy phiếu nhập kho: " + id));
        if ("COMPLETED".equals(receipt.getStatus())) {
            throw new IllegalStateException("Không thể chỉnh sửa phiếu nhập đã hoàn tất (COMPLETED)");
        }

        receipt.setProductId(request.productId());
        receipt.setOrderedQty(request.orderedQty());
        if (request.receivedQty() != null) receipt.setReceivedQty(request.receivedQty());
        if (request.rejectedQty() != null) receipt.setRejectedQty(request.rejectedQty());
        receipt.setLocation(request.location().trim());
        if (request.receivedBy() != null && !request.receivedBy().isBlank()) {
            receipt.setReceivedBy(request.receivedBy().trim());
        }
        return toResponse(receiptRepository.save(receipt));
    }

    public void delete(Integer id) {
        if (!receiptRepository.existsById(id)) {
            throw new ResourceNotFoundException("Không tìm thấy phiếu nhập kho: " + id);
        }
        receiptRepository.deleteById(id);
    }

    public List<ReceiptResponse> getReceiptsByStatus(String status) {
        return receiptRepository.findByStatusIgnoreCase(status).stream().map(this::toResponse).toList();
    }

    public Object getPendingOrdersFromOrderService() {
        return orderClient.get()
                .uri("/api/orders")
                .retrieve()
                .body(Object.class);
    }

    public ReceiptResponse inspectGoods(Integer id, InspectRequest request) {
        Receipt receipt = receiptRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy phiếu nhập kho: " + id));
        if (!"INSPECTING".equals(receipt.getStatus())) {
            throw new IllegalStateException("Chỉ có thể cập nhật kiểm đếm khi phiếu ở trạng thái INSPECTING");
        }

        if (request.receivedQty() != null) receipt.setReceivedQty(request.receivedQty());
        if (request.rejectedQty() != null) receipt.setRejectedQty(request.rejectedQty());
        if (request.location() != null && !request.location().isBlank()) receipt.setLocation(request.location().trim());
        if (request.note() != null) receipt.setNote(request.note().trim());

        return toResponse(receiptRepository.save(receipt));
    }

    @Transactional
    public Map<String, Object> completeReceipt(Integer id) {
        Receipt receipt = receiptRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy phiếu nhập kho: " + id));
        if ("COMPLETED".equals(receipt.getStatus())) {
            throw new IllegalStateException("Phiếu nhập kho này đã được hoàn tất trước đó");
        }

        int orderId = receipt.getOrderId();
        int productId = receipt.getProductId();
        int receivedQty = receipt.getReceivedQty();
        int rejectedQty = receipt.getRejectedQty();
        int acceptedQty = Math.max(0, receivedQty - rejectedQty);
        String location = receipt.getLocation();
        String grnCode = receipt.getGrnCode();

        receipt.setStatus("COMPLETED");
        receipt.setCompletedAt(LocalDateTime.now().toString());
        Receipt savedReceipt = receiptRepository.save(receipt);

        Map<String, Object> response = new HashMap<>();
        response.put("receipt", toResponse(savedReceipt));
        response.put("acceptedQty", acceptedQty);

        if (acceptedQty > 0) {
            try {
                Object inventoryResult = inventoryClient.post()
                        .uri("/api/inventories/inbound")
                        .body(Map.of(
                                "productId", productId,
                                "quantity", acceptedQty,
                                "location", location,
                                "referenceId", grnCode
                        ))
                        .retrieve()
                        .body(Object.class);
                response.put("inventorySync", inventoryResult);
            } catch (Exception e) {
                response.put("inventorySync", "Chưa đồng bộ được sang inventory-service: " + e.getMessage());
            }
        }

        try {
            Object orderResult = orderClient.put()
                    .uri("/api/orders/{id}/receive", orderId)
                    .retrieve()
                    .body(Object.class);
            response.put("orderSync", orderResult);
        } catch (Exception e) {
            response.put("orderSync", "Chưa đồng bộ trạng thái đơn hàng sang order-service: " + e.getMessage());
        }

        try {
            notificationClient.post()
                    .uri("/api/notifications/send")
                    .body(Map.of(
                            "title", "Hoàn tất phiếu nhập kho " + grnCode,
                            "content", "Phiếu nhập " + grnCode + " (Đơn #" + orderId + ") đã kiểm kê xong. Thực nhập: " + acceptedQty + " sản phẩm.",
                            "type", "GRN_COMPLETED",
                            "referenceId", grnCode,
                            "recipient", "PURCHASING_AND_WAREHOUSE"
                    ))
                    .retrieve()
                    .toBodilessEntity();
        } catch (Exception ignored) {
        }

        return response;
    }

    public ReceiptResponse cancelReceipt(Integer id) {
        Receipt receipt = receiptRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy phiếu nhập kho: " + id));
        if ("COMPLETED".equals(receipt.getStatus())) {
            throw new IllegalStateException("Không thể hủy phiếu nhập kho đã hoàn tất");
        }
        receipt.setStatus("CANCELLED");
        receipt.setCancelledAt(LocalDateTime.now().toString());
        return toResponse(receiptRepository.save(receipt));
    }
}
