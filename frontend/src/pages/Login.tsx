/* src/pages/Login.tsx — Dark mint glass form with multiple animated sparkle rings */

import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../auth/AuthContext';
import { login as serverLogin } from '../lib/api';
import { decodeJwt } from '../lib/jwt';
import './auth.css';

type RoleChoice = 'ADMIN' | 'CLIENT';

const Logo = () => (
  <div className="logo" aria-hidden="true">
    <svg width="28" height="28" viewBox="0 0 24 24" fill="none">
      <path d="M6 13c3-5 8-7 12-7-3 4-4 10-10 12" stroke="white" strokeWidth="1.7" strokeLinecap="round" strokeLinejoin="round"/>
      <path d="M11 9l-2 4h3l-2 4" stroke="white" strokeWidth="1.7" strokeLinecap="round" strokeLinejoin="round"/>
    </svg>
  </div>
);

export default function Login() {
  const { login: setTokenInContext } = useAuth();
  const navigate = useNavigate();

  const [role, setRole] = useState<RoleChoice>('CLIENT');
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [showPwd, setShowPwd] = useState(false);
  const [loading, setLoading] = useState(false);
  const [err, setErr] = useState<string | null>(null);

  const fillAdmin = () => {
    setRole('ADMIN');
    setUsername('admin');
    setPassword('Admin!234');
    setErr(null);
  };

  const onSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setErr(null);
    setLoading(true);
    try {
      // Calls /api/auth/login and stores token in localStorage (from lib/api.ts)
      const { token } = await serverLogin(username.trim(), password);

      // Optional: verify the selected role matches the token's role
      const { role: tokenRole } = decodeJwt(token);
      if (tokenRole !== role) {
        throw new Error(`Role mismatch: selected ${role}, but account is ${tokenRole}.`);
      }

      // Put token into React state too (so UI reacts immediately)
      setTokenInContext(token);

      // Route by role
      navigate(tokenRole === 'ADMIN' ? '/admin/devices' : '/client/devices');
    } catch (e: any) {
      setErr(e?.message || 'Login failed');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="auth-page">
      <div className="card-wrap">
        {/* Sparkle rings */}
        <div className="halo" aria-hidden="true">
          <div className="ring r0" />
          <div className="ring r1" />
          <div className="ring r2" />
          <div className="ring r3" />
          <div className="ring r4" />
        </div>

        <div className="auth-card">
          <div className="brand-wrap">
            <Logo />
            <h1 className="brand">Energy Monitor</h1>
            <p className="brand-sub">Secure Sign In</p>
          </div>

          <div className="role-toggle" role="tablist" aria-label="Select role">
            <button
              type="button"
              className={`role-btn ${role === 'CLIENT' ? 'active' : ''}`}
              onClick={() => setRole('CLIENT')}
            >
              User
            </button>
            <button
              type="button"
              className={`role-btn ${role === 'ADMIN' ? 'active' : ''}`}
              onClick={() => setRole('ADMIN')}
            >
              Admin
            </button>
          </div>

          {role === 'ADMIN' && (
            <div className="hint">
              <div>Dev admin: <code>admin / Admin!234</code></div>
              <button type="button" className="linklike" onClick={fillAdmin}>Autofill</button>
            </div>
          )}

          <form onSubmit={onSubmit} className="auth-form">
            {err && <div className="error">{err}</div>}

            <label className="field">
              <span>Username</span>
              <input
                type="text"
                value={username}
                onChange={e => setUsername(e.target.value)}
                placeholder={role === 'ADMIN' ? 'admin' : 'your username'}
                autoComplete="username"
                required
              />
            </label>

            <label className="field">
              <span>Password</span>
              <div className="pwd-row">
                <input
                  type={showPwd ? 'text' : 'password'}
                  value={password}
                  onChange={e => setPassword(e.target.value)}
                  placeholder={role === 'ADMIN' ? 'Admin!234' : '••••••••'}
                  autoComplete="current-password"
                  required
                />
                <button
                  type="button"
                  className="ghost"
                  onClick={() => setShowPwd(s => !s)}
                  aria-label={showPwd ? 'Hide password' : 'Show password'}
                >
                  {showPwd ? 'Hide' : 'Show'}
                </button>
              </div>
            </label>

            <button className="primary" type="submit" disabled={loading}>
              {loading ? 'Signing in…' : 'Sign In'}
            </button>
          </form>

          <p className="footnote">No sign up. Accounts are provisioned by Admin.</p>
        </div>
      </div>
    </div>
  );
}
