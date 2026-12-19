import { Link } from "react-router-dom";
import {
  ArrowRightIcon,
  CalendarCheckIcon,
  PackageIcon,
  PlusIcon,
  TruckIcon,
  UtensilsIcon,
} from "../components/Icons";
import { useAuth } from "../context/AuthContext";
import useAsync from "../hooks/useAsync";
import useMemberships from "../hooks/useMemberships";
import { dashboardApi } from "../services/api";

export default function DonorDashboard() {
  const { user } = useAuth();
  const stats = useAsync(() => dashboardApi.donor(), []);
  const memberships = useMemberships();
  const data = stats.data || {};

  return (
    <>
      <header className="page-header">
        <div>
          <h2 className="page-title">Welcome, {user?.name?.split(" ")[0] || "donor"}</h2>
          <p className="page-subtitle">Publish surplus food and keep reservations moving to pickup.</p>
        </div>
        <div className="page-actions">
          <Link className="btn btn-primary" to="/listings">
            <PlusIcon size={16} /> Add food
          </Link>
        </div>
      </header>

      {memberships.byRole.length === 0 && !memberships.loading ? (
        <div className="banner banner-warning">
          Join or create a donor organization before publishing listings.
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
          <div className="skeleton-box" />
        </div>
      ) : stats.error ? (
        <div className="banner banner-danger">{stats.error}</div>
      ) : (
        <section className="kpi-grid">
          <Kpi icon={<UtensilsIcon />} tone="green" label="Total donations" value={data.totalDonations} hint="Listings from your organizations" />
          <Kpi icon={<PackageIcon />} tone="amber" label="Available now" value={data.availableDonations} hint="Ready for recipients" />
          <Kpi icon={<CalendarCheckIcon />} tone="blue" label="Pending reservations" value={data.pendingReservations} hint={`${data.confirmedReservations || 0} confirmed`} />
          <Kpi icon={<TruckIcon />} tone="green" label="Completed pickups" value={data.completedPickups} hint={`${data.totalPickups || 0} scheduled in total`} />
        </section>
      )}

      <section className="quick-actions-grid">
        <Link className="quick-action-card" to="/listings">
          <UtensilsIcon />
          <h3>Manage donations</h3>
          <p>Create, edit, or retire surplus listings before they expire.</p>
          <span className="quick-action-link">Open listings <ArrowRightIcon size={14} /></span>
        </Link>
        <Link className="quick-action-card" to="/reservations">
          <CalendarCheckIcon />
          <h3>Review reservations</h3>
          <p>Approve or reject incoming requests from recipient organizations.</p>
          <span className="quick-action-link">Review queue <ArrowRightIcon size={14} /></span>
        </Link>
        <Link className="quick-action-card" to="/pickups">
          <TruckIcon />
          <h3>Schedule pickups</h3>
          <p>Assign volunteers to confirmed reservations and track collection.</p>
          <span className="quick-action-link">Open pickups <ArrowRightIcon size={14} /></span>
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
        <div className="kpi-hint">{hint}</div>
      </div>
      <div className={`kpi-icon ${tone}`}>{icon}</div>
    </article>
  );
}
