// src/pages/client/ClientProfile.tsx
import { useMemo } from 'react';
import { useAuth } from '../../auth/AuthContext';
import { decodeJwt } from '../../lib/jwt';

export default function ClientProfile() {
  const { token, username, role } = useAuth();

  const claims = useMemo(() => (token ? decodeJwt(token) : {}), [token]);

  return (
    <div className="card">
      <h2 style={{ marginTop: 0 }}>My Profile</h2>

      <div style={{ display: 'grid', gap: 8, maxWidth: 520 }}>
        <div><strong>Username (login):</strong> {username ?? '—'}</div>
        <div><strong>Role:</strong> {role ?? '—'}</div>
        <div><strong>JWT userId (auth):</strong> {claims.userId ?? '—'}</div>
        <div><strong>Token expires:</strong> {claims.exp ? new Date(claims.exp * 1000).toLocaleString() : '—'}</div>
      </div>

    </div>
  );
}
