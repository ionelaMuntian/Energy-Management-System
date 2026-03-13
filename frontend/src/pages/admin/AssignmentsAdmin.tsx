// src/pages/admin/AssignmentsAdmin.tsx
import { useEffect, useMemo, useState } from 'react';
import { useAuth } from '../../auth/AuthContext';

import {
  listDevices,       // from lib/api.ts (alias to getAllDevices)
  listUsers,
  assignDevice,
  unassignDevice,
  getAssignmentForDevice, // implemented as a convenience wrapper in lib/api.ts
} from '../../lib/api';

// ---- Types mirrored from API layer (adjust if your api exports them) ----
type DeviceDTO = {
  id: string;
  name: string;
  maxConsumption: number;
  userId?: string | null; // some endpoints may include inline assignment
};

type UserDTO = {
  id?: string;
  firstName: string;
  lastName: string;
  address: string;
  email?: string | null;
  phoneNumber?: string | null;
};

type WithAssignment = DeviceDTO & { assignedTo?: string | null };

export default function AssignmentsAdmin() {
  const { role } = useAuth(); // ProtectedRoute already gates ADMIN, this is just defensive
  const [devices, setDevices] = useState<WithAssignment[]>([]);
  const [users, setUsers] = useState<UserDTO[]>([]);
  const [selectedDevice, setSelectedDevice] = useState<string>('');
  const [selectedUser, setSelectedUser] = useState<string>('');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const usersById = useMemo(() => {
    const m = new Map<string, UserDTO>();
    users.forEach(u => {
      if (u.id) m.set(String(u.id), u);
    });
    return m;
  }, [users]);

  async function load() {
    setLoading(true);
    setError(null);
    try {
      // 1) fetch devices & users in parallel
      const [d, u] = await Promise.all([listDevices(), listUsers()]);

      // 2) decorate devices with current assignment (if API doesn’t return it inline)
      const withAss: WithAssignment[] = await Promise.all(
        (d as DeviceDTO[]).map(async dev => {
          if (typeof dev.userId !== 'undefined') {
            return { ...dev, assignedTo: dev.userId ?? null };
          }
          try {
            const a = await getAssignmentForDevice(dev.id);
            return { ...dev, assignedTo: (a as any)?.userId ?? null };
          } catch {
            return { ...dev, assignedTo: null };
          }
        })
      );

      setDevices(withAss);
      setUsers(u as UserDTO[]);
    } catch (e: any) {
      setError(e?.message || 'Failed to load data');
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    load();
  }, []);

  async function onAssign() {
    if (role !== 'ADMIN') return; // extra safety
    if (!selectedDevice || !selectedUser) return;

    const dev = devices.find(d => d.id === selectedDevice);
    if (dev?.assignedTo && dev.assignedTo !== selectedUser) {
      setError('Device is already assigned. Unassign it first, then assign to another user.');
      return;
    }

    try {
      await assignDevice(selectedDevice, selectedUser);
      await load();
    } catch (e: any) {
      setError(e?.message || 'Assignment failed');
    }
  }

  async function onUnassign(devId: string) {
    if (role !== 'ADMIN') return;
    try {
      await unassignDevice(devId);
      await load();
    } catch (e: any) {
      setError(e?.message || 'Unassign failed');
    }
  }

  return (
    <div className="card">
      <div className="toolbar" style={{ justifyContent: 'space-between' }}>
        <h2 style={{ margin: 0 }}>Assigning</h2>
      </div>

      {error && <p style={{ color: 'crimson' }}>{error}</p>}

      <div className="grid row2" style={{ marginBottom: 12 }}>
        <select
          className="select"
          value={selectedDevice}
          onChange={e => setSelectedDevice(e.target.value)}
        >
          <option value="">Select device…</option>
          {devices.map(d => (
            <option key={d.id} value={d.id}>
              {d.name} {d.assignedTo ? '(assigned)' : ''}
            </option>
          ))}
        </select>

        <select
          className="select"
          value={selectedUser}
          onChange={e => setSelectedUser(e.target.value)}
        >
          <option value="">Select user…</option>
          {users.map(u => (
            <option key={String(u.id)} value={String(u.id)}>
              {u.firstName} {u.lastName}
            </option>
          ))}
        </select>

        <div className="actions" style={{ gridColumn: '1 / -1' }}>
          <button
            className="btn"
            onClick={onAssign}
            disabled={!selectedDevice || !selectedUser}
          >
            Assign
          </button>
        </div>
      </div>

      {loading ? (
        <p>Loading…</p>
      ) : (
        <table className="table">
          <thead>
            <tr>
              <th>Device</th>
              <th>Assigned To</th>
              <th>Action</th>
            </tr>
          </thead>
          <tbody>
            {devices.map(d => {
              const u = d.assignedTo ? usersById.get(String(d.assignedTo)) : undefined;
              const name = u ? `${u.firstName} ${u.lastName}` : '—';
              return (
                <tr key={d.id}>
                  <td>{d.name}</td>
                  <td>{name}</td>
                  <td className="actions">
                    <button
                      className="btn danger"
                      disabled={!d.assignedTo}
                      onClick={() => onUnassign(d.id)}
                    >
                      Unassign
                    </button>
                  </td>
                </tr>
              );
            })}
          </tbody>
        </table>
      )}
    </div>
  );
}
