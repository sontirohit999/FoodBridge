import { Link } from "react-router-dom";
import {
  AlertTriangleIcon,
  ArrowRightIcon,
  BuildingIcon,
  CalendarCheckIcon,
  TruckIcon,
  UsersIcon,
  UtensilsIcon,
} from "../components/Icons";
import { useAuth } from "../context/AuthContext";
import useAsync from "../hooks/useAsync";
import { dashboardApi } from "../services/api";

export default function AdminDashboard() {
  const { user } = useAuth();
  const stats = useAsync(() => dashboardApi.admin(), []);
  const data = stats.data || {};
  const donationTotal = Number(data.totalDonations) || 1;

  return (
    <>
      <header className="page-header">
        <div>
          <h2 className="page-title">Platform overview</h2>
          <p className="page-subtitle">Monitor users, organizations, and the donation pipeline, {user?.name}.</p>
        </div>
      </header>

      {stats.loading ? (
        <div className="skeleton-grid">
          {Array.from({ length: 6 }).map((_, i) => (
            <div className="skeleton-box" key={i} />
          ))}
        </div>
      ) : stats.error ? (
        <div className="banner banner-danger">{stats.error}</div>
      ) : (
        <>
          <section className="kpi-grid">
            <Kpi icon={<UsersIcon />} tone="blue" label="Users" value={data.totalUsers} />
            <Kpi icon={<BuildingIcon />} tone="amber" label="Organizations" value={data.totalOrganizations} />
            <Kpi icon={<UtensilsIcon />} tone="green" label="Donations" value={data.totalDonations} hint={`${data.availableDonations || 0} available`} />
            <Kpi icon={<CalendarCheckIcon />} tone="amber" label="Reservations" value={data.totalReservations} hint={`${data.pendingReservations || 0} pending`} />
            <Kpi icon={<TruckIcon />} tone="green" label="Pickups" value={data.totalPickups} hint={`${data.completedPickups || 0} collected`} />
          </section>
          <div className="two-col-grid">
            <article className="card">
              <div className="card-header">
                <h3 className="card-title">Pipeline health</h3>
              </div>
              <div className="stat-bars">
                <Bar label="Available listings" value={data.availableDonations} total={donationTotal} tone="green" />
                <Bar label="Pending reservations" value={data.pendingReservations} total={data.totalReservations || 1} tone="amber" />
                <Bar label="Confirmed reservations" value={data.confirmedReservations} total={data.totalReservations || 1} tone="blue" />
                <Bar label="Collected pickups" value={data.completedPickups} total={data.totalPickups || 1} tone="green" />
              </div>
            </article>
            <article className="card">
              <div className="card-header">
                <h3 className="card-title">Admin shortcuts</h3>
              </div>
              <div className="quick-actions-grid">
                <Link className="quick-action-card" to="/users">
                  <UsersIcon />
                  <h3>Users</h3>
                  <p>Review roles and account status.</p>
                  <span className="quick-action-link">Manage <ArrowRightIcon size={14} /></span>
                </Link>
                <Link className="quick-action-card" to="/moderation">
                  <AlertTriangleIcon />
                  <h3>Safety cases</h3>
                  <p>Act on bad, poisoned, or diverted food and record restaurant feedback.</p>
                  <span className="quick-action-link">Review <ArrowRightIcon size={14} /></span>
                </Link>
                <Link className="quick-action-card" to="/organizations">
                  <BuildingIcon />
                  <h3>Organizations</h3>
                  <p>Verify donor and recipient partners.</p>
                  <span className="quick-action-link">Manage <ArrowRightIcon size={14} /></span>
                </Link>
              </div>
            </article>
          </div>
        </>
      )}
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

function Bar({ label, value, total, tone }) {
  const pct = Math.min(100, Math.round(((Number(value) || 0) / Math.max(Number(total) || 1, 1)) * 100));
  return (
    <div className="stat-bar-row">
      <div className="stat-bar-meta">
        <span>{label}</span>
        <span className="tabular">{value ?? 0}</span>
      </div>
      <div className="stat-bar-track">
        <div className={`stat-bar-fill ${tone}`} style={{ inlineSize: `${pct}%` }} />
      </div>
    </div>
  );
}
