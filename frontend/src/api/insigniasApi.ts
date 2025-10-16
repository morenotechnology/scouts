import api from "./axios";
import type { Insignia, CreateInsigniaDto } from "@/types/insignia.type";
import mock, { mockGetPending, mockDecide, mockAssignInsignia } from "./insigniasMock";
import { mockGetApproved } from "./insigniasMock";

// Use mocks when explicitly requested, or when no backend URL is configured.
// This helps testing locally without touching .env. To force real backend set:
// VITE_USE_INSIGNIAS_MOCK=false and ensure VITE_BACKEND_URL is set.
const USE_MOCK = (import.meta.env.VITE_USE_INSIGNIAS_MOCK === "true") || !import.meta.env.VITE_BACKEND_URL;

// Lista insignias por tenant
export const getInsigniasByTenant = async (tenantId: string): Promise<Insignia[]> => {
  if (USE_MOCK) return mock.mockGetInsignias(tenantId);
  const res = await api.get(`${import.meta.env.VITE_BACKEND_URL}insignias/${tenantId}`);
  return res.data;
};

// Crear nueva insignia
export const createInsignia = async (tenantId: string, payload: CreateInsigniaDto) => {
  if (USE_MOCK) return mock.mockCreateInsignia(tenantId, payload);
  const res = await api.post(`${import.meta.env.VITE_BACKEND_URL}insignias/${tenantId}`, payload);
  return res.data;
};

// Subir progreso (form-data)
export const uploadProgress = async (tenantId: string, payload: FormData) => {
  if (USE_MOCK) return mock.mockUploadProgress();
  const res = await api.post(`${import.meta.env.VITE_BACKEND_URL}insignias/progress/${tenantId}`, payload, {
    headers: { "Content-Type": "multipart/form-data" },
  });
  return res.data;
};

// Obtener pendientes
export const getPending = async () => {
  if (USE_MOCK) return mockGetPending();
  const res = await api.get(`${import.meta.env.VITE_BACKEND_URL}insignias/progress/pending`);
  return res.data;
};

export const getApproved = async () => {
  if (USE_MOCK) return mockGetApproved();
  const res = await api.get(`${import.meta.env.VITE_BACKEND_URL}insignias/progress/approved`);
  return res.data;
};

// Obtener progreso por insignias para un miembro
export const getMemberProgress = async (tenantId: string, memberId: string) => {
  if (USE_MOCK) return mock.mockGetMemberProgress(tenantId, memberId);
  const res = await api.get(`${import.meta.env.VITE_BACKEND_URL}insignias/members/${memberId}/insignias/progress`, {
    params: { tenantId },
  });
  return res.data;
};

// Tomar decisión sobre avance
export const decide = async (id: string, approved?: boolean, note?: string) => {
  if (USE_MOCK) return mockDecide(id, approved ?? true, note);
  const res = await api.post(`${import.meta.env.VITE_BACKEND_URL}insignias/progress/decision`, { id, approved, note });
  return res.data;
};

// Asignar insignia
export const assignInsignia = async (tenantId: string, memberId: string, insigniaId: string) => {
  if (USE_MOCK) return mockAssignInsignia(tenantId, memberId, insigniaId);
  const res = await api.post(`${import.meta.env.VITE_BACKEND_URL}insignias/assign`, null, {
    params: { memberId, insigniaId },
  });
  return res.data;
};
