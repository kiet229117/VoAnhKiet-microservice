package com.example.inventory_service.controller;

import com.example.inventory_service.dto.*;
import com.example.inventory_service.entity.InventoryTransaction;
import com.example.inventory_service.service.InventoryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/inventories")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @GetMapping
    public List<InventoryResponse> getAllInventories() {
        return inventoryService.getAll();
    }

    @GetMapping("/{id}")
    public InventoryResponse getInventoryById(@PathVariable Integer id) {
        return inventoryService.getById(id);
    }

    @PostMapping
    public ResponseEntity<InventoryResponse> createInventory(@Valid @RequestBody InventoryRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(inventoryService.create(request));
    }

    @PutMapping("/{id}")
    public InventoryResponse updateInventory(
            @PathVariable Integer id,
            @Valid @RequestBody InventoryRequest request) {
        return inventoryService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteInventory(@PathVariable Integer id) {
        inventoryService.delete(id);
        return ResponseEntity.ok(Map.of("message", "Đã xóa bản ghi tồn kho ID = " + id));
    }

    @GetMapping("/product/{productId}")
    public Map<String, Object> getInventoryByProduct(@PathVariable Integer productId) {
        return inventoryService.getInventoryByProduct(productId);
    }

    @GetMapping("/low-stock")
    public List<InventoryResponse> getLowStockItems() {
        return inventoryService.getLowStockItems();
    }

    @GetMapping("/transactions")
    public List<InventoryTransaction> getTransactions() {
        return inventoryService.getTransactions();
    }

    @PostMapping("/inbound")
    public Map<String, Object> addInboundStock(@Valid @RequestBody InboundStockRequest request) {
        return inventoryService.addInboundStock(request);
    }

    @PostMapping("/adjust")
    public Map<String, Object> adjustInventory(@Valid @RequestBody AdjustInventoryRequest request) {
        return inventoryService.adjustInventory(request);
    }
}
