import { useEffect, useState } from "react";
import { receivingService } from "../../services/receivingService";

export default function ReceivingAdminPage() {
  const [receipts, setReceipts] = useState([]);
  const [form, setForm] = useState({
    orderId: "",
    productId: "",
    orderedQty: 10,
    receivedQty: 10,
    rejectedQty: 0,
    location: "KHO-A-KE-01",
    receivedByUserId: 2
  });
  const [fieldErrors, setFieldErrors] = useState({});
  const [message, setMessage] = useState("");
  const [errorMessage, setErrorMessage] = useState("");

  useEffect(() => {
    loadData();
  }, []);

  async function loadData() {
    try {
      setReceipts(await receivingService.getAll());
    } catch (err) {
      setErrorMessage(
        err.response?.data?.message ||
          "Không thể kết nối Receiving Service (port 8084)."
      );
    }
  }

  async function handleCreate(e) {
    e.preventDefault();
    setMessage("");
    setErrorMessage("");
    setFieldErrors({});
    try {
      await receivingService.create({
        orderId: form.orderId ? Number(form.orderId) : null,
        productId: Number(form.productId),
        orderedQty: Number(form.orderedQty),
        receivedQty: Number(form.receivedQty),
        rejectedQty: Number(form.rejectedQty),
        location: form.location,
        receivedByUserId: Number(form.receivedByUserId)
      });
      setMessage("Tạo phiếu nhập kho (GRN) thành công!");
      loadData();
    } catch (err) {
      setErrorMessage(err.response?.data?.message || "Tạo phiếu thất bại.");
      if (err.response?.data?.errors) setFieldErrors(err.response.data.errors);
    }
  }

  async function handleComplete(id) {
    setMessage("");
    setErrorMessage("");
    try {
      await receivingService.complete(id);
      setMessage("Đã hoàn tất phiếu nhập kho & đồng bộ tồn kho + đơn hàng!");
      loadData();
    } catch (err) {
      setErrorMessage(err.response?.data?.message || "Không thể hoàn tất phiếu.");
    }
  }

  async function handleCancel(id) {
    try {
      await receivingService.cancel(id);
      setMessage("Đã hủy phiếu nhập kho.");
      loadData();
    } catch (err) {
      setErrorMessage(err.response?.data?.message || "Không thể hủy phiếu.");
    }
  }

  return (
    <div>
      <h1 className="page-title">Quản lý phiếu nhập kho GRN (Receiving Service)</h1>
      {message && <div className="alert-success">{message}</div>}
      {errorMessage && <div className="alert-error">{errorMessage}</div>}

      <div className="card">
        <h3 style={{ marginBottom: "14px", color: "var(--navy)" }}>Lập phiếu nhập kho mới</h3>
        <form onSubmit={handleCreate}>
          <div className="form-grid">
            <div className="form-group">
              <label>Order ID (PO)</label>
              <input
                type="number"
                value={form.orderId}
                onChange={(e) => setForm({ ...form, orderId: e.target.value })}
                placeholder="VD: 1"
              />
            </div>
            <div className="form-group">
              <label>Product ID *</label>
              <input
                type="number"
                value={form.productId}
                onChange={(e) => setForm({ ...form, productId: e.target.value })}
                placeholder="VD: 1"
              />
              {fieldErrors.productId && <div className="error-text">{fieldErrors.productId}</div>}
            </div>
            <div className="form-group">
              <label>SL đặt *</label>
              <input
                type="number"
                value={form.orderedQty}
                onChange={(e) => setForm({ ...form, orderedQty: e.target.value })}
              />
            </div>
            <div className="form-group">
              <label>SL thực nhận</label>
              <input
                type="number"
                value={form.receivedQty}
                onChange={(e) => setForm({ ...form, receivedQty: e.target.value })}
              />
            </div>
            <div className="form-group">
              <label>SL lỗi</label>
              <input
                type="number"
                value={form.rejectedQty}
                onChange={(e) => setForm({ ...form, rejectedQty: e.target.value })}
              />
            </div>
            <div className="form-group">
              <label>Vị trí lên kệ *</label>
              <input
                type="text"
                value={form.location}
                onChange={(e) => setForm({ ...form, location: e.target.value })}
              />
            </div>
          </div>
          <button type="submit" className="btn btn-primary">Lập phiếu GRN</button>
        </form>
      </div>

      <div className="card" style={{ overflowX: "auto" }}>
        <table className="data-table">
          <thead>
            <tr>
              <th>Mã GRN</th>
              <th>Đơn PO</th>
              <th>SP</th>
              <th>Nhận / Lỗi</th>
              <th>Vị trí</th>
              <th>Thủ kho</th>
              <th>Trạng thái</th>
              <th>Hành động</th>
            </tr>
          </thead>
          <tbody>
            {receipts.map((r) => (
              <tr key={r.id}>
                <td><strong>{r.grnCode}</strong></td>
                <td>#{r.orderId}</td>
                <td>#{r.productId}</td>
                <td>{r.receivedQty} / {r.rejectedQty}</td>
                <td>{r.location}</td>
                <td>{r.receivedBy}</td>
                <td>
                  <span className={`badge ${r.status === "COMPLETED" ? "badge-received" : r.status === "CANCELLED" ? "badge-cancelled" : "badge-pending"}`}>
                    {r.status}
                  </span>
                </td>
                <td>
                  <div style={{ display: "flex", gap: "6px" }}>
                    {r.status === "INSPECTING" && (
                      <>
                        <button
                          type="button"
                          className="btn btn-success btn-sm"
                          onClick={() => handleComplete(r.id)}
                        >
                          Hoàn tất
                        </button>
                        <button
                          type="button"
                          className="btn btn-outline btn-sm"
                          onClick={() => handleCancel(r.id)}
                        >
                          Hủy
                        </button>
                      </>
                    )}
                  </div>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}
