// src/auth/ProtectedRoute.tsx
import React from 'react';
import { Navigate, useLocation } from 'react-router-dom';
import { useAuth } from './AuthContext';

type Props = {
  children: React.ReactNode;
  roles?: Array<'ADMIN' | 'CLIENT'>; // optional role gate
};

export default function ProtectedRoute({ children, roles }: Props) {
  const { isAuthenticated, role } = useAuth();
  const location = useLocation();

  // Not logged in → send to login and remember where we came from
  if (!isAuthenticated) {
    return <Navigate to="/login" replace state={{ from: location.pathname + location.search }} />;
  }

  // Role gate (e.g., ADMIN-only areas)
  if (roles && role && !roles.includes(role)) {
    const fallback = role === 'CLIENT' ? '/client/devices' : '/login';
    return <Navigate to={fallback} replace />;
  }

  return <>{children}</>;
}
