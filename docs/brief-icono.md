# Brief: ícono y estilo de SubTrack

Para proponer el ícono de la app (Android e iOS) y cualquier pieza de marca. Todo lo de aquí sale del
código o de `DESIGN_TOKENS.md`; lo que no está decidido se marca como **abierto**.

## La app

- **Qué es:** SubTrack organiza suscripciones personales y compartidas (Netflix, Spotify, YouTube Premium, ChatGPT…). El admin de una cuenta compartida cobra a cada miembro con mensajes de WhatsApp que la app escribe por él.
- **Qué no es:** no procesa pagos ni mueve dinero; solo coordina.
- **Para quién:** Latinoamérica, Perú primero (S/ PEN), en español por defecto (inglés también). Gente de 20 a 40 años que comparte cuentas con amigos o familia y pierde la cuenta de quién pagó.
- **Referente:** Splitwise, pero enfocado solo en suscripciones.
- **Diferenciador:** la cobranza por WhatsApp y que no toca dinero.
- **Modelo:** freemium (Free hasta 2 compartidas; Pro ilimitado + estadísticas).
- **Plataformas:** Android (minSdk 24) e iPhone (iOS 16+), una sola base en Kotlin Multiplatform.
- **Nombre:** `SubTrack`. Versión 0.1.0, todavía sin publicar.
- **Estudio:** Nekodojo (las páginas legales viven en `nekodojo.app/apps/subtrack`). **Abierto:** si el ícono debe guiñar a la marca Nekodojo.

## Personalidad visual (de `DESIGN_TOKENS.md`)

- **Dark-first premium:** negros reales, no grises. Estética tipo Apple Card.
- **Los números son protagonistas:** los montos son el contenido principal.
- **Poco adorno:** sin bordes pesados ni sombras fuertes; la profundidad sale del color y la jerarquía.
- **Moderna e interactiva:** microanimaciones sutiles (spring, shimmer, pulse).
- La app **solo tiene tema oscuro**; en iOS está forzado (`UIUserInterfaceStyle = Dark`).

## Paletas

### Fondos (de más oscuro a más claro)

| Token | Hex | Uso |
|---|---|---|
| `bg_page` | `#050506` | Fondo externo, onboarding |
| `bg_app` | `#0A0A0C` | Fondo principal |
| `bg_surface` | `#131316` | Cards, filas |
| `bg_sheet` | `#18181C` | Hojas inferiores |
| `bg_surface_hi` | `#1A1A1E` | Pressed |
| `bg_surface_el` | `#242428` | Elementos elevados |

### Texto

| Token | Hex |
|---|---|
| `text_primary` | `#F5F5F7` |
| `text_secondary` | `#9A9AA3` |
| `text_tertiary` | `#8A8A93` |

### Acentos (todos pasan WCAG AA sobre los fondos; `ContrastTest` lo verifica)

| Token | Hex | Significado en la app |
|---|---|---|
| `accent_green` | `#32D74B` | **Color de marca de facto**: el punto de "SubTrack.", éxito, pagado, admin, CTA principal |
| `accent_blue` | `#409CFF` | Links, info, miembro |
| `accent_amber` | `#FFB340` | Pendiente, Pro |
| `accent_red` | `#FF6961` | Vencido, destructivo |
| `accent_purple` | `#DA8FFF` | Personal |
| `accent_pink` | `#FF6482` | Alertas especiales |
| `accent_cyan` | `#64D2FF` | Decorativo |

Variantes profundas que ya existen en `Color.kt` (útiles para sombras o degradados del ícono):
`AccentGreenDeep #1FA838`, `AccentGreenDark #1A7A28`, `AccentBlueDark #0040CC`, `AccentCyanDark #0090CC`,
`AccentPurpleDeep #7048E8`, `AccentPurpleDark #7B2FBE`, `AccentAmberDeep #FF9500`, `AccentAmberDark #CC7A00`.

### Degradado de marca que ya usa la app

`accent_green #32D74B → accent_blue #409CFF`, a 135°. Aparece en el mosaico del candado del onboarding
(pantalla "Crea tu cuenta"). Los "valores" del onboarding usan azul `#409CFF → #64D2FF`.

### Paletas objetivo para el ícono

Candidatas armadas solo con tokens existentes; cualquiera respeta la regla de no inventar colores.

| Paleta | Colores | Carácter |
|---|---|---|
| **1 · Negro + verde** | `#050506` fondo, `#F5F5F7` figura, `#32D74B` acento | Sobria, premium, igual al logo de adentro |
| **2 · Verde a azul** | `#32D74B → #409CFF`, figura `#FFFFFF` | La más visible en la cuadrícula de apps y en la tienda |
| **3 · Verde sólido** | `#32D74B` fondo, `#0A0A0C` figura, `#1A7A28` sombra | Directa, se lee bien en chico |
| **4 · Azul a cian** | `#409CFF → #64D2FF`, figura `#FFFFFF` | Fresca, se aleja del verde de WhatsApp |

