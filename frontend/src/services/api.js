import axios from "axios";

// Kết nối Product Service (Port 8081)
export const productApi = axios.create({
  baseURL: import.meta.env.VITE_PRODUCT_API_URL || "http://localhost:8081/api",
  timeout: 10000
});

// Kết nối Order Service (Port 8082)
export const orderApi = axios.create({
  baseURL: import.meta.env.VITE_ORDER_API_URL || "http://localhost:8082/api",
  timeout: 10000
});

// Kết nối Inventory Service (Port 8083)
export const inventoryApi = axios.create({
  baseURL: import.meta.env.VITE_INVENTORY_API_URL || "http://localhost:8083/api",
  timeout: 10000
});

// Kết nối Receiving Service (Port 8084)
export const receivingApi = axios.create({
  baseURL: import.meta.env.VITE_RECEIVING_API_URL || "http://localhost:8084/api",
  timeout: 10000
});

// Kết nối Notification Service (Port 8085)
export const notificationApi = axios.create({
  baseURL: import.meta.env.VITE_NOTIFICATION_API_URL || "http://localhost:8085/api",
  timeout: 10000
});

// Kết nối User Service (Port 8086)
export const userApi = axios.create({
  baseURL: import.meta.env.VITE_USER_API_URL || "http://localhost:8086/api",
  timeout: 10000
});
