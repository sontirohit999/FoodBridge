import axios from "axios";

const API_BASE_URL =
  import.meta.env.VITE_API_BASE_URL || "http://localhost:8080/api";

const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    "Content-Type": "application/json",
  },
});

api.interceptors.request.use((config) => {
  const token = localStorage.getItem("token");
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

api.interceptors.response.use(
  (response) => response,
  (error) => {
    const status = error.response?.status;
    const requestUrl = error.config?.url || "";
    const isAuthRequest =
      requestUrl.includes("/auth/login") ||
      requestUrl.includes("/auth/register");

    if (status === 401 && !isAuthRequest) {
      localStorage.removeItem("token");
      localStorage.removeItem("user");
      localStorage.removeItem("userId");
      localStorage.removeItem("role");
      localStorage.removeItem("email");
      localStorage.removeItem("name");
      if (window.location.pathname !== "/" && window.location.pathname !== "/login") {
        window.location.href = "/login?expired=1";
      }
    }

    return Promise.reject(error);
  }
);

export function getErrorMessage(err, fallback = "Something went wrong. Please try again.") {
  if (!err) return fallback;
  if (!err.response) {
    return "Cannot reach the FoodBridge server at localhost:8080. Please ensure the Spring Boot backend is running.";
  }
  const data = err.response.data;
  if (typeof data === "string" && data.trim()) {
    return data;
  }
  return data?.error || data?.message || err.message || fallback;
}

// ---------- Auth ----------
export const authApi = {
  login: (payload) => api.post("/auth/login", payload).then((r) => r.data),
  register: (payload) => api.post("/auth/register", payload).then((r) => r.data),
};

// ---------- Dashboards ----------
export const dashboardApi = {
  donor: () => api.get("/dashboard/donor").then((r) => r.data),
  recipient: () => api.get("/dashboard/recipient").then((r) => r.data),
  volunteer: () => api.get("/dashboard/volunteer").then((r) => r.data),
  admin: () => api.get("/dashboard/admin").then((r) => r.data),
};

// ---------- Food Listings ----------
export const listingApi = {
  getAll: () => api.get("/listings").then((r) => r.data),
  getById: (id) => api.get(`/listings/${id}`).then((r) => r.data),
  create: (payload) => api.post("/listings", payload).then((r) => r.data),
  update: (id, payload) => api.put(`/listings/${id}`, payload).then((r) => r.data),
  remove: (id) => api.delete(`/listings/${id}`).then((r) => r.data),
};

// ---------- Reservations ----------
export const reservationApi = {
  getAll: () => api.get("/reservations").then((r) => r.data),
  getById: (id) => api.get(`/reservations/${id}`).then((r) => r.data),
  create: (payload) => api.post("/reservations", payload).then((r) => r.data),
  update: (id, payload) => api.put(`/reservations/${id}`, payload).then((r) => r.data),
  approve: (id) => api.put(`/reservations/${id}/approve`).then((r) => r.data),
  reject: (id) => api.put(`/reservations/${id}/reject`).then((r) => r.data),
  cancel: (id) => api.put(`/reservations/${id}/cancel`).then((r) => r.data),
  remove: (id) => api.delete(`/reservations/${id}`).then((r) => r.data),
};

// ---------- Pickups ----------
export const pickupApi = {
  getAll: () => api.get("/pickups").then((r) => r.data),
  getById: (id) => api.get(`/pickups/${id}`).then((r) => r.data),
  create: (payload) => api.post("/pickups", payload).then((r) => r.data),
  update: (id, payload) => api.put(`/pickups/${id}`, payload).then((r) => r.data),
  collect: (id) => api.put(`/pickups/${id}/collect`).then((r) => r.data),
  notifyCollected: (id) => api.post(`/pickups/${id}/notify-collected`).then((r) => r.data),
  remove: (id) => api.delete(`/pickups/${id}`).then((r) => r.data),
};

// ---------- Verifications ----------
export const verificationApi = {
  getAll: () => api.get("/verifications").then((r) => r.data),
  getById: (id) => api.get(`/verifications/${id}`).then((r) => r.data),
  create: (payload) => api.post("/verifications", payload).then((r) => r.data),
  update: (id, payload) => api.put(`/verifications/${id}`, payload).then((r) => r.data),
  verify: (id) => api.put(`/verifications/${id}/verify`).then((r) => r.data),
  remove: (id) => api.delete(`/verifications/${id}`).then((r) => r.data),
};

// ---------- Notifications ----------
export const notificationApi = {
  getAll: () => api.get("/notifications").then((r) => r.data),
  getByUser: (userId) => api.get(`/notifications/user/${userId}`).then((r) => r.data),
  getUnread: (userId) => api.get(`/notifications/user/${userId}/unread`).then((r) => r.data),
  getUnreadCount: (userId) =>
    api.get(`/notifications/user/${userId}/unread/count`).then((r) => r.data),
  create: (payload) => api.post("/notifications", payload).then((r) => r.data),
  markRead: (id) => api.put(`/notifications/${id}/read`).then((r) => r.data),
  markAllRead: (userId) => api.put(`/notifications/user/${userId}/read-all`).then((r) => r.data),
  remove: (id) => api.delete(`/notifications/${id}`).then((r) => r.data),
};

// ---------- Organizations ----------
export const organizationApi = {
  getAll: () => api.get("/organizations").then((r) => r.data),
  getById: (id) => api.get(`/organizations/${id}`).then((r) => r.data),
  create: (payload) => api.post("/organizations", payload).then((r) => r.data),
  update: (id, payload) => api.put(`/organizations/${id}`, payload).then((r) => r.data),
  remove: (id) => api.delete(`/organizations/${id}`).then((r) => r.data),
};

// ---------- Organization Members ----------
export const memberApi = {
  getAll: () => api.get("/organization-members").then((r) => r.data),
  getByIds: (orgId, userId) =>
    api.get(`/organization-members/${orgId}/${userId}`).then((r) => r.data),
  create: (payload) => api.post("/organization-members", payload).then((r) => r.data),
  update: (orgId, userId, payload) =>
    api.put(`/organization-members/${orgId}/${userId}`, payload).then((r) => r.data),
  remove: (orgId, userId) =>
    api.delete(`/organization-members/${orgId}/${userId}`).then((r) => r.data),
};

// ---------- Safety moderation (Admin) ----------
export const moderationApi = {
  getAll: () => api.get("/moderation").then((r) => r.data),
  create: (payload) => api.post("/moderation", payload).then((r) => r.data),
};

// ---------- Users (Admin) ----------
export const userApi = {
  getAll: () => api.get("/users").then((r) => r.data),
  getVolunteers: () => api.get("/users/volunteers").then((r) => r.data),
  getById: (id) => api.get(`/users/${id}`).then((r) => r.data),
  create: (payload) => api.post("/users", payload).then((r) => r.data),
  update: (id, payload) => api.put(`/users/${id}`, payload).then((r) => r.data),
  remove: (id) => api.delete(`/users/${id}`).then((r) => r.data),
};

export default api;
