const KEYS = ["token", "user", "userId", "role", "email", "name"];

export function readSession() {
  const token = localStorage.getItem("token");
  if (!token) return null;
  return {
    token,
    userId: localStorage.getItem("userId"),
    role: (localStorage.getItem("role") || "").toUpperCase(),
    email: localStorage.getItem("email"),
    name: localStorage.getItem("name"),
  };
}

export function saveSession(data) {
  localStorage.setItem("token", data.token);
  if (data.userId != null) localStorage.setItem("userId", String(data.userId));
  localStorage.setItem("role", data.role || "");
  localStorage.setItem("email", data.email || "");
  localStorage.setItem("name", data.name || "");
  localStorage.setItem("user", JSON.stringify(data));
}

export function clearSession() {
  KEYS.forEach((key) => localStorage.removeItem(key));
}
