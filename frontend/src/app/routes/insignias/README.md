Insignias (Front-end)
=====================

Este directorio contiene la implementación front-end del módulo "Insignias" (badges).

Endpoints esperados por el front-end (contrato esperado):

- GET `${import.meta.env.VITE_BACKEND_URL}insignias/{tenantId}` -> lista de insignias
- POST `${import.meta.env.VITE_BACKEND_URL}insignias/{tenantId}` -> crear insignia (body JSON: name, description, requiredActivitiesCount, activities[])
- POST `${import.meta.env.VITE_BACKEND_URL}insignias/progress/{tenantId}` -> subir progreso (FormData: insignia_id, activity_id, description, image)
- GET `${import.meta.env.VITE_BACKEND_URL}insignias/progress/pending` -> (opcional) listar avances pendientes para aprobación
- POST `${import.meta.env.VITE_BACKEND_URL}insignias/progress/decision` -> (opcional) aprobar/rechazar avance

Notas:
- La implementación actual es front-end only. Si los endpoints reales difieren, ajustar `src/api/insigniasApi.ts`.
- CrearInsignia usa validación con Zod en `schemas/createInsignia.schema.ts`.

Modo mock:

- Para acelerar pruebas sin base de datos puedes activar el modo mock poniendo en tu `.env` del frontend:

	VITE_USE_INSIGNIAS_MOCK=true

- Cuando está activado, `src/api/insigniasApi.ts` usará `src/api/insigniasMock.ts` y no hará llamadas a backend.

Ejemplos de lo que se mockea:
- Lista de insignias de ejemplo
- Avances pendientes (para la UI de aprobaciones)
- Decisiones (aprobar/rechazar quita el avance de la lista mock)
- Asignación de insignia (retorna objeto simulado)

