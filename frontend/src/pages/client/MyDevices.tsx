/* pages/client/MyDevices.tsx */

import { useEffect, useState, useMemo } from "react";
import { useAuth } from "../../auth/AuthContext";
import { useNotifications } from "../../context/NotificationContext";

import {
  ResponsiveContainer,
  LineChart,
  Line,
  BarChart,
  Bar,
  CartesianGrid,
  XAxis,
  YAxis,
  Tooltip,
} from "recharts";

// --------------------------------------
// Types (same as admin)
// --------------------------------------
type MonitoringStatsDTO = {
  totalAlerts: number;
  alertsToday: number;
  latestAlerts: {
    deviceId: string;
    userId: string;
    limitKwh: number;
    actualKwh: number;
    bucketStart: string;
  }[];
  topDevices: {
    deviceId: string;
    totalKwh: number;
  }[];
  avgConsumptionPerHour: {
    hour: string;
    avgKwh: number;
  }[];
};

export default function MyDevices() {
  const { token, logout } = useAuth();
  const { notifications } = useNotifications();

  const [stats, setStats] = useState<MonitoringStatsDTO | null>(null);
  const [loading, setLoading] = useState(true);
  const [chartType, setChartType] = useState<"line" | "bar">("line");

  // ===========================================
  // Load ADMIN STATS instead of device consumption
  // ===========================================
  async function loadStats() {
    if (!token) return;

    try {
      const res = await fetch("/api/monitoring/stats", {
        headers: { Authorization: `Bearer ${token}` },
      });

      if (res.status === 401) {
        logout();
        return;
      }

      if (!res.ok) {
        throw new Error("Failed to load monitoring stats.");
      }

      setStats(await res.json());
    } catch (e) {
      console.error(e);
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadStats();
  }, [token]);

  // ===========================================
  // Chart Data (same logic as admin)
  // ===========================================
  const chartData = useMemo(() => {
    if (!stats) return [];
    return stats.avgConsumptionPerHour.map(h => ({
      t: h.hour.toString().padStart(2, "0") + ":00",
      kwh: h.avgKwh,
    }));
  }, [stats]);

  const total = useMemo(
    () => chartData.reduce((s, r) => s + r.kwh, 0),
    [chartData]
  );

  if (loading) return <p className="card">Loading…</p>;
  if (!stats) return <p className="card">Failed to load data.</p>;

  // ===========================================
  // Render
  // ===========================================
  return (
    <div className="card" style={{ padding: 20 }}>
      <div style={{ display: "flex", justifyContent: "space-between" }}>
        <h2 style={{ margin: 0 }}>My Energy (Platform Avg)</h2>

        <div style={{ opacity: 0.85 }}>
          Total today: <strong>{total.toFixed(3)} kWh</strong>
        </div>
      </div>

      {/* CHART TYPE SELECT */}
      <div className="actions" style={{ marginTop: 12, marginBottom: 12 }}>
        <label style={{ fontSize: 12, opacity: 0.8 }}>Chart Display</label>
        <select
          className="select"
          value={chartType}
          onChange={e => setChartType(e.target.value as "line" | "bar")}
        >
          <option value="line">Line Chart</option>
          <option value="bar">Bar Chart</option>
        </select>
      </div>

      {/* CHART */}
      <div
        style={{
          width: "100%",
          height: 420,
          background: "#0f2019",
          border: "1px solid rgba(255,255,255,.10)",
          borderRadius: 12,
        }}
      >
        <ResponsiveContainer>
          {chartType === "line" ? (
            <LineChart data={chartData} margin={{ top: 18, right: 18, bottom: 6, left: 0 }}>
              <CartesianGrid strokeDasharray="3 3" />
              <XAxis dataKey="t" />
              <YAxis label={{ value: "kWh", angle: -90, position: "insideLeft" }} />
              <Tooltip />
              <Line type="monotone" dataKey="kwh" stroke="#4dabf7" dot={false} />
            </LineChart>
          ) : (
            <BarChart data={chartData} margin={{ top: 18, right: 18, bottom: 6, left: 0 }}>
              <CartesianGrid strokeDasharray="3 3" />
              <XAxis dataKey="t" />
              <YAxis label={{ value: "kWh", angle: -90, position: "insideLeft" }} />
              <Tooltip />
              <Bar dataKey="kwh" fill="#4dabf7" />
            </BarChart>
          )}
        </ResponsiveContainer>
      </div>
    </div>
  );
}
