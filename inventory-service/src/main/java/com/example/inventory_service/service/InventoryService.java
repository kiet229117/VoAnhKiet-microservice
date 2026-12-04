package com.example.inventory_service.service;

import com.example.inventory_service.client.ProductClient;
import com.example.inventory_service.dto.*;
import com.example.inventory_service.entity.Inventory;
import com.example.inventory_service.entity.InventoryTransaction;
import com.example.inventory_service.exception.ResourceNotFoundException;
import com.example.inventory_service.repository.InventoryRepository;
import com.example.inventory_service.repository.InventoryTransactionRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class InventoryService {

    private final ProductClient productClient;
    private final RestClient notificationClient;
    private final InventoryRepository inventoryRepository;
    private final InventoryTransactionRepository transactionRepository;

    public InventoryService(ProductClient productClient,
                            RestClient.Builder builder,
                            @Value("${services.notification.url}") String notificationUrl,
                            InventoryRepository inventoryRepository,
                            InventoryTransactionRepository transactionRepository) {
        this.productClient = productClient;
        this.notificationClient = builder.baseUrl(notificationUrl).build();
        this.inventoryRepository = inventoryRepository;
        this.transactionRepository = transactionRepository;
    }

    @PostConstruct
    public void initSeedData() {
        try {
            if (inventoryRepository.count() == 0) {
                String now = LocalDateTime.now().toString();
                inventoryRepository.save(new Inventory(1, "KHO-A-KE-01", 25, 10, now));
                inventoryRepository.save(new Inventory(2, "KHO-A-KE-02", 8, 10, now));
                inventoryRepository.save(new Inventory(3, "KHO-B-KE-01", 3, 5, now));
                inventoryRepository.save(new Inventory(4, "KHO-B-KE-02", 12, 5, now));
                inventoryRepository.save(new Inventory(5, "KHO-C-KE-01", 4, 6, now));
            }
        } catch (Exception ignored) {
        }
    }

    private InventoryResponse toResponse(Inventory inv) {
        int qty = inv.getQuantity() != null ? inv.getQuantity() : 0;
        int min = inv.getMinStockLevel() != null ? inv.getMinStockLevel() : 0;
        return new InventoryResponse(
                inv.getId(),
                inv.getProductId(),
                inv.getLocation(),
                qty,
                min,
                qty <= min,
                inv.getUpdatedAt()
        );
    }

    public List<InventoryResponse> getAll() {
        return inventoryRepository.findAll().stream().map(this::toResponse).toList();
    }

    public InventoryResponse getById(Integer id) {
        Inventory inv = inventoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tồn kho: " + id));
        return toResponse(inv);
    }

    public InventoryResponse create(InventoryRequest request) {
        Inventory inv = new Inventory(
                request.productId(),
                request.location().trim(),
                request.quantity(),
                request.minStockLevel() != null ? request.minStockLevel() : 5,
                LocalDateTime.now().toString()
        );
        return toResponse(inventoryRepository.save(inv));
    }

    public InventoryResponse update(Integer id, InventoryRequest request) {
        Inventory inv = inventoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tồn kho: " + id));
        inv.setProductId(request.productId());
        inv.setLocation(request.location().trim());
        inv.setQuantity(request.quantity());
        if (request.minStockLevel() != null) {
            inv.setMinStockLevel(request.minStockLevel());
        }
        inv.setUpdatedAt(LocalDateTime.now().toString());
        return toResponse(inventoryRepository.save(inv));
    }

    public void delete(Integer id) {
        if (!inventoryRepository.existsById(id)) {
            throw new ResourceNotFoundException("Không tìm thấy tồn kho: " + id);
        }
        inventoryRepository.deleteById(id);
    }

    public Map<String, Object> getInventoryByProduct(Integer productId) {
        Inventory inv = inventoryRepository.findFirstByProductId(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tồn kho cho sản phẩm: " + productId));

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("inventory", toResponse(inv));
        try {
            ProductResponse productInfo = productClient.getById(productId);
            result.put("product", productInfo);
        } catch (Exception ignored) {
        }
        return result;
    }

    public List<InventoryResponse> getLowStockItems() {
        return inventoryRepository.findAll().stream()
                .filter(inv -> inv.getQuantity() <= inv.getMinStockLevel())
                .map(this::toResponse)
                .toList();
    }

    public List<InventoryTransaction> getTransactions() {
        return transactionRepository.findAll();
    }

    @Transactional
    public Map<String, Object> addInboundStock(InboundStockRequest request) {
        String location = (request.location() != null && !request.location().isBlank())
                ? request.location().trim()
                : "KHO-A-KE-01";
        String referenceId = (request.referenceId() != null && !request.referenceId().isBlank())
                ? request.referenceId().trim()
                : "GRN-MANUAL";

        Optional<Inventory> existingOpt = inventoryRepository.findFirstByProductId(request.productId());
        Inventory targetInventory;
        if (existingOpt.isPresent()) {
            targetInventory = existingOpt.get();
            targetInventory.setQuantity(targetInventory.getQuantity() + request.quantity());
            targetInventory.setLocation(location);
            targetInventory.setUpdatedAt(LocalDateTime.now().toString());
        } else {
            targetInventory = new Inventory(request.productId(), location, request.quantity(), 5, LocalDateTime.now().toString());
        }
        targetInventory = inventoryRepository.save(targetInventory);

        InventoryTransaction tx = transactionRepository.save(new InventoryTransaction(
                request.productId(),
                "INBOUND",
                request.quantity(),
                referenceId,
                location,
                LocalDateTime.now().toString(),
                targetInventory
        ));

        try {
            notificationClient.post()
                    .uri("/api/notifications/send")
                    .body(Map.of(
                            "title", "Cập nhật tồn kho thành công",
                            "content", "Đã cộng +" + request.quantity() + " sản phẩm (ID: " + request.productId() + ") vào " + location + " theo phiếu " + referenceId,
                            "type", "INVENTORY_UPDATED",
                            "referenceId", referenceId,
                            "recipient", "WAREHOUSE_MANAGER"
                    ))
                    .retrieve()
                    .toBodilessEntity();
        } catch (Exception ignored) {
        }

        return Map.of(
                "message", "Đã cộng tồn kho thành công",
                "inventory", toResponse(targetInventory),
                "transaction", tx
        );
    }

    @Transactional
    public Map<String, Object> adjustInventory(AdjustInventoryRequest request) {
        Inventory inv = inventoryRepository.findFirstByProductId(request.productId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tồn kho cho sản phẩm: " + request.productId()));

        String reason = (request.reason() != null && !request.reason().isBlank())
                ? request.reason().trim()
                : "Kiểm kê định kỳ";

        int oldQty = inv.getQuantity();
        int diff = request.actualQuantity() - oldQty;
        inv.setQuantity(request.actualQuantity());
        inv.setUpdatedAt(LocalDateTime.now().toString());
        inv = inventoryRepository.save(inv);

        InventoryTransaction tx = transactionRepository.save(new InventoryTransaction(
                request.productId(),
                "ADJUSTMENT",
                diff,
                reason,
                inv.getLocation(),
                LocalDateTime.now().toString(),
                inv
        ));

        return Map.of(
                "message", "Đã điều chỉnh tồn kho theo kết quả kiểm kê",
                "oldQuantity", oldQty,
                "actualQuantity", request.actualQuantity(),
                "difference", diff,
                "inventory", toResponse(inv),
                "transaction", tx
        );
    }
}
