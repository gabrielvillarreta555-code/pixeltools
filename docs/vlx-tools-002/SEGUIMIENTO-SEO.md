# VLX-TOOLS-002 · Registro de seguimiento SEO (días 0, 7, 14 y 30)

Este registro se rellena **después** del despliegue autorizado por el CEO. No contiene previsiones: cada celda se completa con lo observado en su fecha y con la fuente indicada. Si un dato no está disponible, se escribe «sin dato» y el motivo. Nunca se estima.

- Fecha de publicación (día 0): _pendiente de despliegue_
- Commit desplegado: _pendiente_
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
| `verify:live` sin fallos | | `seguimiento/dia-0.json` |
| Sitemap enviado o releído en Search Console | | |
| Inspección y «Solicitar indexación» de `/herramientas` y de las 7 URL recuperadas | | |
| Páginas de videojuegos: muestra de portada, un universo y un artículo con 200 | | |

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
