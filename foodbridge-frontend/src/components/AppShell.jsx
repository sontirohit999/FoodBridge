import { useEffect, useMemo, useState } from "react";
import { NavLink, Outlet, useLocation, useNavigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext";
import { notificationApi } from "../services/api";
import { getDashboardPath, getInitials, getRoleLabel } from "../utils/format";
import {
  AlertTriangleIcon,
  BellIcon,
  BuildingIcon,
  CalendarCheckIcon,
  LayoutDashboardIcon,
  LeafLogo,
  LogOutIcon,
  MenuIcon,
  MoonIcon,
  ShieldCheckIcon,
  SunIcon,
  TruckIcon,
  UserPlusIcon,
  UsersIcon,
  UtensilsIcon,
  XIcon,
} from "./Icons";

const NAV = {
  DONOR: [
    { to: "/donor-dashboard", label: "Overview", icon: LayoutDashboardIcon },
    { to: "/listings", label: "Donations", icon: UtensilsIcon },
    { to: "/reservations", label: "Reservations", icon: CalendarCheckIcon },
    { to: "/pickups", label: "Pickups", icon: TruckIcon },
    { to: "/verifications", label: "Verifications", icon: ShieldCheckIcon },
    { to: "/organizations", label: "Organizations", icon: BuildingIcon },
    { to: "/members", label: "Team", icon: UserPlusIcon },
    { to: "/notifications", label: "Notifications", icon: BellIcon },
  ],
  RECIPIENT: [
    { to: "/recipient-dashboard", label: "Overview", icon: LayoutDashboardIcon },
    { to: "/listings", label: "Available food", icon: UtensilsIcon },
    { to: "/reservations", label: "Reservations", icon: CalendarCheckIcon },
    { to: "/pickups", label: "Pickups", icon: TruckIcon },
    { to: "/verifications", label: "Verifications", icon: ShieldCheckIcon },
    { to: "/organizations", label: "Organizations", icon: BuildingIcon },
    { to: "/members", label: "Team", icon: UserPlusIcon },
    { to: "/notifications", label: "Notifications", icon: BellIcon },
  ],
  VOLUNTEER: [
    { to: "/volunteer-dashboard", label: "Overview", icon: LayoutDashboardIcon },
    { to: "/pickups", label: "Pickups", icon: TruckIcon },
    { to: "/notifications", label: "Notifications", icon: BellIcon },
  ],
  ADMIN: [
    { to: "/admin-dashboard", label: "Overview", icon: LayoutDashboardIcon },
    { to: "/users", label: "Users", icon: UsersIcon },
    { to: "/moderation", label: "Safety", icon: AlertTriangleIcon },
    { to: "/organizations", label: "Organizations", icon: BuildingIcon },
    { to: "/members", label: "Members", icon: UserPlusIcon },
    { to: "/listings", label: "Donations", icon: UtensilsIcon },
    { to: "/reservations", label: "Reservations", icon: CalendarCheckIcon },
    { to: "/pickups", label: "Pickups", icon: TruckIcon },
    { to: "/verifications", label: "Verifications", icon: ShieldCheckIcon },
    { to: "/notifications", label: "Notifications", icon: BellIcon },
  ],
};

function getTheme() {
  return document.documentElement.getAttribute("data-theme") || "light";
}

export default function AppShell() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const [sidebarOpen, setSidebarOpen] = useState(false);
  const [theme, setTheme] = useState(getTheme);
  const [unread, setUnread] = useState(0);

  const links = NAV[user?.role] || [];
  const title = useMemo(() => {
    const match = links.find((item) => location.pathname === item.to);
    return match?.label || "FoodBridge";
  }, [links, location.pathname]);

  useEffect(() => {
    setSidebarOpen(false);
  }, [location.pathname]);

  useEffect(() => {
    let cancelled = false;
    async function loadUnread() {
      if (!user?.userId) return;
      try {
        const count = await notificationApi.getUnreadCount(user.userId);
        if (!cancelled) setUnread(Number(count) || 0);
      } catch {
        if (!cancelled) setUnread(0);
      }
    }
    loadUnread();
    const timer = window.setInterval(loadUnread, 30000);
    return () => {
      cancelled = true;
      window.clearInterval(timer);
    };
  }, [user?.userId, location.pathname]);

  function toggleTheme() {
    const next = theme === "dark" ? "light" : "dark";
    document.documentElement.setAttribute("data-theme", next);
    localStorage.setItem("theme", next);
    setTheme(next);
  }

  function handleLogout() {
    logout();
    navigate("/login");
  }

  return (
    <div className="app-shell">
      <a className="skip-link" href="#main-content">
        Skip to content
      </a>
      <div
        className={`mobile-backdrop ${sidebarOpen ? "open" : ""}`}
        onClick={() => setSidebarOpen(false)}
      />
      <aside className={`sidebar ${sidebarOpen ? "open" : ""}`}>
        <NavLink to={getDashboardPath(user?.role)} className="sidebar-brand">
          <span className="brand-mark">
            <LeafLogo size={20} />
          </span>
          <span>
            <span className="brand-name">FoodBridge</span>
            <span className="brand-tagline">Surplus food rescue</span>
          </span>
        </NavLink>
        <p className="sidebar-section-label">Workspace</p>
        <nav className="sidebar-nav" aria-label="Primary">
          {links.map((item) => {
            const Icon = item.icon;
            return (
              <NavLink key={item.to} to={item.to} className="nav-link" end>
                <Icon size={18} />
                {item.label}
                {item.to === "/notifications" && unread > 0 ? (
                  <span className="nav-badge">{unread > 99 ? "99+" : unread}</span>
                ) : null}
              </NavLink>
            );
          })}
        </nav>
        <div className="sidebar-footer">
          <div className="user-chip">
            <span className="avatar">{getInitials(user?.name)}</span>
            <div className="user-chip-info">
              <div className="user-chip-name">{user?.name || "User"}</div>
              <div className="user-chip-role">{getRoleLabel(user?.role)}</div>
            </div>
          </div>
          <button type="button" className="btn btn-secondary btn-full" onClick={handleLogout}>
            <LogOutIcon size={16} />
            Sign out
          </button>
        </div>
      </aside>
      <div className="app-main">
        <header className="topbar">
          <div className="topbar-left">
            <button
              type="button"
              className="btn btn-ghost btn-icon mobile-menu-btn"
              onClick={() => setSidebarOpen((open) => !open)}
              aria-label={sidebarOpen ? "Close menu" : "Open menu"}
            >
              {sidebarOpen ? <XIcon /> : <MenuIcon />}
            </button>
            <h1 className="topbar-title">{title}</h1>
          </div>
          <div className="topbar-right">
            <button type="button" className="btn btn-ghost btn-icon" onClick={toggleTheme} aria-label="Toggle color theme">
              {theme === "dark" ? <SunIcon /> : <MoonIcon />}
            </button>
            <button
              type="button"
              className="btn btn-ghost btn-icon notif-btn"
              onClick={() => navigate("/notifications")}
              aria-label="Notifications"
            >
              <BellIcon />
              {unread > 0 ? <span className="notif-dot-count">{unread > 9 ? "9+" : unread}</span> : null}
            </button>
          </div>
        </header>
        <main id="main-content" className="page-content">
          <Outlet />
        </main>
      </div>
    </div>
  );
}
