// src/pages/admin/ClientsAdmin.tsx

import { useEffect, useState } from 'react';
import { useAuth } from '../../auth/AuthContext';
import {
  listUsers,
  updateUser,
  deleteUser,
  UserProfileDTO,
  registerCredential,   // <- ONLY create credentials now
} from '../../lib/api';

type FormState = {
  firstName: string;
  lastName: string;
  address: string;
  email: string;        // used as username
  phoneNumber?: string;
  tempPassword: string;
};

export default function ClientsAdmin() {
  const { isAuthenticated } = useAuth();

  const [items, setItems] = useState<UserProfileDTO[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const [form, setForm] = useState<FormState>({
    firstName: '',
    lastName: '',
    address: '',
    email: '',
    phoneNumber: '',
    tempPassword: '',
  });

  function genTempPassword() {
    const lowers = 'abcdefghijkmnopqrstuvwxyz';
    const uppers = 'ABCDEFGHJKLMNPQRSTUVWXYZ';
    const digits = '23456789';
    const symbols = '!@#$%^&*';
    const all = lowers + uppers + digits + symbols;
    const pick = (s: string) => s[Math.floor(Math.random() * s.length)];
    let p = pick(lowers) + pick(uppers) + pick(digits) + pick(symbols);
    for (let i = p.length; i < 12; i++) p += pick(all);
    p = p.split('').sort(() => Math.random() - 0.5).join('');
    setForm(f => ({ ...f, tempPassword: p }));
  }

  async function refresh() {
    if (!isAuthenticated) return;
    setLoading(true);
    setError(null);
    try {
      const data = await listUsers();
      setItems(data);
    } catch (e: any) {
      setError(e?.message || 'Failed to load users');
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    refresh();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [isAuthenticated]);

  async function onCreate(e: React.FormEvent) {
    e.preventDefault();
    try {
      if (!form.firstName.trim()) throw new Error('First name is required');
      if (!form.lastName.trim())  throw new Error('Last name is required');
      if (!form.address.trim())   throw new Error('Address is required');
      if (!form.email.trim())     throw new Error('Email (username) is required');
      if (!form.tempPassword)     throw new Error('Temporary password is required');

      // --- FIXED ARCHITECTURE ---
      // 1) Create credential in AUTH service
      // 2) User profile will be auto-created by user-service via RabbitMQ sync
      await registerCredential(form.email.trim(), form.tempPassword.trim(), "CLIENT");

      // Clear form
      setForm({
        firstName: '',
        lastName: '',
        address: '',
        email: '',
        phoneNumber: '',
        tempPassword: '',
      });

      refresh();
    } catch (e: any) {
      setError(e?.message || 'Create user failed');
    }
  }

  async function onUpdate(u: UserProfileDTO) {
    try {
      const firstName = prompt('First name', u.firstName) ?? u.firstName;
      const lastName  = prompt('Last name', u.lastName)   ?? u.lastName;
      const address   = prompt('Address', u.address)      ?? u.address;
      const email     = prompt('Email (username)', u.email ?? '') ?? u.email ?? '';
      const phone     = prompt('Phone', u.phoneNumber ?? '') ?? u.phoneNumber ?? '';

      await updateUser(String(u.id), {
        firstName,
        lastName,
        address,
        email,
        phoneNumber: phone,
      });
      refresh();
    } catch (e: any) {
      setError(e?.message || 'Update user failed');
    }
  }

  async function onDelete(id?: string) {
    if (!id) return;
    if (!confirm('Delete user?')) return;
    try {
      await deleteUser(id);
      refresh();
    } catch (e: any) {
      setError(e?.message || 'Delete user failed');
    }
  }

  return (
    <div className="card">
      <div className="toolbar" style={{ justifyContent: 'space-between' }}>
        <h2 style={{ margin: 0 }}>Clients</h2>
      </div>

      <form onSubmit={onCreate} className="grid row2" style={{ marginBottom: 12 }}>
        <input
          className="input"
          placeholder="First name"
          value={form.firstName}
          onChange={e => setForm(s => ({ ...s, firstName: e.target.value }))}
          required
        />
        <input
          className="input"
          placeholder="Last name"
          value={form.lastName}
          onChange={e => setForm(s => ({ ...s, lastName: e.target.value }))}
          required
        />
        <input
          className="input"
          placeholder="Address"
          value={form.address}
          onChange={e => setForm(s => ({ ...s, address: e.target.value }))}
          required
        />
        <input
          className="input"
          placeholder="Email (used as username)"
          type="email"
          value={form.email}
          onChange={e => setForm(s => ({ ...s, email: e.target.value }))}
          required
        />
        <div style={{ display: 'flex', gap: 8 }}>
          <input
            className="input"
            placeholder="Temporary password"
            type="text"
            value={form.tempPassword}
            onChange={e => setForm(s => ({ ...s, tempPassword: e.target.value }))}
            required
            style={{ flex: 1 }}
          />
          <button
            type="button"
            className="btn ghost"
            onClick={genTempPassword}
          >
            Generate
          </button>
        </div>
        <input
          className="input"
          placeholder="Phone (optional)"
          value={form.phoneNumber || ''}
          onChange={e => setForm(s => ({ ...s, phoneNumber: e.target.value }))}
        />

        <div className="actions" style={{ gridColumn: '1 / -1' }}>
          <button className="btn" type="submit">Create</button>
        </div>
      </form>

      {error && <p style={{ color: 'crimson' }}>{error}</p>}
      {loading ? (
        <p>Loading…</p>
      ) : (
        <table className="table">
          <thead>
            <tr>
              <th>Name</th><th>Address</th><th>Email</th><th>Phone</th><th>Actions</th>
            </tr>
          </thead>
          <tbody>
            {items.map(u => (
              <tr key={String(u.id)}>
                <td>{u.firstName} {u.lastName}</td>
                <td>{u.address}</td>
                <td>{u.email || '-'}</td>
                <td>{u.phoneNumber || '-'}</td>
                <td className="actions">
                  <button className="btn ghost" onClick={() => onUpdate(u)}>Edit</button>
                  <button className="btn danger" onClick={() => onDelete(String(u.id))}>Delete</button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </div>
  );
}
