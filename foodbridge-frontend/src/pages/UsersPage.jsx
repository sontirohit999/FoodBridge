import { useMemo, useState } from "react";
import EmptyState from "../components/EmptyState";
import StatusBadge from "../components/StatusBadge";
import { SearchIcon, UsersIcon } from "../components/Icons";
import { useToast } from "../context/ToastContext";
import useAsync from "../hooks/useAsync";
import { getErrorMessage, userApi } from "../services/api";
import { formatDateTime, getRoleLabel } from "../utils/format";

export default function UsersPage() {
  const toast = useToast();
  const query = useAsync(() => userApi.getAll(), []);
  const [search, setSearch] = useState("");
  const [role, setRole] = useState("ALL");

  const rows = useMemo(() => {
    let list = Array.isArray(query.data) ? query.data : [];
    if (role !== "ALL") list = list.filter((u) => u.role === role);
    if (search.trim()) {
      const q = search.toLowerCase();
      list = list.filter((u) => [u.name, u.email, u.role].join(" ").toLowerCase().includes(q));
    }
    return list;
  }, [query.data, search, role]);

  function confirmCopy(user) {
    if (user.role === "VOLUNTEER") {
      return `Delete volunteer ${user.name}? Use this when they divert food or stop it from reaching the destination. This cannot be undone.`;
    }
    if (user.role === "DONOR") {
      return `Delete supplier ${user.name}? Use this when their food quality is unsafe. This cannot be undone.`;
    }
    return `Delete ${user.name}? This cannot be undone.`;
  }

  async function remove(user) {
    if (user.role === "ADMIN") return;
    if (!window.confirm(confirmCopy(user))) return;
    try {
      await userApi.remove(user.userId);
      toast.success("Account deleted");
      query.reload();
    } catch (err) {
      toast.error("Could not delete account", getErrorMessage(err));
    }
  }

  async function setStatus(user, status) {
    const verb = status === "SUSPENDED" ? "Suspend" : "Reactivate";
    if (!window.confirm(`${verb} ${user.name}?`)) return;
    try {
      await userApi.update(user.userId, {
        name: user.name,
        email: user.email,
        role: user.role,
        status,
      });
      toast.success(status === "SUSPENDED" ? "Account suspended" : "Account reactivated");
      query.reload();
    } catch (err) {
      toast.error("Could not update account", getErrorMessage(err));
    }
  }

  return (
    <>
      <header className="page-header">
        <div>
          <h2 className="page-title">Users</h2>
          <p className="page-subtitle">
            Suspend or delete volunteers and food suppliers. Administrator accounts stay protected.
          </p>
        </div>
      </header>
      <div className="toolbar">
        <div className="search-box">
          <SearchIcon className="search-box-icon" size={16} />
          <input className="input" value={search} onChange={(e) => setSearch(e.target.value)} placeholder="Search name or email" />
        </div>
        <select className="select filter-select" value={role} onChange={(e) => setRole(e.target.value)}>
          <option value="ALL">All roles</option>
          <option value="DONOR">Donor</option>
          <option value="RECIPIENT">Recipient</option>
          <option value="VOLUNTEER">Volunteer</option>
          <option value="ADMIN">Admin</option>
        </select>
      </div>
      {query.loading ? (
        <div className="skeleton-box" />
      ) : query.error ? (
        <div className="banner banner-danger">{query.error}</div>
      ) : rows.length === 0 ? (
        <EmptyState icon={<UsersIcon />} title="No users found" />
      ) : (
        <div className="table-card">
          <div className="table-wrapper">
            <table className="data-table">
              <caption>Registered users</caption>
              <thead>
                <tr>
                  <th>Name</th>
                  <th>Email</th>
                  <th>Role</th>
                  <th>Status</th>
                  <th>Joined</th>
                  <th></th>
                </tr>
              </thead>
              <tbody>
                {rows.map((item) => (
                  <tr key={item.userId}>
                    <th>
                      {item.name}
                      <span className="cell-sub">#{item.userId}</span>
                    </th>
                    <td data-label="Email">{item.email}</td>
                    <td data-label="Role">{getRoleLabel(item.role)}</td>
                    <td data-label="Status"><StatusBadge status={item.status || "ACTIVE"} /></td>
                    <td data-label="Joined">{formatDateTime(item.createdAt)}</td>
                    <td data-label="Actions">
                      {item.role === "ADMIN" ? (
                        <span className="cell-sub">Protected</span>
                      ) : (
                        <div className="row-actions">
                          {item.status === "SUSPENDED" ? (
                            <button className="btn btn-soft btn-sm" type="button" onClick={() => setStatus(item, "ACTIVE")}>
                              Reactivate
                            </button>
                          ) : (
                            <button className="btn btn-soft btn-sm" type="button" onClick={() => setStatus(item, "SUSPENDED")}>
                              Suspend
                            </button>
                          )}
                          <button className="btn btn-danger-soft btn-sm" type="button" onClick={() => remove(item)}>
                            Delete
                          </button>
                        </div>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}
    </>
  );
}
