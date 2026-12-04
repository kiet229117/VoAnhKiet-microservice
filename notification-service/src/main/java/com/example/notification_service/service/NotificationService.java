package com.example.notification_service.service;

import com.example.notification_service.dto.NotificationRequest;
import com.example.notification_service.dto.NotificationResponse;
import com.example.notification_service.entity.Notification;
import com.example.notification_service.exception.ResourceNotFoundException;
import com.example.notification_service.repository.NotificationRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    @PostConstruct
    public void initSeedData() {
        try {
            if (notificationRepository.count() == 0) {
                notificationRepository.save(new Notification(
                        "Đơn nhập hàng mới PO-2026-101",
                        "Đơn đặt hàng PO-2026-101 đã được tạo và đang chờ thủ kho tiếp nhận.",
                        "NEW_ORDER",
                        "PO-2026-101",
                        "WAREHOUSE_KEEPER",
                        true,
                        LocalDateTime.now().minusHours(5).toString()
                ));
                notificationRepository.save(new Notification(
                        "Cảnh báo tồn kho thấp",
                        "Sản phẩm Monitor Dell UltraSharp 24 tại KHO-B-KE-01 chỉ còn 3 sản phẩm (Định mức tối thiểu: 5).",
                        "LOW_STOCK_ALERT",
                        "PROD-3",
                        "PURCHASING_STAFF",
                        false,
                        LocalDateTime.now().minusHours(1).toString()
                ));
            }
        } catch (Exception ignored) {
        }
    }

    private NotificationResponse toResponse(Notification n) {
        return new NotificationResponse(
                n.getId(),
                n.getTitle(),
                n.getContent(),
                n.getType(),
                n.getReferenceId(),
                n.getRecipient(),
                n.getIsRead(),
                n.getCreatedAt()
        );
    }

    public List<NotificationResponse> getAll() {
        return notificationRepository.findAll().stream().map(this::toResponse).toList();
    }

    public NotificationResponse getById(Integer id) {
        Notification n = notificationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thông báo: " + id));
        return toResponse(n);
    }

    public NotificationResponse create(NotificationRequest request) {
        Notification notification = new Notification(
                request.title().trim(),
                request.content() != null ? request.content().trim() : "",
                (request.type() != null && !request.type().isBlank()) ? request.type().trim() : "SYSTEM",
                (request.referenceId() != null && !request.referenceId().isBlank()) ? request.referenceId().trim() : "N/A",
                (request.recipient() != null && !request.recipient().isBlank()) ? request.recipient().trim() : "ALL",
                Boolean.TRUE.equals(request.isRead()),
                LocalDateTime.now().toString()
        );
        return toResponse(notificationRepository.save(notification));
    }

    public NotificationResponse update(Integer id, NotificationRequest request) {
        Notification notif = notificationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thông báo: " + id));
        notif.setTitle(request.title().trim());
        if (request.content() != null) notif.setContent(request.content().trim());
        if (request.type() != null && !request.type().isBlank()) notif.setType(request.type().trim());
        if (request.recipient() != null && !request.recipient().isBlank()) notif.setRecipient(request.recipient().trim());
        if (request.isRead() != null) notif.setIsRead(request.isRead());
        return toResponse(notificationRepository.save(notif));
    }

    public void delete(Integer id) {
        if (!notificationRepository.existsById(id)) {
            throw new ResourceNotFoundException("Không tìm thấy thông báo: " + id);
        }
        notificationRepository.deleteById(id);
    }

    public List<NotificationResponse> getUnreadNotifications() {
        return notificationRepository.findByIsReadFalse().stream().map(this::toResponse).toList();
    }

    public List<NotificationResponse> getNotificationsByRecipient(String recipient) {
        return notificationRepository.findAll().stream()
                .filter(n -> recipient.equalsIgnoreCase(n.getRecipient())
                        || "ALL".equalsIgnoreCase(n.getRecipient()))
                .map(this::toResponse)
                .toList();
    }

    public NotificationResponse markAsRead(Integer id) {
        Notification n = notificationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thông báo: " + id));
        n.setIsRead(true);
        return toResponse(notificationRepository.save(n));
    }

    public int markAllAsRead() {
        List<Notification> all = notificationRepository.findAll();
        all.forEach(n -> n.setIsRead(true));
        notificationRepository.saveAll(all);
        return all.size();
    }
}