**Cuidado con el verde.** `#32D74B` está cerca del verde de WhatsApp (`#25D366`) y de Spotify (`#1DB954`), dos apps
que el usuario tendrá al lado en el teléfono, y WhatsApp es justamente con la que la app trabaja. Un ícono verde
sólido puede confundirse con ellas en la pantalla de inicio. Las paletas 1 y 4 evitan ese choque.

## Tipografía

| Familia | Uso | Pesos en la app |
|---|---|---|
| **Space Grotesk** | Display: títulos, montos grandes, el logo | 700 (600 en filas) |
| **Geist** | Texto | 400–500 |
| **JetBrains Mono** | Etiquetas en MAYÚSCULAS con mucho espaciado, montos compactos | 500–600 |

Las tres son de Google Fonts (licencia OFL) y están dentro de la app en `composeApp/src/commonMain/composeResources/font/`.

## Lo que ya hace de logo

- **Wordmark:** `SubTrack` en Space Grotesk 700, `#F5F5F7`, seguido de un **punto verde** `#32D74B`
  (`SubTrack.`). Aparece en la parte de arriba de "Crea tu cuenta".
- **Mosaico del onboarding:** cuadrado redondeado con el degradado verde a azul y un candado blanco (ícono de
  Material `Lock`). Es decorativo, no es un logo.
- **Ícono actual (opción D, elegida el 2026-11-27):** un nodo verde `#32D74B` que se reparte en dos nodos blancos
  `#F5F5F7` sobre `#050506`: una suscripción compartida entre varias personas. Maestro en
  [`docs/brand/subtrack-icon.svg`](brand/subtrack-icon.svg) y la versión de 512 px para Play en
  `docs/brand/subtrack-icon-512.png`; instalado en `androidApp/src/main/res` (adaptativo con capa monocroma) y en
  `iosApp/iosApp/Assets.xcassets/AppIcon.appiconset`.

## Formas y estilo

- **Radios:** 6, 8, 10, 12, 14, 18, 24 y 32 dp; los mosaicos y cards grandes usan 18–24 dp. Las formas son suaves, sin esquinas vivas.
- **Íconos de la app:** Material Icons Outlined (Rounded en pestañas activas), trazo fino.
- **Sombras:** casi ninguna; si hay, un brillo del color del acento (ej. el mosaico del onboarding).
- **Evitar:** emojis como ícono, el logo de algún servicio (Netflix, Spotify…) o dinero/monedas/tarjetas de crédito, porque la app no maneja pagos.

## Requisitos técnicos del ícono

**iOS** (`iosApp/iosApp/Assets.xcassets/AppIcon.appiconset/`)
- Un PNG de 1024×1024, sin transparencia ni esquinas redondeadas: iOS aplica la máscara.
- iOS 18+ también admite variantes oscura y tintada; conviene prever que la figura funcione en un solo color.

**Android** (`androidApp/src/main/res/`)
- Ícono adaptativo: capa de fondo + capa de figura de 108×108 dp. Solo el círculo central de **66 dp** es zona segura; el sistema recorta en círculo, cuadrado redondeado o gota según el teléfono.
- Capa **monocroma** (Android 13+, íconos temáticos): la figura en un solo color, sin fondo.
- Los PNG `mipmap-*` para Android 7 (minSdk 24) se generan desde las capas.
- Para Play Store: un PNG de 512×512.

**Las dos:** tiene que leerse a 29–48 pt / 48 dp; nada de texto largo, solo una letra o un símbolo.

## Opciones ya propuestas (punto de partida, no decididas)

| Opción | Idea | Paleta |
|---|---|---|
| **A · Monograma "S."** | La inicial del wordmark con su punto verde | 1 |
| **B · Degradado** | El mosaico del onboarding con una "S" blanca | 2 |
| **C · Tarjetas apiladas** | Dos suscripciones una sobre otra | 3 |

La opción A era la recomendada por conectar con la app abierta, con el riesgo de que se pierda sobre fondos de
pantalla negros. Falta explorar: símbolos de "compartir" o "dividir", un guiño a la cobranza (burbuja de chat) sin
copiar a WhatsApp, y la paleta 4.

## Decisiones abiertas

1. Paleta del ícono (1 a 4, u otra con tokens existentes).
2. Letra o símbolo.
3. Si lleva un guiño a Nekodojo.
4. Si el ícono nuevo cambia también el wordmark o el mosaico del onboarding (por ahora no).
