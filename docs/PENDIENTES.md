# Pendientes

Tareas abiertas de SubTrack, ordenadas por prioridad. Los IDs (`ACC-02`, `PRIV-01`…) son reglas de la base KMP;
el detalle y la evidencia están en [`auditorias/2026-11-26-base-kmp.md`](auditorias/2026-11-26-base-kmp.md).
Al cerrar una tarea, bórrala de aquí y anota la decisión en `DECISIONES.md` si hubo que elegir algo.

## Alta: antes del primer build para tienda

- [ ] **Login real** — Probar Google + Firestore con una cuenta real en un dispositivo: el usuario aparece en Authentication, sus datos en `users/{uid}`, y "Eliminar cuenta" borra ambos.
- [ ] **Corregir las páginas legales** — Ya están publicadas, pero dicen solo Google y Android, y prometen recordatorios locales que la app no tiene. Corrección lista en la rama local `fix/subtrack-legal` del repo de Nekodojo.
- [ ] **SEC-03** — Crear la llave de subida con el comando de "Publicación" en `CLAUDE.md`, poner `subtrack.signing.*` en `local.properties`, guardar el respaldo y activar Play App Signing.

### iOS (migración a KMP, 2026-11-26)

- [ ] **Sign in with Apple (clave)** — App ID y proveedor listos (2026-12-01). Falta crear en Apple Developer la clave "Sign in with Apple" y un Services ID, y cargarlos en Firebase (Authentication → Apple → flujo de código OAuth): sin eso no se revoca el token al borrar la cuenta (5.1.1(v)).
- [ ] **Probar en iPhone real** — Login con Google, sincronización, borrar cuenta, compartir CSV, WhatsApp y selector de fotos (en el simulador solo se probó con `-fakeAuth`). Al publicar, poner `6841531102` en `APP_STORE_ID` (`IosExternalActions.kt`).

## Media

- [ ] **GIT-01 / GIT-08 / PUB-16** — Al publicar la 0.1.0: merge de `release/0.1.0` a `master`, tag `v0.1.0` y fecha en el CHANGELOG.

## Baja

- [ ] **PERF-01 (iOS)** — Medir el `.ipa` de Release y el arranque en un iPhone real; Android 0.1.0 ya está en `docs/RENDIMIENTO.md`.
- [ ] **DOC-04** — Aprobar los textos y las láminas de tienda: guion en `docs/tienda/guion.json`, capturas con `.maestro/visual/store.yaml`; se regeneran con la skill `store-screenshots` (las imágenes no van a git).

## Antes de activar una función planeada

- **Pro (pagos):** PAY-01 (Play Billing + RevenueCat), PAY-03 (preguntar por el derecho `premium`), PAY-04 ("Restaurar compras"), PAY-05 (sandbox), PAY-06 (privacidad).
- **Recordatorios locales (opción A, elegida el 2026-12-01; sin prioridad por ahora):** programados en el teléfono, sin servidor; iOS guarda máximo 64, se reprograman al abrir. Devolver la campana de Inicio (próximos cortes y deudas), quitar el ejemplo "Carlos te pagó" del permiso y ajustar los textos legales.
- **Recordatorios (push, opción C, más adelante):** PUSH-01 (FCM), PUSH-03 (canales con nombres claros), PUSH-04 (tocar la notificación abre la pantalla correcta).
- **Referidos (deep links):** DL-01 (App Links verificados con `assetlinks.json` en `nekodojo.app`), DL-02 (URL → ruta testeada; una URL desconocida abre Inicio).

## Pruebas en dispositivo o consola (una sola sesión)

- [ ] Repetir en un teléfono real lo ya probado en emulador con la release: R8, letra 2×, modo avión, 3 botones, tablet en horizontal y negar notificaciones (2026-11-27).
- [ ] TalkBack por el flujo principal y zonas táctiles de 48 dp (A11Y-03, A11Y-04).
- [ ] Play Console: crear la app, Data safety (PUB-10), cuenta de prueba (ACC-05) y Play App Signing (SEC-03). Respuestas listas en [`play-console.md`](play-console.md). Registrar en Firebase el SHA-1 de la llave de subida y el de Play App Signing: hoy solo está el de debug y el login con Google fallaría en release.
