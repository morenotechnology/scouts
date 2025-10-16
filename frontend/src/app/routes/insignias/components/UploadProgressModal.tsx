import { useState } from "react";
import { Dialog, DialogContent, DialogHeader, DialogTitle } from "@/components/ui/dialog";
import { Button } from "@/components/ui";
import { useTenant } from "@/hooks/useTenant";
import type { Insignia } from "@/types/insignia.type";
import { uploadProgress } from "@/api/insigniasApi";
import { toast } from "sonner";

interface Props {
  open: boolean;
  setOpen: (open: boolean) => void;
  insignia: Insignia;
}

export default function UploadProgressModal({ open, setOpen, insignia }: Props) {
  const [submitting, setSubmitting] = useState(false);
  const { tenantId } = useTenant();

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    const form = e.target as HTMLFormElement;
    const formData = new FormData(form);
    formData.append("insignia_id", insignia.id);

    try {
      setSubmitting(true);
      if (!tenantId) throw new Error("Tenant no disponible");
      await uploadProgress(tenantId, formData);
      toast.success("Avance enviado");
      setOpen(false);
    } catch (err) {
      console.error(err);
      toast.error("Error subiendo avance");
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <Dialog open={open} onOpenChange={setOpen}>
      <DialogContent className="max-w-lg">
        <DialogHeader>
          <DialogTitle>Subir avance para {insignia.name}</DialogTitle>
        </DialogHeader>

        <form onSubmit={handleSubmit} className="grid grid-cols-1 gap-4 mt-4">
          <input type="hidden" name="insignia_id" value={insignia.id} />
          {/* Mock helpers: include member_id and scout_name so mock can persist pending entry */}
          <input type="hidden" name="member_id" value="100" />
          <input type="hidden" name="scout_name" value="Usuario Prueba" />

          <label htmlFor="activity_id" className="text-sm">Actividad</label>
          <select id="activity_id" name="activity_id" required className="w-full p-2 border rounded">
            <option value="">Selecciona actividad</option>
            {insignia.activities.map((a) => (
              <option key={a.id} value={a.id}>{a.title}</option>
            ))}
          </select>

          <label htmlFor="description" className="text-sm">Descripción</label>
          <textarea id="description" name="description" className="w-full p-2 border rounded" />

          <label htmlFor="date" className="text-sm">Fecha</label>
          <input id="date" type="date" name="date" required className="w-full p-2 border rounded" />

          <label htmlFor="image" className="text-sm">Imagen (opcional)</label>
          <input id="image" type="file" name="image" accept="image/*" />

          <div className="flex justify-end gap-2">
            <Button variant="outline" onClick={() => setOpen(false)} disabled={submitting}>Cancelar</Button>
            <Button type="submit" variant="primary" disabled={submitting}>{submitting ? 'Subiendo...' : 'Enviar'}</Button>
          </div>
        </form>
      </DialogContent>
    </Dialog>
  );
}
