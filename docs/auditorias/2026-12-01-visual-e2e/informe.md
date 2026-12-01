# Auditoría visual y de E2E — 2026-12-01

iPhone 17 (simulador, iOS 27.2) con teclado en pantalla. Onboarding en **Release**; lo que va después del login en Debug
con `fakeAuth`. Evidencia: capturas, videos por fotogramas y flujos de Maestro. No se probó en iPhone real ni con
VoiceOver. El cuadro describe el estado **antes** de los arreglos; ver "Resultado" al final.

## Hallazgos

| # | Severidad | Problema | Causa | Dónde |
|---|---|---|---|---|
| 1 | **Crítico** | El teclado numérico tapa "Continuar"/"Crear" y no se puede cerrar: el toque cae en una tecla y 45 pasa a 458 | Ningún `imePadding`, `clearFocus`, `imeAction` ni `keyboardActions` en la app; el teclado decimal de iOS no trae tecla de cierre | `DetailsStep`, `SplitStep`, `CreateSubscriptionScreen` |
| 2 | **Crítico** | La búsqueda pierde letras: "Netflix" queda "Nx" (iOS y Android, 3 de 3 en iOS) | El texto del campo pasa por `debounce(250)`; cada tecla escribe sobre un valor viejo | `SubscriptionListViewModel:46`, `PeopleViewModel:47` |
| 3 | **Alto** | Cambiar de pestaña: el indicador se mueve y el contenido queda quieto unos 400-500 ms antes de deslizarse (medido en Debug) | `NavHost` usa las transiciones de fábrica, que en iOS deslizan también entre pestañas | `SubTrackNavHost` |
| 4 | **Alto** | Abrir un detalle: la barra desaparece de golpe, el "+" salta hacia abajo y destella el esqueleto | El `padding` del Scaffold cambia antes de la transición y cada pantalla nace en `Loading` | `App.kt` (MainApp), ViewModels |
| 5 | **Alto** | "Continuar con Apple" aparece de golpe cuando ya terminó la transición | Vista nativa (`UIKitView`) dentro de un `AnimatedContent` | `OnboardingFlow`, `PlatformUi.ios` |
| 6 | **Alto** | La pantalla de permiso y el onboarding prometen avisos ("3 días antes") y detectar duplicadas | La app no programa ninguna notificación; la detección de duplicadas está por confirmar | `NotificationsPermissionScreen`, strings |
| 7 | **Medio** | "Nunca pagues de más": las tarjetas saltan al aparecer la siguiente | `AnimatedVisibility` agranda la columna centrada | `ValueInsightsScreen` |
| 8 | **Medio** | Las animaciones internas empiezan durante el deslizamiento; flotación con pausas bruscas | Sus `delay` corren desde la composición; `delayMillis` se repite en cada vuelta | `ValueShareScreen`, `OnboardingAnimations` |
| 9 | **Medio** | Permiso de avisos (Android): las tarjetas de ejemplo se enciman y el texto no se lee | Superposición de las tarjetas | `NotificationsPermissionScreen` |
| 10 | **Medio** | Franja negra entre la hoja "Agregar miembro" y el teclado | El teclado empuja la hoja entera | `MembersStep` |
| 11 | **Medio** | El punto de "SubTrack." cae en otra línea en "Crea tu cuenta" | Layout del wordmark | `AuthOnboardingScreen` |
| 12 | **Medio** | Filtros de Suscripciones bajos para tocar; el "+" tapa montos; la pantalla no tiene título | — | `SubscriptionListScreen` |
| 13 | **Medio** | "3 · S/ 13.73 c/u", pero cada miembro debe 10.98; "Puntual —" en la hoja y 33 % en el historial | Dos cálculos (o datos demo): por confirmar | Detalle admin, historial |
| 14 | **Medio** | Editar perfil dice "Gestionado por tu cuenta de Google" también con Apple (por código) | Texto fijo | `EditProfileScreen` |
| 15 | **Medio** | El monto solo acepta punto: con la región en coma (España, Argentina…) no se pueden escribir decimales (por código) | Filtro de caracteres | `DetailsStep:147`, `SplitStep` |
| 16 | **Medio** | El campo del monto no tiene etiqueta para VoiceOver/TalkBack | `BasicTextField` sin semántica | `DetailsStep`, `SplitStep` |

![Teclado y búsqueda](teclado-y-busqueda.png)
![Pestañas: el indicador cambia y el contenido espera (un cuadro cada 100 ms)](pestanas.png)
![Abrir un detalle (un cuadro cada 100 ms)](transicion.png)
![Botón de Apple que aparece tarde](boton-apple.png)

## Por qué Maestro daba 7/7

1. En iOS el teclado en pantalla nunca se abría: Maestro escribía como teclado físico. (Corregido en `run.sh`.)
2. Los flujos esquivaban el problema: "Usar sugerido", `hideKeyboard`, pasos `optional`.
3. Comprueban el estado final, no el camino: una animación fea o una espera de medio segundo pasa igual.
4. Solo Debug con login simulado; Release y el login real quedaban fuera.
5. Los toques por coordenadas dan falsos verdes.

## Flujos nuevos

`keyboard_wizard`, `keyboard_dismiss` y `keyboard_search`. Fallan hoy en iOS por los hallazgos 1 y 2: son la prueba de
que el arreglo funciona. En Android las coordenadas del monto no coinciden: hasta tener etiqueta (hallazgo 16), los dos
primeros solo valen en iOS.

## Resultado

Corregidos los 16, más los que aparecieron al arreglarlos:

| Encontrado por | Problema | Arreglo |
|---|---|---|
| `edit_alias` | Editar el alias de cobro no hacía nada: lo escrito se descartaba | El borrador no estaba en el `combine` |
| Lectura del código | Dividir por porcentaje no dejaba crear | Exigía 100 % sin contar la parte del admin |
| Lectura del código | Monto fijo: el campo se reformateaba en cada tecla | Texto propio mientras se escribe |
| Video en Release | La primera visita a Perfil congelaba ~320 ms | La fuente de emojis se carga en el arranque |
| iPhone SE y letra grande | Montos, pestañas y filtros partidos | Dos líneas y autoajuste |

Sobre el hallazgo 12: los filtros ya reservaban 48 dp de zona táctil; solo faltaba el título.

Los avisos (hallazgo 6) quedaron anunciados como "próximamente". Sigue abierto si conviene pedir el permiso antes de
que exista la función.
