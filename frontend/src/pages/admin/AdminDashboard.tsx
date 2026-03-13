import { useEffect, useState } from "react";
import {
  LineChart, Line,
  BarChart, Bar,
  XAxis, YAxis,
  CartesianGrid, Tooltip,
  ResponsiveContainer,
} from "recharts";

import "./admin.css";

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

export default function AdminDashboard() {
  const [stats, setStats] = useState<MonitoringStatsDTO | null>(null);
  const [loading, setLoading] = useState(true);

  async function load() {
    try {
      const res = await fetch("/api/monitoring/stats", {
        headers: { Authorization: "Bearer " + localStorage.getItem("token") },
      });

      if (!res.ok) {
        throw new Error("Failed to load admin stats.");
      }

      setStats(await res.json());
    } catch (err) {
      console.error(err);
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    load();
  }, []);

  if (loading) return <p className="card">Loading admin statistics…</p>;
  if (!stats) return <p className="card">Failed to load dashboard.</p>;

  return (
    <div style={{ display: "grid", gap: 20 }}>
      
      {/* ---------------------------------------------- */}
      {/*  HIGH-LEVEL STATS CARDS  */}
      {/* ---------------------------------------------- */}
      <div style={{
        display: "grid",
        gridTemplateColumns: "repeat(auto-fit, minmax(220px, 1fr))",
        gap: 16,
      }}>
        <StatCard
          title="Total Alerts"
          value={stats.totalAlerts.toString()}
          color="#ff6b6b"
        />
        <StatCard
          title="Alerts Today"
          value={stats.alertsToday.toString()}
          color="#ffa94d"
        />
        <StatCard
          title="Top Device (kWh)"
          value={
            stats.topDevices.length
              ? stats.topDevices[0].totalKwh.toFixed(2)
              : "0"
          }
          color="#4dabf7"
        />
        <StatCard
          title="Active Hours"
          value={stats.avgConsumptionPerHour.length.toString()}
          color="#69db7c"
        />
      </div>

      {/* ---------------------------------------------- */}
      {/* TOP DEVICES BAR CHART */}
      {/* ---------------------------------------------- */}
      <div className="card">
        <h3 style={{ marginTop: 0 }}>Top Energy Consumers</h3>

        <div style={{ width: "100%", height: 260 }}>
          <ResponsiveContainer>
            <BarChart data={stats.topDevices}>
              <CartesianGrid strokeDasharray="3 3" />
              <XAxis dataKey="deviceId" />
              <YAxis />
              <Tooltip />
              <Bar dataKey="totalKwh" fill="#3da36e" />
            </BarChart>
          </ResponsiveContainer>
        </div>
      </div>

      {/* ---------------------------------------------- */}
      {/* AVG HOURLY CONSUMPTION LINE CHART */}
      {/* ---------------------------------------------- */}
      <div className="card">
        <h3 style={{ marginTop: 0 }}>Average Consumption Per Hour</h3>

        <div style={{ width: "100%", height: 260 }}>
          <ResponsiveContainer>
            <LineChart data={stats.avgConsumptionPerHour}>
              <CartesianGrid strokeDasharray="3 3" />
              <XAxis dataKey="hour" />
              <YAxis />
              <Tooltip />
              <Line type="monotone" dataKey="avgKwh" stroke="#79d09f" dot={false}/>
            </LineChart>
          </ResponsiveContainer>
        </div>
      </div>

      {/* ---------------------------------------------- */}
      {/* LATEST ALERTS TABLE */}
      {/* ---------------------------------------------- */}
      <div className="card">
        <h3 style={{ marginTop: 0 }}>Latest Alerts</h3>

        {stats.latestAlerts.length === 0 ? (
          <p>No alerts available.</p>
        ) : (
          <table className="table">
            <thead>
              <tr>
                <th>Device</th>
                <th>User</th>
                <th>Limit</th>
                <th>Actual</th>
                <th>Time</th>
              </tr>
            </thead>
            <tbody>
              {stats.latestAlerts.map((a, idx) => (
                <tr key={idx}>
                  <td>{a.deviceId}</td>
                  <td>{a.userId || "—"}</td>
                  <td>{a.limitKwh.toFixed(3)}</td>
                  <td style={{ color: "crimson" }}>
                    {a.actualKwh.toFixed(3)}
                  </td>
                  <td>{new Date(a.bucketStart).toLocaleString()}</td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>
    </div>
  );
}

/* ------------------------------------------------------------
   Small reusable stat card component
------------------------------------------------------------ */
function StatCard({
  title,
  value,
  color,
}: {
  title: string;
  value: string;
  color: string;
}) {
  return (
    <div
      className="card"
      style={{
        padding: 20,
        borderLeft: `5px solid ${color}`,
        background: "rgba(255,255,255,.05)",
      }}
    >
      <div style={{ fontSize: 14, opacity: 0.7 }}>{title}</div>
      <div style={{ fontSize: 28, fontWeight: 700, color }}>{value}</div>
    </div>
  );
}
