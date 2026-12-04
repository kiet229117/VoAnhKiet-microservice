import { useEffect, useState } from "react";
import { userService } from "../../services/userService";

export default function UserAdminPage() {
  const [users, setUsers] = useState([]);
  const [form, setForm] = useState({
    username: "",
    fullName: "",
    role: "WAREHOUSE_KEEPER",
    email: "",
    warehouse: "KHO-A"
  });
  const [fieldErrors, setFieldErrors] = useState({});
  const [message, setMessage] = useState("");
  const [errorMessage, setErrorMessage] = useState("");

  useEffect(() => {
    loadUsers();
  }, []);

  async function loadUsers() {
    try {
      setUsers(await userService.getAll());
    } catch (err) {
      setErrorMessage(
        err.response?.data?.message ||
          "Không thể kết nối User Service (port 8086)."
      );
    }
  }

  async function handleCreate(e) {
    e.preventDefault();
    setMessage("");
    setErrorMessage("");
    setFieldErrors({});
    try {
      await userService.create(form);
      setMessage("Thêm nhân viên thành công!");
      setForm({ username: "", fullName: "", role: "WAREHOUSE_KEEPER", email: "", warehouse: "KHO-A" });
      loadUsers();
    } catch (err) {
      setErrorMessage(err.response?.data?.message || "Thêm nhân viên thất bại.");
      if (err.response?.data?.errors) setFieldErrors(err.response.data.errors);
    }
  }

  async function handleToggleStatus(u) {
    const nextStatus = u.status === "ACTIVE" ? "INACTIVE" : "ACTIVE";
    try {
      await userService.updateStatus(u.id, nextStatus);
      setMessage(`Đã chuyển ${u.username} sang ${nextStatus}`);
      loadUsers();
    } catch (err) {
      setErrorMessage(err.response?.data?.message || "Đổi trạng thái thất bại.");
    }
  }

  return (
    <div>
      <h1 className="page-title">Quản lý nhân sự kho (User Service)</h1>
      {message && <div className="alert-success">{message}</div>}
      {errorMessage && <div className="alert-error">{errorMessage}</div>}

      <div className="card">
        <h3 style={{ marginBottom: "14px", color: "var(--navy)" }}>Thêm nhân viên kho</h3>
        <form onSubmit={handleCreate}>
          <div className="form-grid">
            <div className="form-group">
              <label>Username *</label>
              <input
                type="text"
                value={form.username}
                onChange={(e) => setForm({ ...form, username: e.target.value })}
              />
              {fieldErrors.username && <div className="error-text">{fieldErrors.username}</div>}
            </div>
            <div className="form-group">
              <label>Họ tên *</label>
              <input
                type="text"
                value={form.fullName}
                onChange={(e) => setForm({ ...form, fullName: e.target.value })}
              />
              {fieldErrors.fullName && <div className="error-text">{fieldErrors.fullName}</div>}
            </div>
            <div className="form-group">
              <label>Vai trò *</label>
              <select
                value={form.role}
                onChange={(e) => setForm({ ...form, role: e.target.value })}
              >
                <option value="WAREHOUSE_MANAGER">WAREHOUSE_MANAGER</option>
                <option value="WAREHOUSE_KEEPER">WAREHOUSE_KEEPER</option>
                <option value="PURCHASING_STAFF">PURCHASING_STAFF</option>
              </select>
            </div>
            <div className="form-group">
              <label>Email</label>
              <input
                type="email"
                value={form.email}
                onChange={(e) => setForm({ ...form, email: e.target.value })}
              />
              {fieldErrors.email && <div className="error-text">{fieldErrors.email}</div>}
            </div>
            <div className="form-group">
              <label>Kho phụ trách</label>
              <input
                type="text"
                value={form.warehouse}
                onChange={(e) => setForm({ ...form, warehouse: e.target.value })}
              />
            </div>
          </div>
          <button type="submit" className="btn btn-primary">Thêm nhân viên</button>
        </form>
      </div>

      <div className="card">
        <table className="data-table">
          <thead>
            <tr>
              <th>ID</th>
              <th>Username</th>
              <th>Họ tên</th>
              <th>Vai trò</th>
              <th>Email</th>
              <th>Kho</th>
              <th>Trạng thái</th>
              <th>Hành động</th>
            </tr>
          </thead>
          <tbody>
            {users.map((u) => (
              <tr key={u.id}>
                <td>{u.id}</td>
                <td><code>{u.username}</code></td>
                <td><strong>{u.fullName}</strong></td>
                <td><span className="badge badge-approved">{u.role}</span></td>
                <td>{u.email}</td>
                <td>{u.warehouse}</td>
                <td>
                  <span className={u.status === "ACTIVE" ? "badge badge-received" : "badge badge-cancelled"}>
                    {u.status}
                  </span>
                </td>
                <td>
                  <button
                    type="button"
                    className="btn btn-outline btn-sm"
                    onClick={() => handleToggleStatus(u)}
                  >
                    {u.status === "ACTIVE" ? "Khóa" : "Mở khóa"}
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}
