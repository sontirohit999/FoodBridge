import { Link } from "react-router-dom";
import { ArrowRightIcon, CalendarCheckIcon, PackageIcon, TruckIcon, UtensilsIcon } from "../components/Icons";
import { useAuth } from "../context/AuthContext";
import useAsync from "../hooks/useAsync";
import useMemberships from "../hooks/useMemberships";
import { dashboardApi } from "../services/api";

export default function RecipientDashboard() {
  const { user } = useAuth();
  const stats = useAsync(() => dashboardApi.recipient(), []);
  const memberships = useMemberships();
  const data = stats.data || {};

  return (
    <>
      <header className="page-header">
        <div>
          <h2 className="page-title">Welcome, {user?.name?.split(" ")[0] || "recipient"}</h2>
          <p className="page-subtitle">Find available donations and keep your reservations on track.</p>
        </div>
        <div className="page-actions">
          <Link className="btn btn-primary" to="/listings">Browse food</Link>
        </div>
      </header>

      {memberships.byRole.length === 0 && !memberships.loading ? (
        <div className="banner banner-warning">
          Join a recipient organization to request food.
          <Link to="/organizations" style={{ marginInlineStart: "0.5rem", fontWeight: 700 }}>
            Set up organization
          </Link>
        </div>
      ) : null}

      {stats.loading ? (
        <div className="skeleton-grid">
          <div className="skeleton-box" />
          <div className="skeleton-box" />
          <div className="skeleton-box" />
        </div>
      ) : stats.error ? (
        <div className="banner banner-danger">{stats.error}</div>
      ) : (
        <section className="kpi-grid">
          <Kpi icon={<CalendarCheckIcon />} tone="amber" label="Pending" value={data.pendingReservations} />
          <Kpi icon={<PackageIcon />} tone="blue" label="Confirmed" value={data.confirmedReservations} />
          <Kpi icon={<TruckIcon />} tone="green" label="Completed pickups" value={data.completedPickups} hint={`${data.totalPickups || 0} total pickups`} />
        </section>
      )}

      <section className="quick-actions-grid">
        <Link className="quick-action-card" to="/listings">
          <UtensilsIcon />
          <h3>Available food</h3>
          <p>Reserve listings that match your community’s needs before they expire.</p>
          <span className="quick-action-link">Browse now <ArrowRightIcon size={14} /></span>
        </Link>
        <Link className="quick-action-card" to="/reservations">
          <CalendarCheckIcon />
          <h3>My reservations</h3>
          <p>Track pending, confirmed, and cancelled requests in one place.</p>
          <span className="quick-action-link">View reservations <ArrowRightIcon size={14} /></span>
        </Link>
      </section>
    </>
  );
}

function Kpi({ icon, tone, label, value, hint }) {
  return (
    <article className="kpi-card">
      <div>
        <div className="kpi-label">{label}</div>
        <div className="kpi-value">{value ?? 0}</div>
        {hint ? <div className="kpi-hint">{hint}</div> : null}
      </div>
      <div className={`kpi-icon ${tone}`}>{icon}</div>
    </article>
  );
}
