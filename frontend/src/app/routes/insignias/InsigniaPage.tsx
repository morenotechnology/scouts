import { useEffect, useState } from "react";
import { useParams } from "react-router-dom";
import { getInsigniasByTenant } from "@/api/insigniasApi";
import { useTenant } from "@/hooks/useTenant";
import { Loader2 } from "lucide-react";
import InsigniaDetail from "@/app/routes/insignias/components/InsigniaDetail";
import type { Insignia } from "@/types/insignia.type";
import { toast } from "sonner";

export default function InsigniaPage() {
  const { id } = useParams();
  const { tenantId } = useTenant();
  const [insignia, setInsignia] = useState<Insignia | null>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const load = async () => {
      try {
        if (!tenantId) return;
        const items = await getInsigniasByTenant(tenantId);
        const found = items.find((i) => i.id === id) || null;
        setInsignia(found);
      } catch (err) {
        console.error(err);
        toast.error("Error cargando insignia");
      } finally {
        setLoading(false);
      }
    };
    load();
  }, [id, tenantId]);

  if (loading) return <div className="flex items-center justify-center"><Loader2 className="animate-spin" /></div>;
  if (!insignia) return <div>No se encontró la insignia.</div>;

  return <InsigniaDetail insignia={insignia} />;
}
