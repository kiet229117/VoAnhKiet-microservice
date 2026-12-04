# Lab 04 – Giao tiếp bất đồng bộ giữa các Microservices với RabbitMQ

Hệ thống Quản lý Kho & Đơn đặt hàng nhập kho (**Inbound Warehouse Microservices**), xây dựng bằng Spring Boot 4.1.2 (Java 21), ReactJS (Vite), MySQL, PostgreSQL và RabbitMQ.

## 1. Danh sách các Microservices & Cổng chạy

| Service | Port | Database | Vai trò |
| :--- | :---: | :--- | :--- |
| `product-service` | `8081` | MySQL (`product_db`) | Quản lý sản phẩm |
| `order-service` | `8082` | PostgreSQL (`order_db`) | Quản lý đơn hàng, **Producer** RabbitMQ & Demo `@Async` |
| `inventory-service` | `8083` | MySQL (`inventory_db`) | Quản lý tồn kho, **Consumer** RabbitMQ |
| `receiving-service` | `8084` | MySQL | Quản lý phiếu nhập kho |
| `notification-service` | `8085` | MySQL | Quản lý thông báo |
| `user-service` | `8086` | MySQL | Quản lý nhân viên & phân quyền |
| `frontend` | `5173` | — | Giao diện ReactJS (Client & Admin) |
| RabbitMQ Server | `5672` / `15672` | — | Message Broker & Management UI (`guest` / `guest`) |

## 2. Thiết kế giao tiếp bất đồng bộ (Câu D)

| Thành phần | Nội dung |
| :--- | :--- |
| **Nghiệp vụ** | Xử lý cập nhật tồn kho bất đồng bộ khi đặt hàng nhập kho mới (`POST /api/orders`). `order-service` gọi đồng bộ `RestClient` sang `product-service` để xác thực sản phẩm & tính tổng tiền, lưu đơn vào PostgreSQL, sau đó đẩy sự kiện qua RabbitMQ để `inventory-service` cập nhật tồn kho vào MySQL. |
| **Producer** | `order-service` (`OrderInventoryProducer`) |
| **Consumer** | `inventory-service` (`OrderInventoryConsumer`) |
| **Exchange** | `order.exchange` (loại `DirectExchange`, durable = `true`) |
| **Queue** | `inventory.order.queue` (durable = `true`) |
| **Binding** | Liên kết `inventory.order.queue` với `order.exchange` thông qua `order.inventory.process` |
| **Routing Key** | `order.inventory.process` |
| **Message DTO** | `OrderInventoryEvent(orderId, orderCode, supplierName, action, items)` dạng JSON (`JacksonJsonMessageConverter`) |
| **Kết quả** | `inventory-service` xác thực dữ liệu, cộng số lượng tồn kho và lưu lịch sử `InventoryTransaction` vào `inventory_db`; từ chối (không requeue vô hạn) nếu dữ liệu không hợp lệ. |

## 3. Hướng dẫn kiểm thử nhanh

### Câu C – Demo gửi/nhận Message JSON (`order-service`)
- **POST** `http://localhost:8082/api/demo/order`
```json
{
  "to": "khachhang@example.com",
  "subject": "Xác nhận đơn hàng",
  "content": "Đơn hàng của bạn đã được tiếp nhận thành công."
}
```

### Câu D – 5 Trường hợp kiểm thử (`order-service` → RabbitMQ → `inventory-service`)
1. **Consumer đang hoạt động:** Gửi `POST http://localhost:8082/api/orders` → kiểm tra log `inventory-service` và gọi `GET http://localhost:8083/api/inventory` thấy số lượng tồn kho đã tăng.
2. **Consumer tạm ngừng hoạt động:** Dừng `inventory-service` (hoặc đặt `spring.rabbitmq.listener.simple.auto-startup=false`), gửi `POST /api/orders` → kiểm tra `http://localhost:15672` thấy message nằm trong `Ready` của `inventory.order.queue`.
3. **Consumer hoạt động trở lại:** Khởi động lại `inventory-service` → các message chờ trong queue tự động được xử lý và cập nhật vào DB.
4. **Gửi nhiều Request đồng thời:** Dùng Postman `Scripts → Post-response` gửi nhiều request `POST /api/orders` và theo dõi `Ready`, `Unacked`, `Total` trên RabbitMQ UI.
5. **Message dữ liệu không hợp lệ:** Publish trực tiếp JSON lỗi (VD: `{"orderId": -1, "orderCode": "", "items": []}`) vào `order.exchange` với routing key `order.inventory.process` trên RabbitMQ UI → `inventory-service` in log `[VALIDATION ERROR]` và từ chối message (`AmqpRejectAndDontRequeueException`).
