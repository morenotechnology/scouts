import { z } from "zod";

export const createInsigniaSchema = z
  .object({
    name: z.string().min(1, { message: "El nombre es requerido" }),
    description: z.string().optional(),
    // coercing string->number because form inputs return strings
    requiredActivitiesCount: z.coerce
      .number()
      .min(0, { message: "Debe indicar el número de actividades requeridas" }),
    activities: z
      .array(
        z.object({
          title: z.string().min(1, { message: "El título de la actividad es requerido" }),
          description: z.string().optional(),
        })
      )
      .min(0),
  })
  .superRefine((data, ctx) => {
    // Si se especifica requiredActivitiesCount, asegurarse que el número de actividades
    // no exceda el número requerido. Permitir menor o igual (se puede completar más tarde).
    const req = data.requiredActivitiesCount;
    if (typeof req === 'number' && Array.isArray(data.activities)) {
      if (data.activities.length > req) {
        ctx.addIssue({
          code: z.ZodIssueCode.custom,
          path: ['activities'],
          message: `Número de actividades (${data.activities.length}) excede las requeridas (${req})`,
        });
      }
    }
  });

export type CreateInsigniaFormValues = z.infer<typeof createInsigniaSchema>;
