// Tipos para el módulo de Insignias
export interface Activity {
  id: string;
  title: string;
  description?: string;
}

export interface Insignia {
  id: string;
  name: string;
  description?: string;
  activities: Activity[];
  requiredActivitiesCount: number; // cuántas actividades se requieren para completar
  created_at?: string;
}

export interface CreateInsigniaDto {
  name: string;
  description?: string;
  activities: { title: string; description?: string }[];
  requiredActivitiesCount: number;
}

export interface CreateProgressDto {
  insignia_id: string;
  activity_id: string;
  description?: string;
  date: string; // ISO date
  image?: File | null;
}
