import { useMemo, useState } from "react";
import EmptyState from "../components/EmptyState";
import Modal from "../components/Modal";
import StatusBadge from "../components/StatusBadge";
import { EditIcon, MapPinIcon, PlusIcon, SearchIcon, TrashIcon, UtensilsIcon } from "../components/Icons";
import { useAuth } from "../context/AuthContext";
import { useToast } from "../context/ToastContext";
import useAsync from "../hooks/useAsync";
import useMemberships from "../hooks/useMemberships";
import { getErrorMessage, listingApi, organizationApi, reservationApi } from "../services/api";
import {
  formatDateTime,
  getExpiryInfo,
  localDateTimeInput,
  toBackendDateTime,
  toDateTimeInputValue,
} from "../utils/format";

const CATEGORIES = ["Prepared", "Produce", "Bakery", "Dairy", "Frozen", "Packaged", "Other"];
const UNITS = ["servings", "kg", "lbs", "trays", "boxes", "items"];

const emptyForm = {
  donorOrgId: "",
  title: "",
  category: "Prepared",
  quantity: "",
  unit: "servings",
  preparedAt: localDateTimeInput(-60),
  expiryAt: localDateTimeInput(24 * 60),
  storageNotes: "",
  allergens: "",
  location: "",
  status: "AVAILABLE",
};

