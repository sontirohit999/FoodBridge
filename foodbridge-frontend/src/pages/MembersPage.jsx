import { useMemo, useState } from "react";
import EmptyState from "../components/EmptyState";
import Modal from "../components/Modal";
import { PlusIcon, TrashIcon, UsersIcon } from "../components/Icons";
import { useAuth } from "../context/AuthContext";
import { useToast } from "../context/ToastContext";
import useAsync from "../hooks/useAsync";
import { getErrorMessage, memberApi, organizationApi } from "../services/api";
import { formatDateTime } from "../utils/format";

export default function MembersPage() {
  const { user } = useAuth();
  const toast = useToast();
  const members = useAsync(() => memberApi.getAll(), []);
  const orgs = useAsync(() => organizationApi.getAll(), []);
  const [open, setOpen] = useState(false);
  const [form, setForm] = useState({ organizationId: "", userId: "", memberRole: user?.role || "DONOR" });
  const [busy, setBusy] = useState(false);

  const rows = useMemo(() => {
    const list = Array.isArray(members.data) ? members.data : [];
    if (user?.role === "ADMIN") return list;
    return list.filter((item) => String(item.userId) === String(user?.userId));
  }, [members.data, user]);

  async function addMember(e) {
    e.preventDefault();
    setBusy(true);
    try {
      await memberApi.create({
        organizationId: Number(form.organizationId),
        userId: Number(form.userId || user.userId),
        memberRole: form.memberRole,
      });
      toast.success("Member added");
      setOpen(false);
      members.reload();
    } catch (err) {
      toast.error("Could not add member", getErrorMessage(err));
    } finally {
      setBusy(false);
    }
  }

  async function remove(item) {
    if (!window.confirm(`Remove ${item.userName} from ${item.organizationName}?`)) return;
    try {
      await memberApi.remove(item.organizationId, item.userId);
      toast.success("Member removed");
      members.reload();
    } catch (err) {
      toast.error("Could not remove member", getErrorMessage(err));
    }
  }

  return (
    <>
      <header className="page-header">
        <div>
          <h2 className="page-title">Organization members</h2>
          <p className="page-subtitle">Membership is required before you can donate or reserve food.</p>
        </div>
        <div className="page-actions">
          <button className="btn btn-primary" type="button" onClick={() => setOpen(true)}>
            <PlusIcon size={16} /> Add membership
          </button>
        </div>
      </header>

      {members.loading ? (
        <div className="skeleton-box" />
      ) : members.error ? (
        <div className="banner banner-danger">{members.error}</div>
      ) : rows.length === 0 ? (
        <EmptyState icon={<UsersIcon />} title="No memberships" message="Join an organization from the Organizations page, or add one here." />
      ) : (
        <div className="table-card">
          <div className="table-wrapper">
            <table className="data-table">
              <caption>Memberships</caption>
              <thead>
                <tr>
                  <th>Member</th>
                  <th>Organization</th>
                  <th>Role</th>
                  <th>Joined</th>
                  <th></th>
                </tr>
              </thead>
              <tbody>
                {rows.map((item) => (
                  <tr key={`${item.organizationId}-${item.userId}`}>
                    <th>
                      {item.userName}
                      <span className="cell-sub">User #{item.userId}</span>
                    </th>
                    <td data-label="Organization">{item.organizationName}</td>
                    <td data-label="Role">{item.memberRole}</td>
                    <td data-label="Joined">{formatDateTime(item.joinedAt)}</td>
                    <td data-label="Actions">
                      {(user?.role === "ADMIN" || String(item.userId) === String(user?.userId)) ? (
                        <button className="btn btn-danger-soft btn-sm" type="button" onClick={() => remove(item)}>
                          <TrashIcon size={14} /> Remove
                        </button>
                      ) : null}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}

      <Modal
        open={open}
        onClose={() => setOpen(false)}
        title="Add membership"
        footer={
          <>
            <button className="btn btn-secondary" type="button" onClick={() => setOpen(false)}>Cancel</button>
            <button className="btn btn-primary" form="member-form" disabled={busy}>{busy ? "Saving…" : "Save"}</button>
          </>
        }
      >
        <form id="member-form" className="form-grid" onSubmit={addMember}>
          <div className="field span-2">
            <label className="field-label">Organization</label>
            <select className="select" value={form.organizationId} onChange={(e) => setForm({ ...form, organizationId: e.target.value })} required>
              <option value="">Select organization</option>
              {(orgs.data || []).map((org) => (
                <option key={org.organizationId} value={org.organizationId}>{org.name}</option>
              ))}
            </select>
          </div>
          <div className="field">
            <label className="field-label">User ID</label>
            <input className="input" value={form.userId} placeholder={String(user?.userId || "")} onChange={(e) => setForm({ ...form, userId: e.target.value })} />
            <p className="field-hint">Leave blank to add yourself (#{user?.userId}).</p>
          </div>
          <div className="field">
            <label className="field-label">Member role</label>
            <select className="select" value={form.memberRole} onChange={(e) => setForm({ ...form, memberRole: e.target.value })}>
              <option value="DONOR">DONOR</option>
              <option value="RECIPIENT">RECIPIENT</option>
            </select>
          </div>
        </form>
      </Modal>
    </>
  );
}
