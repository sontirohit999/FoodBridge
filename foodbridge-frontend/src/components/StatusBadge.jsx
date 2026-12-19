const TONES = {
  AVAILABLE: "success",
  CONFIRMED: "success",
  COLLECTED: "success",
  VERIFIED: "success",
  ACTIVE: "success",
  APPROVED: "success",
  FEEDBACK_RECORDED: "info",
  WARNING_ISSUED: "warning",
  PENDING: "warning",
  SCHEDULED: "warning",
  ASSIGNED: "info",
  DRAFT: "neutral",
  REJECTED: "danger",
  CANCELLED: "danger",
  EXPIRED: "danger",
  INACTIVE: "danger",
  SUSPENDED: "danger",
  UNSAFE: "danger",
  FLAGGED: "danger",
  DIVERTED: "danger",
  ACCOUNT_DELETED: "danger",
  ACCOUNT_SUSPENDED: "warning",
  LISTING_REMOVED: "danger",
};

export default function StatusBadge({ status }) {
  const key = String(status || "UNKNOWN").toUpperCase();
  const tone = TONES[key] || "neutral";
  return <span className={`badge badge-${tone}`}>{key.replaceAll("_", " ")}</span>;
}
