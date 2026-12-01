# Play Console: respuestas para la ficha

Borrador para copiar en Play Console. Sale del código (`FirestoreSync`, manifiesto, `PrivacyInfo.xcprivacy`); si la app
cambia qué datos guarda, actualiza este archivo, el formulario y la política de privacidad.

## Crear la app

Nombre `SubTrack` · Español (Latinoamérica) · App · Gratis · `com.gondroid.subtrack`

## Seguridad de los datos (PUB-10)

- ¿Recopila o comparte datos?: **recopila**; **no comparte** con terceros (Firebase es proveedor de servicio).
- Cifrado en tránsito: **sí**. ¿Se puede pedir el borrado?: **sí**, en la app y en `https://nekodojo.app/apps/subtrack/delete-account`.
- Creación de cuenta: **OAuth** (Google).

| Tipo de dato | Qué es en SubTrack | Obligatorio | Finalidad |
|---|---|---|---|
| Nombre | El del usuario (Google) y el de los miembros que escribe | Sí | Funciones de la app, administración de la cuenta |
| Correo electrónico | El de la cuenta de Google | Sí | Administración de la cuenta |
| IDs de usuario | UID de Firebase | Sí | Funciones de la app, administración de la cuenta |
| Número de teléfono | El de los miembros y el de Yape/Plin | Opcional | Funciones de la app |
| Info. de pago del usuario | Banco y CCI que el usuario escribe para que le paguen | Opcional | Funciones de la app |
| Otra información financiera | Suscripciones, montos y registros de pago | Opcional | Funciones de la app |
| Otro contenido del usuario | Plantillas de mensaje | Opcional | Funciones de la app |

No recopila ubicación, contactos del teléfono, archivos, actividad, diagnósticos ni ID de publicidad. Ningún dato es
efímero ni se usa para publicidad o analítica.

## Contenido de la app

- Anuncios: **no**. ID de publicidad: **no**. App de noticias, salud o gobierno: **no**.
- Funciones financieras: **ninguna**; no procesa pagos, préstamos ni transferencias, solo coordina quién debe qué.
- Público: 18+ (recomendado). Política de privacidad: `https://nekodojo.app/apps/subtrack/privacy`
- Clasificación: utilidad; sin violencia, sexo, apuestas ni contenido compartido públicamente.

## Acceso para la revisión (ACC-05)

Toda la app está detrás del login con Google. Hace falta una cuenta de Google de prueba, sin verificación en dos pasos,
con una suscripción compartida ya creada. Crearla y pegar sus datos solo en Play Console, nunca en el repo.
