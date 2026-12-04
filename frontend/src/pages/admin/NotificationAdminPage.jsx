import { useEffect, useState } from "react";
import { notificationService } from "../../services/notificationService";

export default function NotificationAdminPage() {
  const [notifications, setNotifications] = useState([]);
  const [message, setMessage] = useState("");
  const [errorMessage, setErrorMessage] = useState("");

  useEffect(() => {
    loadNotifications();
  }, []);

  async function loadNotifications() {
    try {
      const data = await notificationService.getAll();
      setNotifications([...data].reverse());
    } catch (err) {
      setErrorMessage(
        err.response?.data?.message ||
          "Không thể kết nối Notification Service (port 8085)."
      );
    }
  }

  async function handleRead(id) {
    try {
      await notificationService.markRead(id);
      loadNotifications();
    } catch (err) {
      setErrorMessage("Không thể đánh dấu đã đọc.");
    }
  }

  async function handleReadAll() {
    try {
      await notificationService.markAllRead();
      setMessage("Đã đánh dấu đã đọc tất cả thông báo!");
      loadNotifications();
    } catch (err) {
      setErrorMessage("Thao tác thất bại.");
    }
  }

  return (
    <div>
      <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center", marginBottom: "20px" }}>
        <h1 className="page-title" style={{ marginBottom: 0 }}>Thông báo hệ thống (Notification Service)</h1>
        <button type="button" className="btn btn-primary btn-sm" onClick={handleReadAll}>
          Đánh dấu tất cả đã đọc
        </button>
      </div>

      {message && <div className="alert-success">{message}</div>}
      {errorMessage && <div className="alert-error">{errorMessage}</div>}

      <div className="card">
        <table className="data-table">
          <thead>
            <tr>
              <th>ID</th>
              <th>Tiêu đề</th>
              <th>Nội dung</th>
              <th>Loại</th>
              <th>Người nhận</th>
              <th>Trạng thái</th>
              <th>Hành động</th>
            </tr>
          </thead>
          <tbody>
            {notifications.map((n) => (
              <tr key={n.id}>
                <td>{n.id}</td>
                <td><strong>{n.title}</strong></td>
                <td>{n.content}</td>
                <td><span className="badge badge-approved">{n.type}</span></td>
                <td>{n.recipient}</td>
                <td>
                  <span className={n.isRead ? "badge badge-received" : "badge badge-pending"}>
                    {n.isRead ? "ĐÃ ĐỌC" : "CHƯA ĐỌC"}
                  </span>
                </td>
                <td>
                  {!n.isRead && (
                    <button
                      type="button"
                      className="btn btn-outline btn-sm"
                      onClick={() => handleRead(n.id)}
                    >
                      Đã đọc
                    </button>
                  )}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}
