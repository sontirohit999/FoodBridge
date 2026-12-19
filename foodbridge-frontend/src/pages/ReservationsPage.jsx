import { useMemo, useState } from "react";
import EmptyState from "../components/EmptyState";
import Modal from "../components/Modal";
import StatusBadge from "../components/StatusBadge";
import { CalendarCheckIcon, CheckIcon, TruckIcon, XIcon } from "../components/Icons";
import { useAuth } from "../context/AuthContext";
import { useToast } from "../context/ToastContext";
import useAsync from "../hooks/useAsync";
import { getErrorMessage, pickupApi, reservationApi, userApi } from "../services/api";
import { formatDateTime, localDateTimeInput, toBackendDateTime } from "../utils/format";

export default function ReservationsPage() {
  const { user } = useAuth();
  const toast = useToast();
  const query = useAsync(() => reservationApi.getAll(), []);
  const volunteers = useAsync(
    () => (user?.role === "DONOR" || user?.role === "ADMIN" ? userApi.getVolunteers() : Promise.resolve([])),
    [user?.role]
  );
  const [status, setStatus] = useState("ALL");
  const [pickupFor, setPickupFor] = useState(null);
  const [pickupForm, setPickupForm] = useState({ volunteerId: "", scheduledAt: localDateTimeInput(180) });
  const [busy, setBusy] = useState(false);

  const canModerate = user?.role === "DONOR" || user?.role === "ADMIN";
  const canCancel = user?.role === "RECIPIENT" || user?.role === "ADMIN";

  const rows = useMemo(() => {
    let list = Array.isArray(query.data) ? query.data : [];
    if (status !== "ALL") list = list.filter((item) => item.status === status);
    return list;
  }, [query.data, status]);

  async function act(action, item, label) {
    try {
      await action(item.reservationId);
      toast.success(label);
      query.reload();
    } catch (err) {
      toast.error("Action failed", getErrorMessage(err));
    }
  }

  async function createPickup(e) {
    e.preventDefault();
    setBusy(true);
    try {
      await pickupApi.create({
        reservationId: pickupFor.reservationId,
        volunteerId: pickupForm.volunteerId ? Number(pickupForm.volunteerId) : null,
        scheduledAt: toBackendDateTime(pickupForm.scheduledAt),
      });
      toast.success("Pickup scheduled");
      setPickupFor(null);
    } catch (err) {
      toast.error("Could not schedule pickup", getErrorMessage(err));
    } finally {
      setBusy(false);
    }
  }

  return (
    <>
      <header className="page-header">
        <div>
          <h2 className="page-title">Reservations</h2>
          <p className="page-subtitle">Approve requests, cancel when needed, and schedule collection.</p>
        </div>
      </header>

      <div className="tabs" role="tablist">
        {["ALL", "PENDING", "CONFIRMED", "REJECTED", "CANCELLED"].map((tab) => (
          <button key={tab} className={`tab-btn ${status === tab ? "active" : ""}`} type="button" onClick={() => setStatus(tab)}>
            {tab === "ALL" ? "All" : tab.toLowerCase()}
          </button>
        ))}
      </div>

      {query.loading ? (
        <div className="skeleton-box" />
      ) : query.error ? (
        <div className="banner banner-danger">{query.error}</div>
      ) : rows.length === 0 ? (
        <EmptyState icon={<CalendarCheckIcon />} title="No reservations" message="New food requests will appear here." />
      ) : (
        <div className="table-card">
          <div className="table-wrapper">
            <table className="data-table">
              <caption>Food reservations</caption>
              <thead>
                <tr>
                  <th>Listing</th>
                  <th>Recipient</th>
                  <th>Quantity</th>
                  <th>Pickup slot</th>
                  <th>Status</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {rows.map((item) => (
                  <tr key={item.reservationId}>
                    <th>
                      {item.listingTitle}
                      <span className="cell-sub">#{item.reservationId} · listing {item.listingId}</span>
                    </th>
                    <td data-label="Recipient">{item.recipientOrgName}</td>
                    <td data-label="Quantity">{item.requestedQuantity}</td>
                    <td data-label="Pickup slot">{formatDateTime(item.pickupSlot)}</td>
                    <td data-label="Status"><StatusBadge status={item.status} /></td>
                    <td data-label="Actions">
                      <div className="row-actions">
                        {canModerate && item.status === "PENDING" ? (
                          <>
                            <button className="btn btn-soft btn-sm" type="button" onClick={() => act(reservationApi.approve, item, "Reservation confirmed")}>
                              <CheckIcon size={14} /> Approve
                            </button>
                            <button className="btn btn-danger-soft btn-sm" type="button" onClick={() => act(reservationApi.reject, item, "Reservation rejected")}>
                              <XIcon size={14} /> Reject
                            </button>
                          </>
                        ) : null}
                        {canCancel && (item.status === "PENDING" || item.status === "CONFIRMED") ? (
                          <button className="btn btn-secondary btn-sm" type="button" onClick={() => act(reservationApi.cancel, item, "Reservation cancelled")}>
                            Cancel
                          </button>
                        ) : null}
                        {canModerate && item.status === "CONFIRMED" ? (
                          <button
                            className="btn btn-primary btn-sm"
                            type="button"
                            onClick={() => {
                              setPickupFor(item);
                              setPickupForm({ volunteerId: "", scheduledAt: localDateTimeInput(180) });
                            }}
                          >
                            <TruckIcon size={14} /> Schedule pickup
                          </button>
                        ) : null}
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}

      <Modal
        open={Boolean(pickupFor)}
        onClose={() => setPickupFor(null)}
        title="Schedule pickup"
        footer={
          <>
            <button className="btn btn-secondary" type="button" onClick={() => setPickupFor(null)}>Cancel</button>
            <button className="btn btn-primary" form="pickup-form" disabled={busy}>{busy ? "Scheduling…" : "Create pickup"}</button>
          </>
        }
      >
        <form id="pickup-form" className="form-grid" onSubmit={createPickup}>
          <div className="field span-2">
            <label className="field-label">Volunteer</label>
            <select className="select" value={pickupForm.volunteerId} onChange={(e) => setPickupForm({ ...pickupForm, volunteerId: e.target.value })}>
              <option value="">Assign later</option>
              {(volunteers.data || []).map((v) => (
                <option key={v.userId} value={v.userId}>{v.name} ({v.email})</option>
              ))}
            </select>
            <p className="field-hint">Leave unassigned to create a scheduled pickup without a courier yet.</p>
          </div>
          <div className="field span-2">
            <label className="field-label">Scheduled at</label>
            <input className="input" type="datetime-local" value={pickupForm.scheduledAt} onChange={(e) => setPickupForm({ ...pickupForm, scheduledAt: e.target.value })} required />
          </div>
        </form>
      </Modal>
    </>
  );
}
