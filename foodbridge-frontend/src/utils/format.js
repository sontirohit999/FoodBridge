export function formatDateTime(value) {
  if (!value) return "—";
  const date = new Date(value);
  if (Number.isNaN(date.getTime())) return String(value);
  return date.toLocaleString(undefined, {
    month: "short",
    day: "numeric",
    year: "numeric",
    hour: "numeric",
    minute: "2-digit",
  });
}

export function formatDate(value) {
  if (!value) return "—";
  const date = new Date(value);
  if (Number.isNaN(date.getTime())) return String(value);
  return date.toLocaleDateString(undefined, {
    month: "short",
    day: "numeric",
    year: "numeric",
  });
}

/** Converts backend ISO LocalDateTime to datetime-local input value (YYYY-MM-DDTHH:mm) */
export function toDateTimeInputValue(value) {
  if (!value) return "";
  const str = String(value);
  if (/^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}/.test(str)) {
    return str.slice(0, 16);
  }
  const d = new Date(value);
  if (Number.isNaN(d.getTime())) return "";
  const pad = (n) => String(n).padStart(2, "0");
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}T${pad(
    d.getHours()
  )}:${pad(d.getMinutes())}`;
}

/** Returns current local datetime offset by `offsetMinutes` for datetime-local defaults */
export function localDateTimeInput(offsetMinutes = 0) {
  const d = new Date(Date.now() + offsetMinutes * 60000);
  const pad = (n) => String(n).padStart(2, "0");
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}T${pad(
    d.getHours()
  )}:${pad(d.getMinutes())}`;
}

/** Converts datetime-local input value to LocalDateTime ISO string (YYYY-MM-DDTHH:mm:ss) */
export function toBackendDateTime(inputValue) {
  if (!inputValue) return null;
  return inputValue.length === 16 ? `${inputValue}:00` : inputValue;
}

/** Returns human-friendly expiry countdown + urgency level */
export function getExpiryInfo(expiryAt) {
  if (!expiryAt) return { label: "No expiry set", tone: "neutral" };
  const target = new Date(expiryAt).getTime();
  if (Number.isNaN(target)) return { label: "—", tone: "neutral" };
  const diffMs = target - Date.now();
  const diffHours = diffMs / (1000 * 60 * 60);

  if (diffMs <= 0) {
    const agoH = Math.abs(Math.round(diffHours));
    return {
      label: agoH < 1 ? "Expired recently" : `Expired ${agoH}h ago`,
      tone: "danger",
    };
  }
  if (diffHours < 1) {
    const mins = Math.max(1, Math.round(diffMs / 60000));
    return { label: `Expires in ${mins}m`, tone: "danger" };
  }
  if (diffHours <= 6) {
    return { label: `Expires in ${Math.round(diffHours)}h`, tone: "warning" };
  }
  if (diffHours <= 48) {
    return { label: `Expires in ${Math.round(diffHours)}h`, tone: "info" };
  }
  const days = Math.round(diffHours / 24);
  return { label: `Expires in ${days}d`, tone: "success" };
}

export function formatRelativeTime(value) {
  if (!value) return "";
  const time = new Date(value).getTime();
  if (Number.isNaN(time)) return "";
  const diffSec = Math.floor((Date.now() - time) / 1000);
  if (diffSec < 60) return "Just now";
  const diffMin = Math.floor(diffSec / 60);
  if (diffMin < 60) return `${diffMin}m ago`;
  const diffHr = Math.floor(diffMin / 60);
  if (diffHr < 24) return `${diffHr}h ago`;
  const diffDay = Math.floor(diffHr / 24);
  if (diffDay < 7) return `${diffDay}d ago`;
  return formatDate(value);
}

export function getDashboardPath(role) {
  switch ((role || "").toUpperCase()) {
    case "DONOR":
      return "/donor-dashboard";
    case "RECIPIENT":
      return "/recipient-dashboard";
    case "VOLUNTEER":
      return "/volunteer-dashboard";
    case "ADMIN":
      return "/admin-dashboard";
    default:
      return "/login";
  }
}

export function getRoleLabel(role) {
  const map = {
    DONOR: "Donor",
    RECIPIENT: "Recipient",
    VOLUNTEER: "Volunteer",
    ADMIN: "Administrator",
  };
  return map[(role || "").toUpperCase()] || role || "User";
}

export function getInitials(name) {
  if (!name) return "FB";
  const parts = name.trim().split(/\s+/);
  if (parts.length === 1) return parts[0].slice(0, 2).toUpperCase();
  return (parts[0][0] + parts[parts.length - 1][0]).toUpperCase();
}
