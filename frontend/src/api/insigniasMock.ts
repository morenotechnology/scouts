import type { Insignia } from "@/types/insignia.type";

const now = new Date();

const sampleInsignias: Insignia[] = [
  {
    id: "1",
    name: "Insignia Explorador",
    description: "Completar 3 actividades de campismo.",
    requiredActivitiesCount: 3,
    activities: [
      { id: "1", title: "Montar tienda", description: "Montar correctamente la tienda" },
      { id: "2", title: "Encender fogata", description: "Encender fogata con seguridad" },
      { id: "3", title: "Orientación", description: "Usar brújula y mapa" },
    ],
  },
  {
    id: "2",
    name: "Insignia Primeros Auxilios",
    description: "Demostrar conocimientos básicos de primeros auxilios.",
    requiredActivitiesCount: 2,
    activities: [
      { id: "4", title: "Curar heridas", description: "Demostración de vendajes" },
      { id: "5", title: "RCP", description: "Simulación RCP" },
    ],
  },
];

type PendingProgress = {
  id: string;
  insignia_id: string;
  activity_id: string;
  scout_name: string;
  description?: string;
  image_url?: string;
  memberId?: string;
};

const pending: PendingProgress[] = [
  {
    id: "p1",
    insignia_id: "1",
    activity_id: "1",
    scout_name: "Juan Pérez",
    description: "Monté la tienda en la última salida",
    image_url: undefined,
    memberId: "100",
  },
  {
    id: "p2",
    insignia_id: "2",
    activity_id: "4",
    scout_name: "María Gómez",
    description: "Práctica de vendajes",
    image_url: undefined,
    memberId: "101",
  },
];

// approved list (already validated)
const approved: PendingProgress[] = [
  {
    id: "a1",
    insignia_id: "1",
    activity_id: "1",
    scout_name: "Laura Martínez",
    description: "Validada en revisión presencial",
    image_url: undefined,
    memberId: "102",
  },
];

export const mockGetInsignias = async (_tenantId: string): Promise<Insignia[]> => {
  // simulate network
  await new Promise((r) => setTimeout(r, 200));
  return sampleInsignias;
};

export const mockCreateInsignia = async (tenantId: string, payload: any) => {
  const newIns = { ...payload, id: String(Date.now()), tenantId };
  sampleInsignias.push(newIns as Insignia);
  return newIns;
};

export const mockUploadProgress = async (form?: FormData) => {
  await new Promise((r) => setTimeout(r, 200));
  try {
    if (form) {
      const insignia_id = form.get('insignia_id')?.toString() ?? 'unknown';
      const activity_id = form.get('activity_id')?.toString() ?? '0';
      const description = form.get('description')?.toString() ?? '';
      const memberId = form.get('member_id')?.toString() ?? '100';
      const scout_name = form.get('scout_name')?.toString() ?? 'Usuario Prueba';
      const newPending: PendingProgress = {
        id: `p${Date.now()}`,
        insignia_id,
        activity_id,
        scout_name,
        description,
        image_url: undefined,
        memberId,
      };
      pending.push(newPending);
      return { ok: true, created: newPending };
    }
  } catch (e) {
    // ignore parse errors
  }
  return { ok: true };
};

export const mockGetPending = async (): Promise<PendingProgress[]> => {
  await new Promise((r) => setTimeout(r, 150));
  return pending;
};

export const mockGetApproved = async (): Promise<PendingProgress[]> => {
  await new Promise((r) => setTimeout(r, 120));
  return approved;
};

export const mockGetMemberProgress = async (_tenantId: string, memberId: string) => {
  await new Promise((r) => setTimeout(r, 150));
  // calcular por cada insignia cuántas actividades validadas tiene este miembro
  // en el mock consideramos que 'approved' lista contiene avances validados
  return sampleInsignias.map((ins) => {
    const required = ins.requiredActivitiesCount ?? ins.activities.length;
    // contar en 'approved' cuantos registros para este memberId e insignia
    const completed = approved.filter((a) => a.memberId === memberId && a.insignia_id === ins.id).length;
    return {
      insigniaId: ins.id,
      insigniaName: ins.name,
      requiredActivitiesCount: required,
      completedActivitiesCount: completed,
      progressPercent: required > 0 ? (completed * 100) / required : 0,
    };
  });
};

export const mockDecide = async (id: string, _approved?: boolean, _note?: string) => {
  await new Promise((r) => setTimeout(r, 120));
  // remove from pending
  const idx = pending.findIndex((p) => p.id === id);
  if (idx >= 0) pending.splice(idx, 1);
  return { ok: true };
};

export const mockAssignInsignia = async (_tenantId: string, memberId: string, insigniaId: string) => {
  await new Promise((r) => setTimeout(r, 150));
  return { id: String(Date.now()), memberId, insigniaId, assignedAt: now.toISOString() };
};

export default {
  mockGetInsignias,
  mockCreateInsignia,
  mockUploadProgress,
  mockGetPending,
  mockGetApproved,
  mockDecide,
  mockGetMemberProgress,
  mockAssignInsignia,
};
