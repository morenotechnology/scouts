import { useState } from "react";
import { Button } from "@/components/ui";
import { Dialog, DialogContent, DialogHeader, DialogTitle, DialogTrigger } from "@/components/ui/dialog";
import CreateInsigniaForm from "@/app/routes/insignias/components/CreateInsigniaForm";
import { Plus } from "lucide-react";
import { useRoleContext } from "@/hooks/useRoleContext";

export default function CreateInsigniaModal({ onRefresh }: { onRefresh?: () => void }) {
  const [open, setOpen] = useState(false);
  const { currentUserRole } = useRoleContext();

  // Allow ADMIN_GRUPO, SCOUTER and ACUDIENTE (temporal) to create insignias for testing
  if (!(currentUserRole === "ADMIN_GRUPO" || currentUserRole === "SCOUTER" || currentUserRole === "ACUDIENTE")) return null;

  return (
    <Dialog open={open} onOpenChange={setOpen} modal>
      <DialogTrigger asChild>
        <Button className="bg-primary text-white h-7" size="sm">
          <Plus className="mr-2" /> Crear Insignia
        </Button>
      </DialogTrigger>
      <DialogContent className="max-w-2xl">
        <DialogHeader>
          <DialogTitle className="text-2xl text-primary">Crear Insignia</DialogTitle>
        </DialogHeader>
        <CreateInsigniaForm setOpen={setOpen} onRefresh={onRefresh} />
      </DialogContent>
    </Dialog>
  );
}
