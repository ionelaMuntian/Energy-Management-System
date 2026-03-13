// src/pages/client/ClientLayout.tsx
import { NavLink, Outlet, useNavigate } from 'react-router-dom';
import '../admin/admin.css'; // reuse same greenhouse styling
import { useAuth } from '../../auth/AuthContext';
import { useNotifications } from '../../context/NotificationContext';

const LeafLogo = () => (
  <div className="brand-mark" aria-hidden="true">
    <svg width="22" height="22" viewBox="0 0 24 24" fill="none">
      <path d="M6 13c3-5 8-7 12-7-3 4-4 10-10 12" stroke="white" strokeWidth="1.6" strokeLinecap="round" strokeLinejoin="round"/>
      <path d="M11 9l-2 4h3l-2 4" stroke="white" strokeWidth="1.6" strokeLinecap="round" strokeLinejoin="round"/>
    </svg>
  </div>
);

export default function ClientLayout() {
  const { username, role, logout } = useAuth();
  const { notifications, clear } = useNotifications();
  const navigate = useNavigate();

  const onLogout = () => {
    logout();
    navigate('/login', { replace: true });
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
            to="/client/devices" 
            className={({ isActive }) => (isActive ? 'active' : '')}
          >
            My Devices
          </NavLink>

          <NavLink 
            to="/client/profile" 
            className={({ isActive }) => (isActive ? 'active' : '')}
          >
            Profile
          </NavLink>

          {/* NEW: Support Chat */}
          <NavLink 
            to="/client/support" 
            className={({ isActive }) => (isActive ? 'active' : '')}
          >
            Support Chat
          </NavLink>
        </nav>
      </aside>

      {/* ---------------- Main Area ---------------- */}
      <main style={{ position: 'relative' }}>
        <div className="halo-admin" aria-hidden="true">
          <div className="ringA" />
          <div className="ringB" />
        </div>

        {/* ---------------- Top Bar ---------------- */}
        <header className="topbar">
          <div>
            <strong>Client</strong>
            <span style={{ opacity: .7, marginLeft: 8 }}>
              {(username || '—')} {role ? `(${role})` : ''}
            </span>
          </div>
          <div className="actions">
            <button className="btn danger" onClick={onLogout}>Logout</button>
          </div>
        </header>

        {/* ---------------- Notifications Banner ---------------- */}
        {notifications.length > 0 && (
          <div
            style={{
              background: "rgba(255, 60, 60, 0.25)",
              border: "1px solid rgba(255,0,0,0.4)",
              padding: "14px",
              borderRadius: "12px",
              margin: "12px 22px -4px 22px",
              color: "white",
              fontSize: "14px",
              boxShadow: "0 4px 14px rgba(0,0,0,.4)",
              backdropFilter: "blur(8px)",
            }}
          >
            <strong style={{ fontSize: "15px" }}>⚠ Overconsumption Alert</strong>

            {notifications.map((n, idx) => (
              <div key={idx} style={{ marginTop: 6 }}>
                Device <strong>{n.deviceId}</strong> exceeded limit:
                &nbsp;
                <span style={{ color: "#ffaaaa" }}>
                  {n.actualKwh.toFixed(3)} kWh
                </span>
                &nbsp; / limit {n.limitKwh} kWh
              </div>
            ))}

            <button
              className="btn ghost"
              style={{ marginTop: 10 }}
              onClick={clear}
            >
              Dismiss
            </button>
          </div>
        )}

        {/* ---------------- Route Content ---------------- */}
        <div className="content">
          <Outlet />
        </div>
      </main>
    </div>
  );
}
