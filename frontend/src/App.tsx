// src/App.tsx
import { BrowserRouter, Routes, Route, Navigate } from "react-router-dom";

import { AuthProvider } from "./auth/AuthContext";
import ProtectedRoute from "./auth/ProtectedRoute";

import Login from "./pages/Login";

// Client pages
import ClientLayout from "./pages/client/ClientLayout";
import MyDevices from "./pages/client/MyDevices";
import ClientProfile from "./pages/client/ClientProfile";
import SupportChat from "./pages/client/SupportChat";

// Admin pages
import AdminLayout from "./pages/admin/AdminLayout";
import AdminDashboard from "./pages/admin/AdminDashboard";   // NEW
import DevicesAdmin from "./pages/admin/DevicesAdmin";
import ClientsAdmin from "./pages/admin/ClientsAdmin";
import AssignmentsAdmin from "./pages/admin/AssignmentsAdmin";
import SupportConsole from "./pages/admin/SupportConsole";

// WebSocket Notifications (overconsumption)
import { NotificationProvider } from "./context/NotificationContext";


export default function App() {
  return (
    <BrowserRouter>
      <AuthProvider>
        <NotificationProvider>
          <Routes>

            {/* DEFAULT → login */}
            <Route path="/" element={<Navigate to="/login" replace />} />

            {/* PUBLIC ROUTE */}
            <Route path="/login" element={<Login />} />

            {/* ===============================
                CLIENT AREA (CLIENT or ADMIN)
               =============================== */}
            <Route
              path="/client"
              element={
                <ProtectedRoute roles={["CLIENT", "ADMIN"]}>
                  <ClientLayout />
                </ProtectedRoute>
              }
            >
              <Route index element={<Navigate to="devices" replace />} />
              <Route path="devices" element={<MyDevices />} />
              <Route path="profile" element={<ClientProfile />} />
              <Route path="support" element={<SupportChat />} />
            </Route>

            {/* ===============================
                ADMIN AREA (ADMIN ONLY)
               =============================== */}
            <Route
              path="/admin"
              element={
                <ProtectedRoute roles={["ADMIN"]}>
                  <AdminLayout />
                </ProtectedRoute>
              }
            >
              {/* Default → dashboard */}
              <Route index element={<Navigate to="dashboard" replace />} />

              <Route path="dashboard" element={<AdminDashboard />} />
              <Route path="devices" element={<DevicesAdmin />} />
              <Route path="clients" element={<ClientsAdmin />} />
              <Route path="assign" element={<AssignmentsAdmin />} />
              <Route path="support" element={<SupportConsole />} />
            </Route>

            {/* FALLBACK */}
            <Route path="*" element={<Navigate to="/login" replace />} />

          </Routes>
        </NotificationProvider>
      </AuthProvider>
    </BrowserRouter>
  );
}