export default function ListingsPage() {
  const { user } = useAuth();
  const toast = useToast();
  const listings = useAsync(() => listingApi.getAll(), []);
  const allOrgs = useAsync(
    () => (user?.role === "ADMIN" ? organizationApi.getAll() : Promise.resolve([])),
    [user?.role]
  );
  const memberships = useMemberships();
  const [query, setQuery] = useState("");
  const [status, setStatus] = useState("ALL");
  const [form, setForm] = useState(emptyForm);
  const [editingId, setEditingId] = useState(null);
  const [open, setOpen] = useState(false);
  const [reserveOpen, setReserveOpen] = useState(false);
  const [selected, setSelected] = useState(null);
  const [reserveForm, setReserveForm] = useState({ recipientOrgId: "", requestedQuantity: "", pickupSlot: localDateTimeInput(180) });
  const [busy, setBusy] = useState(false);

  const donorOrgs = memberships.byRole;
  const orgOptions =
    user?.role === "ADMIN"
      ? (allOrgs.data || []).map((org) => ({
          organizationId: org.organizationId,
          organizationName: org.name,
        }))
      : donorOrgs;
  const canManage = user?.role === "DONOR" || user?.role === "ADMIN";
  const canReserve = user?.role === "RECIPIENT" || user?.role === "ADMIN";

  const rows = useMemo(() => {
    let list = Array.isArray(listings.data) ? listings.data : [];
    if (user?.role === "DONOR") {
      const orgIds = new Set(donorOrgs.map((m) => String(m.organizationId)));
      list = list.filter((item) => orgIds.has(String(item.donorOrgId)));
    }
    if (user?.role === "RECIPIENT") {
      list = list.filter((item) => item.status === "AVAILABLE");
    }
    if (status !== "ALL") list = list.filter((item) => item.status === status);
    if (query.trim()) {
      const q = query.toLowerCase();
      list = list.filter((item) =>
        [item.title, item.category, item.location, item.donorOrgName].join(" ").toLowerCase().includes(q)
      );
    }
    return list;
  }, [listings.data, user?.role, donorOrgs, status, query]);

  function openCreate() {
    setEditingId(null);
    setForm({
      ...emptyForm,
      donorOrgId: donorOrgs[0]?.organizationId || "",
      preparedAt: localDateTimeInput(-60),
      expiryAt: localDateTimeInput(24 * 60),
    });
    setOpen(true);
  }

  function openEdit(item) {
    setEditingId(item.listingId);
    setForm({
      donorOrgId: item.donorOrgId || "",
      title: item.title || "",
      category: item.category || "Prepared",
      quantity: item.quantity ?? "",
      unit: item.unit || "servings",
      preparedAt: toDateTimeInputValue(item.preparedAt),
      expiryAt: toDateTimeInputValue(item.expiryAt),
      storageNotes: item.storageNotes || "",
      allergens: item.allergens || "",
      location: item.location || "",
      status: item.status || "AVAILABLE",
    });
    setOpen(true);
  }

  async function saveListing(e) {
    e.preventDefault();
    setBusy(true);
    const payload = {
      ...form,
      donorOrgId: Number(form.donorOrgId),
      quantity: Number(form.quantity),
      preparedAt: toBackendDateTime(form.preparedAt),
      expiryAt: toBackendDateTime(form.expiryAt),
    };
    try {
      if (editingId) await listingApi.update(editingId, payload);
      else await listingApi.create(payload);
      toast.success(editingId ? "Listing updated" : "Listing published");
      setOpen(false);
      listings.reload();
    } catch (err) {
      toast.error("Could not save listing", getErrorMessage(err));
    } finally {
      setBusy(false);
    }
  }

  async function removeListing(item) {
    if (!window.confirm(`Delete “${item.title}”? This cannot be undone.`)) return;
    try {
      await listingApi.remove(item.listingId);
      toast.success("Listing deleted");
      listings.reload();
    } catch (err) {
      toast.error("Delete failed", getErrorMessage(err));
    }
  }

  function openReserve(item) {
    setSelected(item);
    setReserveForm({
      recipientOrgId: memberships.byRole[0]?.organizationId || "",
      requestedQuantity: item.quantity || "",
      pickupSlot: localDateTimeInput(180),
    });
    setReserveOpen(true);
  }

  async function submitReserve(e) {
    e.preventDefault();
    setBusy(true);
    try {
      await reservationApi.create({
        listingId: selected.listingId,
        recipientOrgId: Number(reserveForm.recipientOrgId),
        requestedQuantity: Number(reserveForm.requestedQuantity),
        pickupSlot: toBackendDateTime(reserveForm.pickupSlot),
      });
      toast.success("Reservation submitted", "The donor will review your request.");
      setReserveOpen(false);
    } catch (err) {
      toast.error("Reservation failed", getErrorMessage(err));
    } finally {
      setBusy(false);
    }
  }

  return (
    <>
      <header className="page-header">
        <div>
          <h2 className="page-title">{user?.role === "RECIPIENT" ? "Available food" : "Food donations"}</h2>
          <p className="page-subtitle">
            {user?.role === "RECIPIENT"
              ? "Reserve surplus food before it expires."
              : "Publish surplus food from your donor organization."}
          </p>
        </div>
        {canManage ? (
          <div className="page-actions">
            <button className="btn btn-primary" type="button" onClick={openCreate}>
              <PlusIcon size={16} /> Add food
            </button>
          </div>
        ) : null}
      </header>

      <div className="toolbar">
        <div className="search-box">
          <SearchIcon className="search-box-icon" size={16} />
          <input className="input" placeholder="Search title, location, or organization" value={query} onChange={(e) => setQuery(e.target.value)} />
        </div>
        {user?.role !== "RECIPIENT" ? (
          <select className="select filter-select" value={status} onChange={(e) => setStatus(e.target.value)}>
            <option value="ALL">All statuses</option>
            <option value="AVAILABLE">Available</option>
            <option value="DRAFT">Draft</option>
            <option value="UNSAFE">Unsafe</option>
          </select>
        ) : null}
      </div>

      {listings.loading ? (
        <div className="skeleton-grid">
          <div className="skeleton-box" />
          <div className="skeleton-box" />
          <div className="skeleton-box" />
        </div>
      ) : listings.error ? (
        <div className="banner banner-danger">{listings.error}</div>
      ) : rows.length === 0 ? (
        <EmptyState
          icon={<UtensilsIcon size={22} />}
          title="No listings yet"
          message={canManage ? "Add surplus food so recipient organizations can reserve it." : "Check back soon for new donations."}
          action={canManage ? <button className="btn btn-primary" onClick={openCreate}>Add food</button> : null}
        />
      ) : (
        <div className="listing-grid">
          {rows.map((item) => {
            const expiry = getExpiryInfo(item.expiryAt);
            return (
              <article className="listing-card" key={item.listingId}>
                <div className="listing-card-top">
                  <div className="listing-card-meta-row">
                    <StatusBadge status={item.status} />
                    <span className={`badge badge-${expiry.tone}`}>{expiry.label}</span>
                  </div>
                  <h3 className="listing-card-title">{item.title}</h3>
                  <p className="listing-card-org">{item.donorOrgName || "Donor organization"}</p>
                  <div className="listing-card-details">
                    <span className="listing-quantity-pill">
                      {item.quantity} {item.unit}
                    </span>
                    {item.category ? <span>{item.category}</span> : null}
                    {item.location ? (
                      <span className="listing-detail-line">
                        <MapPinIcon size={14} /> {item.location}
                      </span>
                    ) : null}
                    <span>Prepared {formatDateTime(item.preparedAt)}</span>
                    {item.allergens ? <span>Allergens: {item.allergens}</span> : null}
                  </div>
                  {item.storageNotes ? <p className="listing-card-notes">{item.storageNotes}</p> : null}
                </div>
                <div className="listing-card-footer">
                  {canReserve && item.status === "AVAILABLE" ? (
                    <button className="btn btn-primary btn-sm" type="button" onClick={() => openReserve(item)}>
                      Reserve
                    </button>
                  ) : <span />}
                  {canManage && (item.status === "AVAILABLE" || item.status === "DRAFT") ? (
                    <div className="row-actions">
                      <button className="btn btn-secondary btn-sm" type="button" onClick={() => openEdit(item)}>
                        <EditIcon size={14} /> Edit
                      </button>
                      <button className="btn btn-danger-soft btn-sm" type="button" onClick={() => removeListing(item)}>
                        <TrashIcon size={14} /> Delete
                      </button>
                    </div>
                  ) : null}
                </div>
              </article>
            );
          })}
        </div>
      )}

      <Modal
        open={open}
        onClose={() => setOpen(false)}
        title={editingId ? "Edit listing" : "Add surplus food"}
        footer={
          <>
            <button className="btn btn-secondary" type="button" onClick={() => setOpen(false)}>Cancel</button>
            <button className="btn btn-primary" form="listing-form" disabled={busy}>{busy ? "Saving…" : "Save listing"}</button>
          </>
        }
      >
        <form id="listing-form" className="form-grid" onSubmit={saveListing}>
          <div className="field span-2">
            <label className="field-label">Donor organization</label>
            <select className="select" value={form.donorOrgId} onChange={(e) => setForm({ ...form, donorOrgId: e.target.value })} required>
              <option value="">Select organization</option>
              {orgOptions.map((m) => (
                <option key={m.organizationId} value={m.organizationId}>
                  {m.organizationName || `Organization ${m.organizationId}`}
                </option>
              ))}
            </select>
          </div>
          <div className="field span-2">
            <label className="field-label">Title</label>
            <input className="input" value={form.title} onChange={(e) => setForm({ ...form, title: e.target.value })} required />
          </div>
          <div className="field">
            <label className="field-label">Category</label>
            <select className="select" value={form.category} onChange={(e) => setForm({ ...form, category: e.target.value })}>
              {CATEGORIES.map((c) => <option key={c}>{c}</option>)}
            </select>
          </div>
          <div className="field">
            <label className="field-label">Status</label>
            <select className="select" value={form.status} onChange={(e) => setForm({ ...form, status: e.target.value })} disabled={Boolean(editingId)}>
              <option value="AVAILABLE">Available</option>
              <option value="DRAFT">Draft</option>
            </select>
          </div>
          <div className="field">
            <label className="field-label">Quantity</label>
            <input className="input" type="number" min="0.01" step="0.01" value={form.quantity} onChange={(e) => setForm({ ...form, quantity: e.target.value })} required />
          </div>
          <div className="field">
            <label className="field-label">Unit</label>
            <select className="select" value={form.unit} onChange={(e) => setForm({ ...form, unit: e.target.value })}>
              {UNITS.map((u) => <option key={u}>{u}</option>)}
            </select>
          </div>
          <div className="field">
            <label className="field-label">Prepared at</label>
            <input className="input" type="datetime-local" value={form.preparedAt} onChange={(e) => setForm({ ...form, preparedAt: e.target.value })} required />
          </div>
          <div className="field">
            <label className="field-label">Expires at</label>
            <input className="input" type="datetime-local" value={form.expiryAt} onChange={(e) => setForm({ ...form, expiryAt: e.target.value })} required />
          </div>
          <div className="field span-2">
            <label className="field-label">Pickup location</label>
            <input className="input" value={form.location} onChange={(e) => setForm({ ...form, location: e.target.value })} />
          </div>
          <div className="field">
            <label className="field-label">Allergens</label>
            <input className="input" value={form.allergens} onChange={(e) => setForm({ ...form, allergens: e.target.value })} placeholder="Nuts, dairy, gluten…" />
          </div>
          <div className="field">
            <label className="field-label">Storage notes</label>
            <input className="input" value={form.storageNotes} onChange={(e) => setForm({ ...form, storageNotes: e.target.value })} />
          </div>
        </form>
      </Modal>

      <Modal
        open={reserveOpen}
        onClose={() => setReserveOpen(false)}
        title={`Reserve ${selected?.title || "food"}`}
        footer={
          <>
            <button className="btn btn-secondary" type="button" onClick={() => setReserveOpen(false)}>Cancel</button>
            <button className="btn btn-primary" form="reserve-form" disabled={busy}>{busy ? "Submitting…" : "Submit reservation"}</button>
          </>
        }
      >
        <form id="reserve-form" className="form-grid" onSubmit={submitReserve}>
          <div className="field span-2">
            <label className="field-label">Recipient organization</label>
            <select className="select" value={reserveForm.recipientOrgId} onChange={(e) => setReserveForm({ ...reserveForm, recipientOrgId: e.target.value })} required>
              <option value="">Select organization</option>
              {memberships.byRole.map((m) => (
                <option key={m.organizationId} value={m.organizationId}>{m.organizationName}</option>
              ))}
            </select>
          </div>
          <div className="field">
            <label className="field-label">Requested quantity</label>
            <input className="input" type="number" min="0.01" step="0.01" value={reserveForm.requestedQuantity} onChange={(e) => setReserveForm({ ...reserveForm, requestedQuantity: e.target.value })} required />
          </div>
          <div className="field">
            <label className="field-label">Preferred pickup</label>
            <input className="input" type="datetime-local" value={reserveForm.pickupSlot} onChange={(e) => setReserveForm({ ...reserveForm, pickupSlot: e.target.value })} required />
          </div>
        </form>
      </Modal>
    </>
  );
}
