import { useState } from "react";
import EmptyState from "../components/EmptyState";
import Modal from "../components/Modal";
import { PlusIcon, ShieldCheckIcon } from "../components/Icons";
import { useToast } from "../context/ToastContext";
import useAsync from "../hooks/useAsync";
import { getErrorMessage, pickupApi, verificationApi } from "../services/api";
import { formatDateTime } from "../utils/format";

export default function VerificationsPage() {
  const toast = useToast();
  const query = useAsync(() => verificationApi.getAll(), []);
  const pickups = useAsync(() => pickupApi.getAll(), []);
  const [open, setOpen] = useState(false);
  const [busy, setBusy] = useState(false);
  const [form, setForm] = useState({
    pickupId: "",
    donorConfirmedQuantity: "",
    recipientConfirmedQuantity: "",
    proofUrl: "",
    discrepancyNote: "",
  });

  const items = Array.isArray(query.data) ? query.data : [];

  async function create(e) {
    e.preventDefault();
    setBusy(true);
    try {
      await verificationApi.create({
        pickupId: Number(form.pickupId),
        donorConfirmedQuantity: form.donorConfirmedQuantity ? Number(form.donorConfirmedQuantity) : null,
        recipientConfirmedQuantity: form.recipientConfirmedQuantity ? Number(form.recipientConfirmedQuantity) : null,
        proofUrl: form.proofUrl || null,
        discrepancyNote: form.discrepancyNote || null,
      });
      toast.success("Verification recorded");
      setOpen(false);
      query.reload();
    } catch (err) {
      toast.error("Could not save verification", getErrorMessage(err));
    } finally {
      setBusy(false);
    }
  }

  async function verify(item) {
    try {
      await verificationApi.verify(item.verificationId);
      toast.success("Donation verified");
      query.reload();
    } catch (err) {
      toast.error("Verify failed", getErrorMessage(err));
    }
  }

  return (
    <>
      <header className="page-header">
        <div>
          <h2 className="page-title">Donation verification</h2>
          <p className="page-subtitle">Confirm quantities after collection so both sides stay accountable.</p>
        </div>
        <div className="page-actions">
          <button className="btn btn-primary" type="button" onClick={() => setOpen(true)}>
            <PlusIcon size={16} /> New verification
          </button>
        </div>
      </header>

      {query.loading ? (
        <div className="skeleton-box" />
      ) : query.error ? (
        <div className="banner banner-danger">{query.error}</div>
      ) : items.length === 0 ? (
        <EmptyState icon={<ShieldCheckIcon />} title="No verifications yet" message="Record quantities after a pickup is collected." />
      ) : (
        <div className="table-card">
          <div className="table-wrapper">
            <table className="data-table">
              <caption>Verification records</caption>
              <thead>
                <tr>
                  <th>Record</th>
                  <th>Donor qty</th>
                  <th>Recipient qty</th>
                  <th>Verified</th>
                  <th></th>
                </tr>
              </thead>
              <tbody>
                {items.map((item) => (
                  <tr key={item.verificationId}>
                    <th>
                      Verification #{item.verificationId}
                      <span className="cell-sub">Pickup {item.pickupId}{item.discrepancyNote ? ` · ${item.discrepancyNote}` : ""}</span>
                    </th>
                    <td data-label="Donor qty">{item.donorConfirmedQuantity ?? "—"}</td>
                    <td data-label="Recipient qty">{item.recipientConfirmedQuantity ?? "—"}</td>
                    <td data-label="Verified">{item.verifiedAt ? formatDateTime(item.verifiedAt) : "Pending"}</td>
                    <td data-label="Actions">
                      {!item.verifiedAt ? (
                        <button className="btn btn-soft btn-sm" type="button" onClick={() => verify(item)}>Verify</button>
                      ) : (
                        <span className="badge badge-success">Verified</span>
                      )}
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
        title="Record verification"
        footer={
          <>
            <button className="btn btn-secondary" type="button" onClick={() => setOpen(false)}>Cancel</button>
            <button className="btn btn-primary" form="verify-form" disabled={busy}>{busy ? "Saving…" : "Save"}</button>
          </>
        }
      >
        <form id="verify-form" className="form-grid" onSubmit={create}>
          <div className="field span-2">
            <label className="field-label">Pickup</label>
            <select className="select" value={form.pickupId} onChange={(e) => setForm({ ...form, pickupId: e.target.value })} required>
              <option value="">Select pickup</option>
              {(pickups.data || []).map((p) => (
                <option key={p.pickupId} value={p.pickupId}>
                  Pickup #{p.pickupId} · reservation {p.reservationId}
                </option>
              ))}
            </select>
          </div>
          <div className="field">
            <label className="field-label">Donor quantity</label>
            <input className="input" type="number" step="0.01" value={form.donorConfirmedQuantity} onChange={(e) => setForm({ ...form, donorConfirmedQuantity: e.target.value })} />
          </div>
          <div className="field">
            <label className="field-label">Recipient quantity</label>
            <input className="input" type="number" step="0.01" value={form.recipientConfirmedQuantity} onChange={(e) => setForm({ ...form, recipientConfirmedQuantity: e.target.value })} />
          </div>
          <div className="field span-2">
            <label className="field-label">Proof URL</label>
            <input className="input" value={form.proofUrl} onChange={(e) => setForm({ ...form, proofUrl: e.target.value })} />
          </div>
          <div className="field span-2">
            <label className="field-label">Discrepancy note</label>
            <textarea className="textarea" value={form.discrepancyNote} onChange={(e) => setForm({ ...form, discrepancyNote: e.target.value })} />
          </div>
        </form>
      </Modal>
    </>
  );
}
