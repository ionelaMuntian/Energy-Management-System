import axios from "axios";

/** Axios instance */
export const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL ?? "/",
});

/** Attach JWT to requests */
api.interceptors.request.use((config) => {
  const token = localStorage.getItem("token");
  if (token) {
    config.headers = config.headers ?? {};
    (config.headers as any)["Authorization"] = `Bearer ${token}`;
  }
  return config;
});

/** Optional 401 handler */
api.interceptors.response.use(
  (r) => r,
  (err) => {
    if (err?.response?.status === 401) {
      // handle session expiration here if you want
    }
    return Promise.reject(err);
  }
);

/* =======================================================
 * AUTH API
 * =======================================================*/

/** Login via auth-service */
export async function login(username: string, password: string) {
  const { data } = await api.post<{ token: string }>("/api/auth/login", {
    username,
    password,
  });
  localStorage.setItem("token", data.token);
  return data;
}

export function logout() {
  localStorage.removeItem("token");
}

/**
 * Register credentials in authorization service.
 * This is now the ONLY allowed method of creating a new user.
 * User profile is created automatically by user-management
 * microservice through the RabbitMQ sync event.
 */
export async function registerCredential(
  username: string,
  password: string,
  role: "ADMIN" | "CLIENT" = "CLIENT"
) {
  const { data } = await api.post("/api/auth/register", {
    username,
    password,
    role,
  });
  return data; 
}

/* =======================================================
 * DEVICE API
 * =======================================================*/

export type UUID = string;

export interface DeviceDTO {
  id: UUID;
  name: string;
  maxConsumption: number;
  userId?: UUID | null;
}

export interface DeviceDetailsDTO extends DeviceDTO {
  address?: string | null;
  description?: string | null;
}

/** Admin: list all devices */
export async function getAllDevices() {
  const { data } = await api.get<DeviceDTO[]>("/api/devices");
  return data;
}

export async function listDevices() {
  return getAllDevices();
}

/** Everyone: get device by id */
export async function getDeviceById(id: UUID) {
  const { data } = await api.get<DeviceDetailsDTO>(`/api/devices/${id}`);
  return data;
}

/** Admin: list devices for a user profile */
export async function getDevicesByUserId(userId: UUID) {
  const { data } = await api.get<DeviceDTO[]>(`/api/devices/user/${userId}`);
  return data;
}

/** Current user's devices (client) */
export async function getMyDevices() {
  const { data } = await api.get<DeviceDTO[]>("/api/devices/me");
  return data;
}

/** Admin: create device */
export async function createDevice(dto: Omit<DeviceDetailsDTO, "id">) {
  await api.post("/api/devices", dto);
}

/** Admin: update device */
export async function updateDevice(id: UUID, dto: Partial<DeviceDetailsDTO>) {
  await api.put(`/api/devices/${id}`, dto);
}

/** Admin: delete device */
export async function deleteDevice(id: UUID) {
  await api.delete(`/api/devices/${id}`);
}

/** Admin: assign device to user */
export async function assignDevice(id: UUID, userId: UUID) {
  await api.patch(`/api/devices/${id}/assign`, { userId });
}

/** Admin: unassign device */
export async function unassignDevice(id: UUID) {
  await api.patch(`/api/devices/${id}/unassign`);
}

/** Device assignment helper */
export async function getAssignmentForDevice(deviceId: UUID) {
  const dev = await getDeviceById(deviceId);
  return dev.userId ? { deviceId, userId: dev.userId } : null;
}

/* =======================================================
 * USER PROFILES (READ/UPDATE/DELETE ONLY)
 * =======================================================*/

export interface UserProfileDTO {
  id?: string;
  firstName: string;
  lastName: string;
  address: string;
  email?: string | null;
  phoneNumber?: string | null;
}

/** Admin: list all user profiles (created automatically via sync) */
export async function listUsers() {
  const { data } = await api.get<UserProfileDTO[]>("/api/users");
  return data;
}

/** Admin: update profile (editing is allowed) */
export async function updateUser(id: string, body: Omit<UserProfileDTO, "id">) {
  await api.put(`/api/users/${id}`, body);
}

/** Admin: delete a user */
export async function deleteUser(id: string) {
  await api.delete(`/api/users/${id}`);
}


/* =======================================================
 * MONITORING API
 * =======================================================*/

export type HourRow = { hourStart: string; totalKwh: number };

export async function getConsumptionDay(deviceId: string, dayUtc: string) {
  const { data } = await api.get<HourRow[]>("/api/monitoring/consumption", {
    params: { deviceId, dayUtc },
  });
  return data;
}
