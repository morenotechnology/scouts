import { useEffect, useState } from "react";
import { Button } from "@/components/ui";
import { toast } from "sonner";
import { getPending, decide, getApproved } from "@/api/insigniasApi";
import { useRoleContext } from '@/hooks/useRoleContext';
import { Dialog, DialogContent, DialogHeader, DialogTitle } from "@/components/ui/dialog";

interface ProgressItem {
  id: string;
  insignia_id: string;
  activity_id: string;
  scout_name: string;
  description?: string;
  image_url?: string;
}

export default function ApprovalsList() {
  const { currentUserRole } = useRoleContext();

  if (currentUserRole !== 'SCOUTER') {
    return (
      <div>
        <h1 className="text-2xl font-bold mb-4">Avances pendientes</h1>
        <div>No tienes permisos para ver las aprobaciones. Si eres un scouter verás esta sección.</div>
      </div>
    );
  }
  const [items, setItems] = useState<ProgressItem[]>([]);
  const [approvedList, setApprovedList] = useState<ProgressItem[]>([]);
  const [loading, setLoading] = useState(true);
  const [selected, setSelected] = useState<ProgressItem | null>(null);
  const [open, setOpen] = useState(false);

  const fetchPending = async () => {
    try {
      setLoading(true);
      const res = await getPending();
      setItems(res || []);
    } catch (err) {
      console.error(err);
      toast.error("No se pudieron cargar los avances pendientes");
    } finally {
      setLoading(false);
    }
  };

  const fetchApproved = async () => {
    try {
      const res = await getApproved();
      setApprovedList(res || []);
    } catch (err) {
      console.error(err);
      toast.error("No se pudieron cargar los avances aprobados");
    }
  };

  useEffect(() => { fetchPending(); }, []);
  useEffect(() => { fetchApproved(); }, []);

  const openItem = (it: ProgressItem) => { setSelected(it); setOpen(true); };

  const handleDecision = async (approve: boolean) => {
    try {
      // Llamada hipotética para cambiar estado
      await decide(selected?.id ?? "", approve);
      toast.success(approve ? "Aprobado" : "Rechazado");
      setOpen(false);
      fetchPending();
    } catch (err) {
      console.error(err);
      toast.error("Error en la decisión");
    }
  };

  return (
    <div>
      <h1 className="text-2xl font-bold mb-4">Avances pendientes</h1>

      {loading && <div>Cargando...</div>}

      {!loading && items.length === 0 && <div>No hay avances pendientes</div>}

      <h2 className="mt-6 text-xl font-semibold">Avances validados</h2>
      {approvedList.length === 0 && <div className="text-sm text-muted-foreground">No hay avances validados</div>}
      <div className="space-y-3 mt-2">
        {approvedList.map((it) => (
          <div key={it.id} className="p-3 border rounded flex justify-between items-center">
            <div>
              <div className="font-medium">{it.scout_name}</div>
              <div className="text-sm text-muted-foreground">{it.description}</div>
            </div>
            {it.image_url && <img src={it.image_url} alt="evidencia" className="max-h-16 object-contain" />}
          </div>
        ))}
      </div>

      <div className="space-y-3">
        {items.map((it) => (
          <div key={it.id} className="p-3 border rounded flex justify-between items-center">
            <div>
              <div className="font-medium">{it.scout_name}</div>
              <div className="text-sm text-muted-foreground">{it.description}</div>
            </div>
            <div className="flex gap-2">
              <Button size="sm" variant="outline" onClick={() => openItem(it)}>Revisar</Button>
            </div>
          </div>
        ))}
      </div>

      <Dialog open={open} onOpenChange={setOpen}>
        <DialogContent className="max-w-lg">
          <DialogHeader>
            <DialogTitle>Revisión de avance</DialogTitle>
          </DialogHeader>
          {selected && (
            <div className="space-y-4">
              <div><strong>Scout:</strong> {selected.scout_name}</div>
              <div><strong>Descripción:</strong> {selected.description}</div>
              {selected.image_url && <img src={selected.image_url} alt="evidencia" className="max-h-48 object-contain" />}
              <div className="flex justify-end gap-2">
                <Button variant="destructive" onClick={() => handleDecision(false)}>Rechazar</Button>
                <Button onClick={() => handleDecision(true)}>Aprobar</Button>
              </div>
            </div>
          )}
        </DialogContent>
      </Dialog>
    </div>
  );
}
