// src/pages/admin/AdminLayout.tsx
import { NavLink, Outlet, useNavigate } from "react-router-dom";
import "./admin.css";
import { useAuth } from "../../auth/AuthContext";

const LeafLogo = () => (
  <div className="brand-mark" aria-hidden="true">
    <svg width="22" height="22" viewBox="0 0 24 24" fill="none">
      <path
        d="M6 13c3-5 8-7 12-7-3 4-4 10-10 12"
        stroke="white"
        strokeWidth="1.6"
        strokeLinecap="round"
        strokeLinejoin="round"
      />
      <path
        d="M11 9l-2 4h3l-2 4"
        stroke="white"
        strokeWidth="1.6"
        strokeLinecap="round"
        strokeLinejoin="round"
      />
    </svg>
  </div>
);

export default function AdminLayout() {
  const { username, role, logout } = useAuth();
  const navigate = useNavigate();

  const onLogout = () => {
    logout();
    navigate("/login", { replace: true });
  };

  return (
    <div className="admin-shell">
      {/* ---------------- Sidebar ---------------- */}
      <aside className="sidebar">
        <div className="brand-row">
          <LeafLogo />
          <h3 className="brand-title">Energy Monitor</h3>
        </div>

        <nav className="nav">
          <NavLink
            to="/admin/dashboard"
            className={({ isActive }) => (isActive ? "active" : "")}
          >
            Dashboard
          </NavLink>

          <NavLink
            to="/admin/devices"
            className={({ isActive }) => (isActive ? "active" : "")}
          >
            Devices
          </NavLink>

          <NavLink
            to="/admin/clients"
            className={({ isActive }) => (isActive ? "active" : "")}
          >
            Clients
          </NavLink>

          <NavLink
            to="/admin/assign"
            className={({ isActive }) => (isActive ? "active" : "")}
          >
            Assigning
          </NavLink>

          <NavLink
            to="/admin/support"
            className={({ isActive }) => (isActive ? "active" : "")}
          >
            Support Chat
          </NavLink>
        </nav>
      </aside>

      {/* ---------------- Main Content ---------------- */}
      <main style={{ position: "relative" }}>
        <div className="halo-admin" aria-hidden="true">
          <div className="ringA" />
          <div className="ringB" />
        </div>

        {/* Topbar */}
        <header className="topbar">
          <div>
            <strong>Admin</strong>
            <span style={{ opacity: 0.7, marginLeft: 8 }}>
              {(username || "—")} {role ? `(${role})` : ""}
            </span>
          </div>

          <div className="actions">
            <button
              className="btn ghost"
              onClick={() => navigate("/client/devices")}
            >
              Client View
            </button>
            <button className="btn" onClick={onLogout}>
              Logout
            </button>
          </div>
        </header>

        {/* Routed content */}
        <div className="content">
          <Outlet />
        </div>
      </main>
    </div>
  );
}
