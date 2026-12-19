import { useMemo, useState } from "react";
import EmptyState from "../components/EmptyState";
import StatusBadge from "../components/StatusBadge";
import { CheckIcon, SendIcon, TruckIcon } from "../components/Icons";
import { useAuth } from "../context/AuthContext";
import { useToast } from "../context/ToastContext";
import useAsync from "../hooks/useAsync";
import { getErrorMessage, pickupApi } from "../services/api";
import { formatDateTime } from "../utils/format";

export default function PickupsPage() {
  const { user } = useAuth();
  const toast = useToast();
  const query = useAsync(() => pickupApi.getAll(), []);
  const [status, setStatus] = useState("ALL");

  const rows = useMemo(() => {
    let list = Array.isArray(query.data) ? query.data : [];
    if (status !== "ALL") list = list.filter((item) => item.status === status);
    return list;
  }, [query.data, status]);

  const canCollect = user?.role === "VOLUNTEER" || user?.role === "DONOR" || user?.role === "ADMIN";

  async function collect(item) {
    try {
      await pickupApi.collect(item.pickupId);
      toast.success("Marked collected");
      query.reload();
    } catch (err) {
      toast.error("Could not mark collected", getErrorMessage(err));
    }
  }

  async function notify(item) {
    try {
      await pickupApi.notifyCollected(item.pickupId);
      toast.success("Collection notices sent");
    } catch (err) {
      toast.error("Could not notify partners", getErrorMessage(err));
    }
  }

  return (
    <>
      <header className="page-header">
        <div>
          <h2 className="page-title">Pickups</h2>
          <p className="page-subtitle">Track assigned collections and close them once food is in transit.</p>
        </div>
      </header>

      <div className="tabs">
        {["ALL", "SCHEDULED", "ASSIGNED", "COLLECTED"].map((tab) => (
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
        <EmptyState icon={<TruckIcon />} title="No pickups" message="Confirmed reservations can be scheduled as pickups by donors." />
      ) : (
        <div className="table-card">
          <div className="table-wrapper">
            <table className="data-table">
              <caption>Pickup activity</caption>
              <thead>
                <tr>
                  <th>Pickup</th>
                  <th>Volunteer</th>
                  <th>Scheduled</th>
                  <th>Collected</th>
                  <th>Status</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {rows.map((item) => (
                  <tr key={item.pickupId}>
                    <th>
                      Pickup #{item.pickupId}
                      <span className="cell-sub">Reservation {item.reservationId}</span>
                    </th>
                    <td data-label="Volunteer">{item.volunteerName || "Unassigned"}</td>
                    <td data-label="Scheduled">{formatDateTime(item.scheduledAt)}</td>
                    <td data-label="Collected">{formatDateTime(item.collectedAt)}</td>
                    <td data-label="Status"><StatusBadge status={item.status} /></td>
                    <td data-label="Actions">
                      <div className="row-actions">
                        {canCollect && item.status !== "COLLECTED" ? (
                          <button className="btn btn-primary btn-sm" type="button" onClick={() => collect(item)}>
                            <CheckIcon size={14} /> Mark collected
                          </button>
                        ) : null}
                        {item.status === "COLLECTED" && (user?.role === "DONOR" || user?.role === "ADMIN" || user?.role === "VOLUNTEER") ? (
                          <button className="btn btn-secondary btn-sm" type="button" onClick={() => notify(item)}>
                            <SendIcon size={14} /> Notify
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
    </>
  );
}
