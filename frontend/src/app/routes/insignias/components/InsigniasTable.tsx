import { Table, TableHeader, TableBody, TableRow, TableHead, TableCell } from "@/components/ui/table";
import { Button } from "@/components/ui";
import { useNavigate } from "react-router-dom";
import type { Insignia } from "@/types/insignia.type";
import CreateInsigniaModal from "@/app/routes/insignias/components/CreateInsigniaModal";

export default function InsigniasTable({ insignias = [], onRefresh }: { insignias?: Insignia[]; onRefresh?: () => void }) {
  const navigate = useNavigate();

  const handleView = (id: string) => {
    // Navigate relative to current route to avoid duplicated prefixes
    navigate(`${id}`);
  };

  return (
    <div className="w-full mt-5">
      <div className="flex items-center justify-between py-4">
        <div />
        <CreateInsigniaModal onRefresh={onRefresh} />
      </div>

      <div className="rounded-md border">
        <Table>
          <TableHeader>
            <TableRow>
              <TableHead>Nombre</TableHead>
              <TableHead>Actividades</TableHead>
              <TableHead>Requeridas</TableHead>
              <TableHead>Acciones</TableHead>
            </TableRow>
          </TableHeader>
          <TableBody>
            {insignias.map((ins) => (
              <TableRow key={ins.id}>
                <TableCell>{ins.name}</TableCell>
                <TableCell>{ins.activities?.length ?? 0}</TableCell>
                <TableCell>{ins.requiredActivitiesCount}</TableCell>
                <TableCell>
                  <Button size="sm" variant="outline" onClick={() => handleView(ins.id)}>Ver</Button>
                </TableCell>
              </TableRow>
            ))}
          </TableBody>
        </Table>
      </div>
    </div>
  );
}
