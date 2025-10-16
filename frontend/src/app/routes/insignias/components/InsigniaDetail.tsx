import { useEffect, useState } from "react";
import type { Insignia } from "@/types/insignia.type";
import { Button, Progress } from "@/components/ui";
import UploadProgressModal from "@/app/routes/insignias/components/UploadProgressModal";
import { assignInsignia } from "@/api/insigniasApi";
import { getMemberProgress } from "@/api/insigniasApi";
import { toast } from "sonner";
import { useRoleContext } from "@/hooks/useRoleContext";
import { useTenant } from "@/hooks/useTenant";

export default function InsigniaDetail({ insignia }: { insignia: Insignia }) {
  const [open, setOpen] = useState(false);
  const [progress, setProgress] = useState<number | null>(null);

  const { currentUserRole } = useRoleContext();
  const { tenantId } = useTenant();

  // TODO: reemplazar con memberId real desde el token; por ahora usamos el miembro mock 100
  const memberId = "100";

  useEffect(() => {
    const load = async () => {
      try {
        if (!tenantId) return;
        const list: any[] = await getMemberProgress(tenantId, memberId);
        const entry = list.find((l) => String(l.insigniaId) === String(insignia.id) || String(l.insigniaId) === insignia.id);
        if (entry) setProgress(Math.round(entry.progressPercent));
      } catch (e) {
        console.error(e);
      }
    };
    load();
  }, [insignia.id, tenantId]);

  return (
    <div className="space-y-4">
      <div className="flex items-center justify-between">
        <h2 className="text-2xl font-semibold">{insignia.name}</h2>
        <div className="flex gap-2">
          {/* Mostrar 'Subir avance' solo si NO es SCOUTER */}
          {currentUserRole !== 'SCOUTER' && (
            <Button onClick={() => setOpen(true)}>Subir avance</Button>
          )}
          {/* Solo scouters pueden asignar insignias */}
          {currentUserRole === 'SCOUTER' && (
            <Button variant="secondary" onClick={async () => {
              try {
                // mock: assign to member 100
                await assignInsignia("tenant-a", "100", insignia.id);
                toast.success("Insignia asignada correctamente (mock)");
              } catch (err) {
                console.error(err);
                toast.error("Error al asignar insignia");
              }
            }}>Asignar insignia</Button>
          )}
        </div>
      </div>

      <p className="text-sm text-muted-foreground">{insignia.description}</p>

      <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
        {insignia.activities.map((a) => (
          <div key={a.id} className="p-4 border rounded">
            <div className="font-medium">{a.title}</div>
            <div className="text-sm text-muted-foreground">{a.description}</div>
          </div>
        ))}
      </div>

      <div className="mt-4">
        <div className="flex items-center justify-between mb-2">
          <div className="text-sm font-medium">Progreso</div>
          <div className="text-sm text-muted-foreground">{progress ?? 0}%</div>
        </div>
        <Progress value={progress ?? 0} />
      </div>

      <UploadProgressModal open={open} setOpen={setOpen} insignia={insignia} />
    </div>
  );
}
