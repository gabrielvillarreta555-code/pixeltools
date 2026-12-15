# VLX-TOOLS-002 · Registro de seguimiento SEO (días 0, 7, 14 y 30)

Este registro se rellena **después** del despliegue autorizado por el CEO. No contiene previsiones: cada celda se completa con lo observado en su fecha y con la fuente indicada. Si un dato no está disponible, se escribe «sin dato» y el motivo. Nunca se estima.

- Aprobación del CEO: 15/12/2026 (dirección estratégica, fusión del PR #31 y despliegue).
- Fusión del PR #31: 15/12/2026 11:03:37 UTC, commit `cbaa911`.
- Despliegue en producción (Cloudflare Pages, check «Cloudflare Pages» del commit `cbaa911`): empezó a las 11:03:39 UTC y terminó con éxito a las 11:04:32 UTC. **Día 0 = 15/12/2026.**
- Commit desplegado: `cbaa911`.
- Línea base anterior al despliegue: `seguimiento/linea-base-antes-del-despliegue.json`, del 15/12/2026. Ese día las 8 URL recuperadas devolvían 410 con `X-Robots-Tag: noindex`, las 10 URL nuevas devolvían 404, el sitemap tenía 110 URL y la etiqueta de AdSense estaba presente en la portada.

## Fuentes y método

| Dato | Fuente | Cómo |
|---|---|---|
| Estado HTTP, robots, canonical, presencia en el sitemap, etiqueta de AdSense, ausencia de scripts y bloques de anuncios | velixblue.com | `NODE_USE_ENV_PROXY=1 npm run verify:live -- --json docs/vlx-tools-002/seguimiento/dia-N.json` (en este entorno, la variable hace que Node use el proxy) |
| Estado de indexación por URL | Google Search Console › Inspección de URLs | Lo hace una persona con acceso a la propiedad. Claude no tiene cuenta ni acceso. |
| Páginas indexadas y no indexadas, y motivo | Search Console › Páginas | Ídem. |
| Impresiones, clics, CTR y posición media de las URL de herramientas | Search Console › Rendimiento, filtro de página que contiene la URL | Ídem. Se anotan las cifras exactas del periodo. |
| Lectura del sitemap | Search Console › Sitemaps | Ídem. |
| Visitas | Cloudflare Web Analytics | **Pendiente de activar** (no se oculta: sigue sin configurarse). |
| Ingresos | — | No aplica: los bloques publicitarios siguen desactivados (`ADS_ENABLED=false`). |

URL objeto del seguimiento: `/herramientas`, las 7 URL originales recuperadas, las 10 nuevas (4 conversiones y 6 redes sociales) y las 6 guías de `/herramientas/{slug}`. `/eliminar-fondo` debe seguir devolviendo 410.

## Día 0 · verificación inmediata tras el despliegue

| Comprobación | Resultado | Evidencia |
|---|---|---|
| `verify:live` sin fallos | **OK** a las 11:04:57 UTC: 24 URL de herramientas y guías con 200, indexables, canonical correcto, en el sitemap, etiqueta de AdSense una vez, sin scripts ni bloques de anuncios; `/eliminar-fondo` con 410. A las 11:04:37 la guía de YouTube dio un 404 pasajero mientras se propagaba el despliegue; a los pocos segundos respondía 200. | `seguimiento/dia-0.json` |
| Sitemap | **134 URL**, todas con 200, sin `noindex` ni `X-Robots-Tag`, con la etiqueta de AdSense una vez por página y sin scripts ni bloques de anuncios | `seguimiento/dia-0-sitemap.json` |
| Herramientas funcionando en velixblue.com | **OK** (Playwright con Chromium, 11:08 UTC): los 8 motores con archivos reales (metadatos, compresión a 100 KB, 4 conversiones + ZIP, YouTube y Twitch, recorte, PDF y OCR «Hola desde Velix Herramientas»), sin envíos de datos y 18 páginas a 390 y 1440 px sin desbordamiento | `seguimiento/dia-0-e2e.json` |
| Videojuegos sin cambios | Las 110 URL del sitemap anterior (build de `main` antes de la fusión, `7bb9d1f`) siguen en el sitemap en vivo y responden 200; las 24 URL nuevas son todas de herramientas | comparación de sitemaps |
| Cloudflare Web Analytics | Cloudflare inyecta en producción su beacon (`static.cloudflareinsights.com`) en la portada y en las herramientas. No lo añade este despliegue: es el pendiente que ya se observó en noviembre y que la página de privacidad mantiene visible. La prueba lo permite de forma explícita (`E2E_ALLOW_CF_ANALYTICS=1`). | — |
| Sitemap enviado o releído en Search Console | _Lo hace una persona con acceso_ | |
| Inspección y «Solicitar indexación» de `/herramientas` y de las 7 URL recuperadas | _Lo hace una persona con acceso_ | |
| Prueba en el teléfono del CEO | _Pendiente_ | |

## Día 7 (fecha: ____)

| URL o grupo | Indexada (Inspección) | Impresiones | Clics | Posición media | Notas |
|---|---|---|---|---|---|
| /herramientas | | | | | |
| 7 URL recuperadas | | | | | |
| 10 URL nuevas | | | | | |
| 6 guías | | | | | |
| /eliminar-fondo (410) | debe salir del índice | — | — | — | |

## Día 14 (fecha: ____)

Misma tabla que el día 7. Se añade «Páginas › No indexadas» con el motivo de cada URL de herramientas que aparezca, por ejemplo «Rastreada: actualmente sin indexar».

## Día 30 (fecha: ____)

Misma tabla. Además:

- Comparación del día 30 con los días 7 y 14, solo con las cifras anotadas.
- Decisión que se propone al CEO, sin previsiones: mantener, mejorar o reescribir las páginas con impresiones y sin clics, y si procede abrir la decisión de activar anuncios (requiere consentimiento con CMP certificado, revisión de COEP y aprobación del CEO; ver `CONSENTIMIENTO-Y-ANUNCIOS.md`).

## Recordatorios

Cuando el CEO apruebe y se despliegue, se pueden programar en Claude tareas a 7, 14 y 30 días que ejecuten `verify:live` y abran este registro. Los datos de Search Console los aporta siempre una persona con acceso.
