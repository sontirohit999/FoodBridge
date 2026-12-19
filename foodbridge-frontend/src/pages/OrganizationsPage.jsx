import { useMemo, useState } from "react";
import EmptyState from "../components/EmptyState";
import Modal from "../components/Modal";
import StatusBadge from "../components/StatusBadge";
import { BuildingIcon, PlusIcon } from "../components/Icons";
import { useAuth } from "../context/AuthContext";
import { useToast } from "../context/ToastContext";
import useAsync from "../hooks/useAsync";
import useMemberships from "../hooks/useMemberships";
import { getErrorMessage, memberApi, organizationApi } from "../services/api";

const emptyForm = {
  name: "",
  type: "RESTAURANT",
  verificationStatus: "PENDING",
  contact: "",
  serviceArea: "",
  address: "",
};

export default function OrganizationsPage() {
  const { user } = useAuth();
  const toast = useToast();
  const orgs = useAsync(() => organizationApi.getAll(), []);
  const memberships = useMemberships();
  const [open, setOpen] = useState(false);
  const [form, setForm] = useState(emptyForm);
  const [busy, setBusy] = useState(false);
  const [query, setQuery] = useState("");

  const rows = useMemo(() => {
    let list = Array.isArray(orgs.data) ? orgs.data : [];
    if (query.trim()) {
      const q = query.toLowerCase();
      list = list.filter((item) => [item.name, item.type, item.serviceArea, item.address].join(" ").toLowerCase().includes(q));
    }
    return list;
  }, [orgs.data, query]);

  const myOrgIds = new Set(memberships.mine.map((m) => String(m.organizationId)));

  async function createOrg(e) {
    e.preventDefault();
    setBusy(true);
    try {
      const created = await organizationApi.create(form);
      await memberApi.create({
        organizationId: created.organizationId,
        userId: Number(user.userId),
        memberRole: user.role === "ADMIN" ? "DONOR" : user.role,
      });
      toast.success("Organization created", "You were added as a member.");
      setOpen(false);
      setForm(emptyForm);
      orgs.reload();
      memberships.reload();
    } catch (err) {
      toast.error("Could not create organization", getErrorMessage(err));
    } finally {
      setBusy(false);
    }
  }

  async function join(org) {
    try {
      await memberApi.create({
        organizationId: org.organizationId,
        userId: Number(user.userId),
        memberRole: user.role,
      });
      toast.success("Joined organization");
      memberships.reload();
    } catch (err) {
      toast.error("Could not join", getErrorMessage(err));
    }
  }

  return (
    <>
      <header className="page-header">
        <div>
          <h2 className="page-title">Organizations</h2>
          <p className="page-subtitle">Donor kitchens and recipient partners that move surplus food.</p>
        </div>
        <div className="page-actions">
          <button className="btn btn-primary" type="button" onClick={() => setOpen(true)}>
            <PlusIcon size={16} /> New organization
          </button>
        </div>
      </header>

      <div className="toolbar">
        <input className="input" placeholder="Search organizations" value={query} onChange={(e) => setQuery(e.target.value)} />
      </div>

      {orgs.loading ? (
        <div className="skeleton-box" />
      ) : orgs.error ? (
        <div className="banner banner-danger">{orgs.error}</div>
      ) : rows.length === 0 ? (
        <EmptyState icon={<BuildingIcon />} title="No organizations" message="Create your kitchen, pantry, or shelter to start matching food." action={<button className="btn btn-primary" onClick={() => setOpen(true)}>Create organization</button>} />
      ) : (
        <div className="table-card">
          <div className="table-wrapper">
            <table className="data-table">
              <caption>Registered organizations</caption>
              <thead>
                <tr>
                  <th>Name</th>
                  <th>Type</th>
                  <th>Area</th>
                  <th>Contact</th>
                  <th>Status</th>
                  <th></th>
                </tr>
              </thead>
              <tbody>
                {rows.map((item) => (
                  <tr key={item.organizationId}>
                    <th>
                      {item.name}
                      <span className="cell-sub">{item.address || "No address listed"}</span>
                    </th>
                    <td data-label="Type">{item.type}</td>
                    <td data-label="Area">{item.serviceArea || "—"}</td>
                    <td data-label="Contact">{item.contact || "—"}</td>
                    <td data-label="Status"><StatusBadge status={item.verificationStatus} /></td>
                    <td data-label="Membership">
                      {myOrgIds.has(String(item.organizationId)) ? (
                        <span className="badge badge-success">Member</span>
                      ) : user?.role !== "ADMIN" ? (
                        <button className="btn btn-soft btn-sm" type="button" onClick={() => join(item)}>Join</button>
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
        title="Create organization"
        footer={
          <>
            <button className="btn btn-secondary" type="button" onClick={() => setOpen(false)}>Cancel</button>
            <button className="btn btn-primary" form="org-form" disabled={busy}>{busy ? "Saving…" : "Create"}</button>
          </>
        }
      >
        <form id="org-form" className="form-grid" onSubmit={createOrg}>
          <div className="field span-2">
            <label className="field-label">Name</label>
            <input className="input" value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} required />
          </div>
          <div className="field">
            <label className="field-label">Type</label>
            <select className="select" value={form.type} onChange={(e) => setForm({ ...form, type: e.target.value })}>
              <option value="RESTAURANT">Restaurant</option>
              <option value="GROCERY">Grocery</option>
              <option value="CATERER">Caterer</option>
              <option value="FOOD_BANK">Food bank</option>
              <option value="SHELTER">Shelter</option>
              <option value="COMMUNITY_KITCHEN">Community kitchen</option>
              <option value="OTHER">Other</option>
            </select>
          </div>
          <div className="field">
            <label className="field-label">Verification</label>
            <select className="select" value={form.verificationStatus} onChange={(e) => setForm({ ...form, verificationStatus: e.target.value })}>
              <option value="PENDING">Pending</option>
              <option value="VERIFIED">Verified</option>
            </select>
          </div>
          <div className="field">
            <label className="field-label">Contact</label>
            <input className="input" value={form.contact} onChange={(e) => setForm({ ...form, contact: e.target.value })} />
          </div>
          <div className="field">
            <label className="field-label">Service area</label>
            <input className="input" value={form.serviceArea} onChange={(e) => setForm({ ...form, serviceArea: e.target.value })} />
          </div>
          <div className="field span-2">
            <label className="field-label">Address</label>
            <input className="input" value={form.address} onChange={(e) => setForm({ ...form, address: e.target.value })} />
          </div>
        </form>
      </Modal>
    </>
  );
}
