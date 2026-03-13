// src/auth/AuthContext.tsx
import { createContext, useContext, useEffect, useMemo, useState } from 'react';
import { decodeJwt, asRole } from '../lib/jwt';

type Claims = {
  userId?: string;          // credential id (from auth service)
  username?: string;
  role?: 'ADMIN' | 'CLIENT';
  exp?: number;             // seconds since epoch
};

type AuthContextType = {
  token: string | null;
  role: 'ADMIN' | 'CLIENT' | null;
  username: string | null;
  userId: string | null;
  isAuthenticated: boolean;
  authHeader: string | undefined; // "Bearer <token>" or undefined
  login: (jwt: string) => void;
  logout: () => void;
};

const AuthContext = createContext<AuthContextType | undefined>(undefined);

export function AuthProvider({ children }: { children: React.ReactNode }) {
  // Initialize from localStorage so refresh keeps you logged in
  const [token, setToken] = useState<string | null>(() => {
    try {
      return localStorage.getItem('token');
    } catch {
      return null;
    }
  });

  const claims: Claims | null = useMemo(
    () => (token ? decodeJwt(token) : null),
    [token]
  );

  const role: 'ADMIN' | 'CLIENT' | null = asRole(claims?.role) ?? null;

  // Persist token on changes (or remove on logout)
  useEffect(() => {
    try {
      if (token) localStorage.setItem('token', token);
      else localStorage.removeItem('token');
    } catch {
      // ignore storage errors (private mode, etc.)
    }
  }, [token]);

  // Optional: auto-logout when token expires
  useEffect(() => {
    if (!claims?.exp) return;
    const nowSec = Math.floor(Date.now() / 1000);
    if (claims.exp <= nowSec) {
      setToken(null);
      return;
    }
    const ms = (claims.exp - nowSec) * 1000;
    const t = setTimeout(() => setToken(null), ms);
    return () => clearTimeout(t);
  }, [claims?.exp]);

  const value: AuthContextType = {
    token,
    role,
    username: claims?.username ?? null,
    userId: claims?.userId ?? null,
    isAuthenticated: !!token,
    authHeader: token ? `Bearer ${token}` : undefined,
    login: (jwt: string) => setToken(jwt),
    logout: () => setToken(null),
  };

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth must be used within AuthProvider');
  return ctx;
}
