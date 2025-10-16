import { useState } from "react";
import { useFieldArray, useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { Button } from "@/components/ui";
import { Input } from "@/components/ui/input";
import { Textarea } from "@/components/ui/textarea";
import {
  Form,
  FormControl,
  FormField,
  FormItem,
  FormLabel,
  FormMessage,
} from "@/components/ui/form";
import type { CreateInsigniaDto } from "@/types/insignia.type";
import { useTenant } from "@/hooks/useTenant";
import { createInsignia } from "@/api/insigniasApi";
import { toast } from "sonner";
import { createInsigniaSchema, type CreateInsigniaFormValues } from "@/app/routes/insignias/schemas/createInsignia.schema";

interface Props {
  setOpen: (open: boolean) => void;
  onRefresh?: () => void;
}

export default function CreateInsigniaForm({ setOpen, onRefresh }: Props) {
  const [submitting, setSubmitting] = useState(false);
  const { tenantId } = useTenant();

  const form = useForm<CreateInsigniaFormValues>({
    // zodResolver can infer transformed types; cast to any to satisfy react-hook-form typing
    resolver: zodResolver(createInsigniaSchema) as any,
    defaultValues: { name: "", description: "", requiredActivitiesCount: 0, activities: [] } as CreateInsigniaFormValues,
  });

  const { fields, append, remove } = useFieldArray({ control: form.control, name: "activities" });

  const onSubmit = async (values: CreateInsigniaFormValues) => {
    setSubmitting(true);
    try {
      if (!tenantId) throw new Error("Tenant no disponible");

      const payload: CreateInsigniaDto = {
        name: values.name,
        description: values.description,
        requiredActivitiesCount: values.requiredActivitiesCount,
        activities: values.activities.map((a) => ({ title: a.title, description: a.description })),
      };

      await createInsignia(tenantId, payload);
      toast.success("Insignia creada");
      onRefresh?.();
      setOpen(false);
    } catch (e) {
      console.error(e);
      toast.error("Error creando insignia");
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <Form {...form}>
      <form onSubmit={form.handleSubmit(onSubmit)} className="grid grid-cols-1 gap-4">
        <FormField
          control={form.control}
          name="name"
          render={({ field }) => (
            <FormItem>
              <FormLabel>Nombre</FormLabel>
              <FormControl>
                <Input placeholder="Nombre" {...field} />
              </FormControl>
              <FormMessage />
            </FormItem>
          )}
        />

        <FormField
          control={form.control}
          name="description"
          render={({ field }) => (
            <FormItem>
              <FormLabel>Descripción</FormLabel>
              <FormControl>
                <Textarea placeholder="Descripción" {...field} />
              </FormControl>
              <FormMessage />
            </FormItem>
          )}
        />

        <div>
          <div className="flex items-center justify-between mb-2">
            <label className="text-sm font-medium">Actividades</label>
            {/** Disable add if we've reached requiredActivitiesCount (if > 0) */}
            <Button
              size="sm"
              variant="outline"
              type="button"
              onClick={() => append({ title: "", description: "" })}
              disabled={
                (form.getValues().requiredActivitiesCount ?? 0) > 0 && fields.length >= (form.getValues().requiredActivitiesCount ?? 0)
              }
            >
              Añadir actividad
            </Button>
          </div>

          <div className="space-y-2">
            {fields.map((field, idx) => (
              <div key={field.id} className="grid grid-cols-12 gap-2 items-start">
                <div className="col-span-5">
                  <FormField
                    control={form.control}
                    name={`activities.${idx}.title` as const}
                    render={({ field }) => (
                      <FormItem>
                        <FormControl>
                          <Input placeholder="Título" {...field} />
                        </FormControl>
                        <FormMessage />
                      </FormItem>
                    )}
                  />
                </div>
                <div className="col-span-6">
                  <FormField
                    control={form.control}
                    name={`activities.${idx}.description` as const}
                    render={({ field }) => (
                      <FormItem>
                        <FormControl>
                          <Input placeholder="Descripción (opcional)" {...field} />
                        </FormControl>
                        <FormMessage />
                      </FormItem>
                    )}
                  />
                </div>
                <div className="col-span-1">
                  <Button type="button" size="sm" variant="destructive" onClick={() => remove(idx)}>X</Button>
                </div>
              </div>
            ))}
          </div>
        </div>

        <FormField
          control={form.control}
          name="requiredActivitiesCount"
          render={({ field }) => (
            <FormItem>
              <FormLabel>Actividades requeridas</FormLabel>
              <FormControl>
                <Input
                  type="number"
                  placeholder="Actividades requeridas"
                  {...field as any}
                  onChange={(e: any) => {
                    // Ensure stored value is number (zod coerces but react-hook-form stores string by default)
                    const val = Number(e.target.value);
                    field.onChange(Number.isNaN(val) ? 0 : val);
                  }}
                />
              </FormControl>
              <FormMessage />
            </FormItem>
          )}
        />

        { (form.getValues().requiredActivitiesCount ?? 0) > 0 && fields.length >= (form.getValues().requiredActivitiesCount ?? 0) && (
          <div className="text-sm text-muted-foreground">Has alcanzado el número de actividades requeridas.</div>
        ) }

        <div className="flex justify-end gap-2">
          <Button variant="outline" onClick={() => setOpen(false)} disabled={submitting}>Cancelar</Button>
          <Button type="submit" variant="primary" disabled={submitting}>{submitting ? "Creando..." : "Crear"}</Button>
        </div>
      </form>
    </Form>
  );
}
