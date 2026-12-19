import EmptyState from "../components/EmptyState";
import { BellIcon, CheckCheckIcon } from "../components/Icons";
import { useAuth } from "../context/AuthContext";
import { useToast } from "../context/ToastContext";
import useAsync from "../hooks/useAsync";
import { getErrorMessage, notificationApi } from "../services/api";
import { formatRelativeTime } from "../utils/format";

export default function NotificationsPage() {
  const { user } = useAuth();
  const toast = useToast();
  const query = useAsync(
    () => (user?.userId ? notificationApi.getByUser(user.userId) : Promise.resolve([])),
    [user?.userId]
  );
  const items = Array.isArray(query.data) ? query.data : [];

  async function markOne(item) {
    try {
      await notificationApi.markRead(item.notificationId);
      query.reload();
    } catch (err) {
      toast.error("Could not mark as read", getErrorMessage(err));
    }
  }

  async function markAll() {
    try {
      await notificationApi.markAllRead(user.userId);
      toast.success("All notifications marked read");
      query.reload();
    } catch (err) {
      toast.error("Could not update notifications", getErrorMessage(err));
    }
  }

  return (
    <>
      <header className="page-header">
        <div>
          <h2 className="page-title">Notifications</h2>
          <p className="page-subtitle">Reservation, pickup, and verification updates for your account.</p>
        </div>
        <div className="page-actions">
          <button className="btn btn-secondary" type="button" onClick={markAll} disabled={!items.length}>
            <CheckCheckIcon size={16} /> Mark all read
          </button>
        </div>
      </header>

      {query.loading ? (
        <div className="skeleton-box" />
      ) : query.error ? (
        <div className="banner banner-danger">{query.error}</div>
      ) : items.length === 0 ? (
        <EmptyState icon={<BellIcon />} title="You're all caught up" message="New activity will show up here." />
      ) : (
        <div className="notif-list">
          {items.map((item) => (
            <article key={item.notificationId} className={`notif-item ${item.readAt ? "" : "unread"}`}>
              <div className="notif-item-body">
                <div className="notif-item-meta">
                  <span className="badge badge-info">{item.type}</span>
                  <span>{formatRelativeTime(item.createdAt)}</span>
                </div>
                <p className="notif-item-message">{item.message}</p>
              </div>
              {!item.readAt ? (
                <button className="btn btn-secondary btn-sm" type="button" onClick={() => markOne(item)}>
                  Mark read
                </button>
              ) : null}
            </article>
          ))}
        </div>
      )}
    </>
  );
}
