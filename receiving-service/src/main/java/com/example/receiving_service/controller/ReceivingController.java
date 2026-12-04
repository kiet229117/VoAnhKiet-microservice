package com.example.receiving_service.controller;

import com.example.receiving_service.dto.InspectRequest;
import com.example.receiving_service.dto.ReceiptRequest;
import com.example.receiving_service.dto.ReceiptResponse;
import com.example.receiving_service.service.ReceivingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/receipts")
public class ReceivingController {

    private final ReceivingService receivingService;

    public ReceivingController(ReceivingService receivingService) {
        this.receivingService = receivingService;
    }

    @GetMapping
    public List<ReceiptResponse> getAllReceipts() {
        return receivingService.getAll();
    }

    @GetMapping("/{id}")
    public ReceiptResponse getReceiptById(@PathVariable Integer id) {
        return receivingService.getById(id);
    }

    @PostMapping
    public ResponseEntity<ReceiptResponse> createReceipt(@Valid @RequestBody ReceiptRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(receivingService.create(request));
    }

    @PutMapping("/{id}")
    public ReceiptResponse updateReceipt(
            @PathVariable Integer id,
            @Valid @RequestBody ReceiptRequest request) {
        return receivingService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteReceipt(@PathVariable Integer id) {
        receivingService.delete(id);
        return ResponseEntity.ok(Map.of("message", "Đã xóa phiếu nhập kho ID = " + id));
    }

    @GetMapping("/status/{status}")
    public List<ReceiptResponse> getReceiptsByStatus(@PathVariable String status) {
        return receivingService.getReceiptsByStatus(status);
    }

    @GetMapping("/orders")
    public Object getPendingOrdersFromOrderService() {
        return receivingService.getPendingOrdersFromOrderService();
    }

    @PutMapping("/{id}/inspect")
    public ReceiptResponse inspectGoods(
            @PathVariable Integer id,
            @Valid @RequestBody InspectRequest request) {
        return receivingService.inspectGoods(id, request);
    }

    @PutMapping("/{id}/complete")
    public Map<String, Object> completeReceipt(@PathVariable Integer id) {
        return receivingService.completeReceipt(id);
    }

    @PutMapping("/{id}/cancel")
    public ReceiptResponse cancelReceipt(@PathVariable Integer id) {
        return receivingService.cancelReceipt(id);
    }
}
