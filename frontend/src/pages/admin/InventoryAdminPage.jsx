import { useEffect, useState } from "react";
import { inventoryService } from "../../services/inventoryService";

export default function InventoryAdminPage() {
  const [inventories, setInventories] = useState([]);
  const [transactions, setTransactions] = useState([]);
  const [inboundForm, setInboundForm] = useState({
    productId: "",
    quantity: 10,
    location: "KHO-A-KE-01",
    referenceId: "GRN-MANUAL"
  });
  const [fieldErrors, setFieldErrors] = useState({});
  const [message, setMessage] = useState("");
  const [errorMessage, setErrorMessage] = useState("");

  useEffect(() => {
    loadData();
  }, []);

  async function loadData() {
    try {
      const [invs, txs] = await Promise.all([
        inventoryService.getAll(),
        inventoryService.getTransactions()
      ]);
      setInventories(invs);
      setTransactions(txs.slice(-10).reverse());
    } catch (err) {
      setErrorMessage(
        err.response?.data?.message ||
          "Không thể kết nối Inventory Service (port 8083)."
      );
    }
  }

  async function handleInbound(e) {
    e.preventDefault();
    setMessage("");
    setErrorMessage("");
    setFieldErrors({});
    try {
      await inventoryService.inbound({
        productId: Number(inboundForm.productId),
        quantity: Number(inboundForm.quantity),
        location: inboundForm.location,
        referenceId: inboundForm.referenceId
      });
      setMessage("Nhập kho cộng tồn thành công!");
      setInboundForm({ ...inboundForm, productId: "" });
      loadData();
    } catch (err) {
      setErrorMessage(err.response?.data?.message || "Nhập kho thất bại.");
      if (err.response?.data?.errors) setFieldErrors(err.response.data.errors);
    }
  }

  async function handleQuickAdjust(inv) {
    const val = prompt(`Nhập số lượng kiểm kê thực tế cho SP #${inv.productId}:`, inv.quantity);
    if (val === null || val === "") return;
    try {
      await inventoryService.adjust({
        productId: inv.productId,
        actualQuantity: Number(val),
        reason: "Kiểm kê từ giao diện Admin"
      });
      setMessage(`Đã điều chỉnh tồn kho SP #${inv.productId}`);
      loadData();
    } catch (err) {
      setErrorMessage(err.response?.data?.message || "Điều chỉnh thất bại.");
    }
  }

  return (
    <div>
      <h1 className="page-title">Quản lý tồn kho &amp; Kiểm kê (Inventory Service)</h1>
      {message && <div className="alert-success">{message}</div>}
      {errorMessage && <div className="alert-error">{errorMessage}</div>}

      <div className="card">
        <h3 style={{ marginBottom: "14px", color: "var(--navy)" }}>Nhập hàng cộng tồn kho</h3>
        <form onSubmit={handleInbound}>
          <div className="form-grid">
            <div className="form-group">
              <label>Mã sản phẩm (Product ID) *</label>
              <input
                type="number"
                value={inboundForm.productId}
                onChange={(e) => setInboundForm({ ...inboundForm, productId: e.target.value })}
                placeholder="VD: 1"
              />
              {fieldErrors.productId && <div className="error-text">{fieldErrors.productId}</div>}
            </div>
            <div className="form-group">
              <label>Số lượng nhập *</label>
              <input
                type="number"
                value={inboundForm.quantity}
                onChange={(e) => setInboundForm({ ...inboundForm, quantity: e.target.value })}
              />
              {fieldErrors.quantity && <div className="error-text">{fieldErrors.quantity}</div>}
            </div>
            <div className="form-group">
              <label>Vị trí kệ</label>
              <input
                type="text"
                value={inboundForm.location}
                onChange={(e) => setInboundForm({ ...inboundForm, location: e.target.value })}
              />
            </div>
            <div className="form-group">
              <label>Mã phiếu tham chiếu</label>
              <input
                type="text"
                value={inboundForm.referenceId}
                onChange={(e) => setInboundForm({ ...inboundForm, referenceId: e.target.value })}
              />
            </div>
          </div>
          <button type="submit" className="btn btn-primary">Cộng tồn kho</button>
        </form>
      </div>

      <div className="card">
        <h3 style={{ marginBottom: "12px", color: "var(--navy)" }}>Danh sách tồn kho</h3>
        <table className="data-table">
          <thead>
            <tr>
              <th>ID</th>
              <th>Product ID</th>
              <th>Vị trí kệ</th>
              <th>Tồn hiện tại</th>
              <th>Định mức tối thiểu</th>
              <th>Trạng thái</th>
              <th>Hành động</th>
            </tr>
          </thead>
          <tbody>
            {inventories.map((inv) => (
              <tr key={inv.id}>
                <td>{inv.id}</td>
                <td><strong>#{inv.productId}</strong></td>
                <td>{inv.location}</td>
                <td><strong>{inv.quantity}</strong></td>
                <td>{inv.minStockLevel}</td>
                <td>
                  <span className={inv.lowStock ? "badge badge-cancelled" : "badge badge-received"}>
                    {inv.lowStock ? "SẮP HẾT HÀNG" : "ỔN ĐỊNH"}
                  </span>
                </td>
                <td>
                  <button
                    type="button"
                    className="btn btn-outline btn-sm"
                    onClick={() => handleQuickAdjust(inv)}
                  >
                    Kiểm kê
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      <div className="card">
        <h3 style={{ marginBottom: "12px", color: "var(--navy)" }}>Lịch sử giao dịch kho gần nhất</h3>
        <table className="data-table">
          <thead>
            <tr>
              <th>ID</th>
              <th>SP</th>
              <th>Loại</th>
              <th>Biến động</th>
              <th>Vị trí</th>
              <th>Tham chiếu</th>
            </tr>
          </thead>
          <tbody>
            {transactions.map((tx) => (
              <tr key={tx.id}>
                <td>{tx.id}</td>
                <td>#{tx.productId}</td>
                <td><span className="badge badge-approved">{tx.type}</span></td>
                <td><strong>{tx.quantityChange > 0 ? `+${tx.quantityChange}` : tx.quantityChange}</strong></td>
                <td>{tx.location}</td>
                <td>{tx.referenceId}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}
