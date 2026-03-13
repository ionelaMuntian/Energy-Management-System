// src/pages/admin/DevicesAdmin.tsx
import { useEffect, useState } from 'react';
import {
  DeviceDTO,
  DeviceDetailsDTO,
  listDevices,
  createDevice,
  updateDevice,
  deleteDevice,
} from '../../lib/api';

export default function DevicesAdmin() {
  const [items, setItems] = useState<DeviceDTO[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [form, setForm] = useState<DeviceDetailsDTO>({
    id: '' as any,            // ignored on create
    name: '',
    maxConsumption: 0,
    address: '',
    description: '',
  } as any);

  async function refresh() {
    setLoading(true);
    setError(null);
    try {
      const data = await listDevices();
      setItems(data);
    } catch (e: any) {
      setError(e?.message || 'Failed to load devices');
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    refresh();
  }, []);

  async function onCreate(e: React.FormEvent) {
    e.preventDefault();
    try {
      await createDevice({
        name: form.name,
        maxConsumption: Number(form.maxConsumption),
        address: form.address ?? '',
        description: form.description ?? '',
      } as any);
      setForm({ ...(form as any), name: '', description: '', address: '', maxConsumption: 0 });
      refresh();
    } catch (e: any) {
      setError(e?.message || 'Create device failed');
    }
  }

  async function onUpdate(id: string) {
    const name = prompt('New name?', '') ?? undefined;
    if (typeof name === 'undefined') return;
    const max = prompt('New max consumption?', '') ?? undefined;
    if (typeof max === 'undefined') return;

    try {
      await updateDevice(id, { name, maxConsumption: Number(max) } as any);
      refresh();
    } catch (e: any) {
      setError(e?.message || 'Update device failed');
    }
  }

  async function onDelete(id: string) {
    if (!confirm('Delete device?')) return;
    try {
      await deleteDevice(id);
      refresh();
    } catch (e: any) {
      setError(e?.message || 'Delete device failed');
    }
  }

  return (
    <div className="card">
      <div className="toolbar">
        <h2 style={{ margin: 0 }}>Devices</h2>
      </div>

      <form onSubmit={onCreate} className="grid row2" style={{ marginBottom: 12 }}>
        <input
          className="input"
          placeholder="Name"
          value={form.name}
          onChange={e => setForm(s => ({ ...s, name: e.target.value }))}
          required
        />
        <input
          className="input"
          placeholder="Max consumption"
          type="number"
          step="0.01"
          value={form.maxConsumption}
          onChange={e => setForm(s => ({ ...s, maxConsumption: Number(e.target.value) }))}
          required
        />
        <input
          className="input"
          placeholder="Address"
          value={form.address || ''}
          onChange={e => setForm(s => ({ ...s, address: e.target.value }))}
        />
        <input
          className="input"
          placeholder="Description"
          value={form.description || ''}
          onChange={e => setForm(s => ({ ...s, description: e.target.value }))}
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
              <th>Name</th>
              <th>Max</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            {items.map(d => (
              <tr key={d.id}>
                <td>{d.name}</td>
                <td>{d.maxConsumption}</td>
                <td className="actions">
                  <button className="btn ghost" onClick={() => onUpdate(d.id)}>Edit</button>
                  <button className="btn danger" onClick={() => onDelete(d.id)}>Delete</button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </div>
  );
}
