import { Link } from "react-router-dom";
import { ArrowRightIcon, CheckCircleIcon, ClockIcon, TruckIcon } from "../components/Icons";
import { useAuth } from "../context/AuthContext";
import useAsync from "../hooks/useAsync";
import { dashboardApi } from "../services/api";

export default function VolunteerDashboard() {
  const { user } = useAuth();
  const stats = useAsync(() => dashboardApi.volunteer(), []);
  const data = stats.data || {};

  return (
    <>
      <header className="page-header">
        <div>
          <h2 className="page-title">Welcome, {user?.name?.split(" ")[0] || "volunteer"}</h2>
          <p className="page-subtitle">Collect confirmed donations and mark pickups as complete.</p>
        </div>
        <div className="page-actions">
          <Link className="btn btn-primary" to="/pickups">Open pickups</Link>
        </div>
      </header>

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
          <Kpi icon={<TruckIcon />} tone="blue" label="Assigned to you" value={data.assignedPickups} />
          <Kpi icon={<ClockIcon />} tone="amber" label="All pickups" value={data.totalPickups} />
          <Kpi icon={<CheckCircleIcon />} tone="green" label="Collected" value={data.completedPickups} />
        </section>
      )}

      <section className="quick-actions-grid">
        <Link className="quick-action-card" to="/pickups">
          <TruckIcon />
          <h3>Assigned pickups</h3>
          <p>See scheduled collections, mark food as collected, and notify partners.</p>
          <span className="quick-action-link">Go to tasks <ArrowRightIcon size={14} /></span>
        </Link>
      </section>
    </>
  );
}

function Kpi({ icon, tone, label, value }) {
  return (
    <article className="kpi-card">
      <div>
        <div className="kpi-label">{label}</div>
        <div className="kpi-value">{value ?? 0}</div>
      </div>
      <div className={`kpi-icon ${tone}`}>{icon}</div>
    </article>
  );
}
