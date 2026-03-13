// src/lib/jwt.ts
export type JwtPayload = {
  userId?: string;
  username?: string;
  role?: 'ADMIN' | 'CLIENT';
  exp?: number;   // seconds since epoch
  iat?: number;   // seconds since epoch
} & Record<string, unknown>;

function b64UrlDecode(str: string): string {
  let s = str.replace(/-/g, '+').replace(/_/g, '/');
  const pad = s.length % 4;
  if (pad) s += '='.repeat(4 - pad);
  const bin = atob(s);
  const bytes = Uint8Array.from(bin, c => c.charCodeAt(0));
  return new TextDecoder().decode(bytes);
}

/** Safe: never throws; returns {} on error */
export function decodeJwt(token: string): JwtPayload {
  try {
    const parts = token.split('.');
    if (parts.length < 2) return {};
    const payload = parts[1];
    const json = b64UrlDecode(payload);
    const obj = JSON.parse(json) as JwtPayload;

    // Normalize/guard role
    if (obj.role && obj.role !== 'ADMIN' && obj.role !== 'CLIENT') {
      delete (obj as any).role;
    }
    return obj;
  } catch {
    return {};
  }
}

export function isExpired(payload: JwtPayload): boolean {
  return !!payload.exp && Date.now() >= payload.exp * 1000;
}

/** Helper: coerce any string to our role union or null */
export function asRole(v: unknown): 'ADMIN' | 'CLIENT' | null {
  return v === 'ADMIN' || v === 'CLIENT' ? v : null;
}
