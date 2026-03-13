// src/pages/admin/Users.tsx

import React, { useEffect, useState } from 'react';
import { 
  listUsers, 
  deleteUser, 
  registerCredential,    // ✅ use credentials creation instead
  UserProfileDTO 
} from '../../lib/api';

export default function Users() {

  const [users, setUsers] = useState<UserProfileDTO[]>([]);
  const [form, setForm] = useState({
    firstName: '',
    lastName: '',
    address: '',
    email: '',
    phoneNumber: '',
    tempPassword: '',
  });

  async function load() {
    setUsers(await listUsers());
  }

  useEffect(() => {
    load();
  }, []);

  async function onCreate(e: React.FormEvent) {
    e.preventDefault();

    if (!form.email.trim()) {
      alert("Email is required");
      return;
    }

    if (!form.tempPassword.trim()) {
      alert("Temporary password is required");
      return;
    }

    // 1️⃣ Create the credential (username = email)
    // User Service will automatically create the profile via sync event
    await registerCredential(form.email.trim(), form.tempPassword.trim(), "CLIENT");

    alert("User created. The profile will appear shortly once sync completes.");

    // clear form
    setForm({
      firstName: '',
      lastName: '',
      address: '',
      email: '',
      phoneNumber: '',
      tempPassword: '',
    });

    // reload users list
    // Note: new user may appear after a short RabbitMQ delay
    setTimeout(load, 800);
  }

  return (
    <div style={{ padding: 16 }}>
      <h1 style={{ fontSize: 20, fontWeight: 600, marginBottom: 12 }}>
        Users (Admin)
      </h1>

      <form 
        onSubmit={onCreate} 
        style={{ display: 'grid', gap: 8, maxWidth: 480, marginBottom: 16 }}
      >
        <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 8 }}>
          <input
            placeholder="First name (optional)"
            value={form.firstName}
            onChange={e => setForm(f => ({ ...f, firstName: e.target.value }))}
          />
          <input
            placeholder="Last name (optional)"
            value={form.lastName}
            onChange={e => setForm(f => ({ ...f, lastName: e.target.value }))}
          />
        </div>

        <input
          placeholder="Email (used as username)"
          value={form.email}
          onChange={e => setForm(f => ({ ...f, email: e.target.value }))}
          required
        />

        <input
          placeholder="Temporary password"
          value={form.tempPassword}
          onChange={e => setForm(f => ({ ...f, tempPassword: e.target.value }))}
          required
        />

        <input
          placeholder="Phone (optional)"
          value={form.phoneNumber}
          onChange={e => setForm(f => ({ ...f, phoneNumber: e.target.value }))}
        />

        <input
          placeholder="Address (optional)"
          value={form.address}
          onChange={e => setForm(f => ({ ...f, address: e.target.value }))}
        />

        <button>Create</button>
      </form>

      <table style={{ width: '100%', borderCollapse:'collapse' }}>
        <thead>
          <tr>
            <th>Name</th>
            <th>Email</th>
            <th>ID</th>
            <th>Actions</th>
          </tr>
        </thead>
        <tbody>
          {users.map(u => (
            <tr key={u.id}>
              <td>
                {u.firstName} {u.lastName}
              </td>
              <td>{u.email}</td>
              <td style={{ fontSize: 12 }}>{u.id}</td>
              <td>
                <button
                  onClick={async () => {
                    await deleteUser(u.id!);
                    await load();
                  }}>
                  Delete
                </button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>

      <p style={{ opacity: .6, marginTop: 12 }}>
        Note: User profiles now appear automatically after credentials are created.
      </p>
    </div>
  );
}
