# Pendientes

Tareas abiertas de SubTrack, ordenadas por prioridad. Los IDs (`ACC-02`, `PRIV-01`…) son reglas de la base KMP;
el detalle y la evidencia están en [`auditorias/2026-11-26-base-kmp.md`](auditorias/2026-11-26-base-kmp.md).
Al cerrar una tarea, bórrala de aquí y anota la decisión en `DECISIONES.md` si hubo que elegir algo.

## Alta: antes del primer build para tienda

- [ ] **Login real** — Probar Google + Firestore con una cuenta real en un dispositivo: el usuario aparece en Authentication, sus datos en `users/{uid}`, y "Eliminar cuenta" borra ambos.
- [ ] **Publicar las páginas legales** — Revisar y desplegar la rama `feature/subtrack-app` del repo de Nekodojo (privacidad, términos, soporte, borrado de cuenta y la redirección `/apps/subtrack/download` que comparte "Compartir la app"). Revisar los textos agregados además de los hechos de la app: derechos de la Ley 29733, ley peruana aplicable y uso de WhatsApp.
- [ ] **SEC-03** — Crear la llave de subida con el comando de "Publicación" en `CLAUDE.md`, poner `subtrack.signing.*` en `local.properties`, guardar el respaldo y activar Play App Signing.

- [ ] **Versión mínima (UPD-01)** — Desplegar `firestore.rules` (`firebase deploy --only firestore:rules`) y crear en la consola el documento `config/app` con `minVersionCode` (Android) y `minVersionIos` en `1`. Subirlos fuerza a actualizar a quien tenga una versión menor.

### iOS (migración a KMP, 2026-11-26)

- [ ] **Firebase iOS** — Registrar la app iOS `com.gondroid.subtrack` en el proyecto `subtrack-f4dd3`, bajar `GoogleService-Info.plist` a `iosApp/iosApp/` y poner `TEAM_ID` y `GOOGLE_REVERSED_CLIENT_ID` en `iosApp/Configuration/Secrets.xcconfig`. Sin eso, en iOS el login real y la sincronización no funcionan (la app abre igual).
- [ ] **Sign in with Apple (consolas)** — El código ya está. Falta activar la capacidad "Sign in with Apple" en el App ID `com.gondroid.subtrack` (Apple Developer) y el proveedor Apple en Firebase Auth, y probar entrar y borrar la cuenta en un iPhone.
- [ ] **Probar en iPhone real** — Login con Google, sincronización, borrar cuenta, compartir CSV, WhatsApp y selector de fotos (en el simulador solo se probó con `-fakeAuth`).

## Media

- [ ] **Titular del copyright** — `README.md` (sección License) tiene un TODO: decidir si el titular es una persona o Nekodojo; recién ahí crear el archivo `LICENSE`.
- [ ] **GIT-01 / GIT-08 / PUB-16** — Al publicar la 0.1.0: merge de `release/0.1.0` a `master`, tag `v0.1.0` y fecha en el CHANGELOG.

## Baja

- [ ] **PERF-01 (iOS)** — Medir el `.ipa` de Release y el arranque en un iPhone real; Android 0.1.0 ya está en `docs/RENDIMIENTO.md`.
- [ ] **DOC-04** — Capturas de tienda con la skill `store-screenshots` al preparar la ficha; el ícono de 512 px para Play está en `docs/brand/subtrack-icon-512.png`.

## Antes de activar una función planeada

- **Pro (pagos):** PAY-01 (Play Billing + RevenueCat), PAY-03 (preguntar por el derecho `premium`), PAY-04 ("Restaurar compras"), PAY-05 (sandbox), PAY-06 (privacidad).
- **Recordatorios (push):** PUSH-01 (FCM), PUSH-03 (canales con nombres claros), PUSH-04 (tocar la notificación abre la pantalla correcta).
- **Referidos (deep links):** DL-01 (App Links verificados con `assetlinks.json` en `subtrack.app`), DL-02 (URL → ruta testeada; una URL desconocida abre Inicio).

## Pruebas en dispositivo o consola (una sola sesión)

- [ ] Repetir en un teléfono real lo ya probado en emulador con la release: R8, letra 2×, modo avión, 3 botones, tablet en horizontal y negar notificaciones (2026-11-27).
- [ ] TalkBack por el flujo principal y zonas táctiles de 48 dp (A11Y-03, A11Y-04).
- [ ] Confirmar quién controla `subtrack.app` y si `/download` redirige por `User-Agent` (AJU-04).
- [ ] Play Console: Data safety (PUB-10), cuenta de prueba para la revisión (ACC-05) y Play App Signing (SEC-03).
