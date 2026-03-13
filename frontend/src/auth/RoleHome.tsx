// RoleHome.tsx
// src/auth/RoleHome.tsx
import { Navigate } from 'react-router-dom';
import { useAuth } from './AuthContext';

export default function RoleHome() {
  const { isAuthenticated, role } = useAuth();
  if (!isAuthenticated) return <Navigate to="/login" replace />;
  return <Navigate to={role === 'ADMIN' ? '/admin/devices' : '/client/devices'} replace />;
}
