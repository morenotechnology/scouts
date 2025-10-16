import { useEffect, useState, useCallback } from "react";
import type { Insignia } from "@/types/insignia.type";
import { Loader2 } from "lucide-react";
import InsigniasTable from "./components/InsigniasTable";
import { Link } from "react-router-dom";
import { useRoleContext } from "@/hooks/useRoleContext";
import { useTenant } from "@/hooks/useTenant";
import { toast } from "sonner";
import { getInsigniasByTenant } from "@/api/insigniasApi";

export default function Insignias() {
  const [insignias, setInsignias] = useState<Insignia[]>([]);
  const [loading, setLoading] = useState(true);
  const { tenantId } = useTenant();

  const fetchInsignias = useCallback(async () => {
    try {
      if (!tenantId) return;
      const items = await getInsigniasByTenant(tenantId);
      setInsignias(items || []);
    } catch (error) {
      console.error(error);
      toast.error("Error cargando insignias");
    } finally {
      setLoading(false);
    }
  }, [tenantId]);

  useEffect(() => {
    fetchInsignias();
  }, [fetchInsignias]);

  return (
    <div>
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-3xl font-bold">Insignias</h1>
          <p className="text-muted-foreground">Gestiona las insignias del grupo</p>
        </div>
      </div>

      <div className="flex items-center justify-end mb-4">
        {(() => {
          const { currentUserRole } = useRoleContext();
          // Mostrar enlace para administradores de grupo y scouters
          return (currentUserRole === "ADMIN_GRUPO" || currentUserRole === "SCOUTER") ? (
            <Link to="/app/insignias/approvals" className="text-sm text-primary underline">Revisar avances pendientes</Link>
          ) : null;
        })()}
      </div>

      <InsigniasTable insignias={insignias} onRefresh={fetchInsignias} />

      {loading && (
        <div className="flex items-center justify-center">
          <Loader2 className="w-4 h-4 animate-spin" />
        </div>
      )}
    </div>
  );
}
