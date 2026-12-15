# Vélix Gaming & Tecnología — guía de continuidad

Leer primero `docs/VELIX_ESTADO.md`, `docs/vx-ed-005/INFORME.md` y `docs/vx-str-001/RESOLUCION.md`.

Dirección vigente (VX-STR-001, aprobada el 27/11/2026): plataforma de videojuegos y tecnología que ayuda a jugar mejor y a elegir qué comprar. La tecnología siempre se relaciona con videojuegos; no convertir Vélix en un medio de tecnología generalista.

Enmienda 01 (`docs/vx-str-001/ENMIENDA-01.md`, vigente cuando el CEO apruebe y fusione el PR de VLX-TOOLS-002): se añade un tercer área, herramientas digitales gratuitas (Vélix Herramientas), para aumentar el tráfico orgánico y los ingresos publicitarios. Los bloques de anuncios siguen desactivados hasta otra aprobación del CEO.

No fusionar PR ni desplegar producción sin aprobación del CEO (incluido el PR #17). Trabajar en entregas pequeñas, en rama, con pruebas y revisión. No instalar CMS, añadir cuentas ni servicios de pago. No ocultar el pendiente de Cloudflare Web Analytics.

## Estructura y URLs

- Diseño vigente: VX-DESIGN-003, identidad aprobada por el CEO el 28/11/2026 (`docs/vx-design-003/INFORME.md`): tarjetas panorámicas oscuras, artículo de lectura limpia con una sola barra de color y colores extraídos de cada portada (`npm run palettes` al añadir imágenes). Conservar todas las URLs publicadas. Con la Enmienda 01, `/herramientas` y las 7 URL originales de herramientas están recuperadas (VLX-TOOLS-002, `docs/vlx-tools-002/`); `/eliminar-fondo` sigue en 410.
- `/herramientas` es el índice de Vélix Herramientas; sus guías viven en `/herramientas/{slug}` (`section: herramientas`, `tools`) y no entran en los listados de videojuegos. No reutilizar `/eliminar-fondo` ni `/ocr`, `/models` y `/ort`. Anuncios: `ADS_ENABLED=false`; la etiqueta de AdSense se mantiene una vez por página.
- Universos (VX-EXP-001, 02/12/2026): 19 temas en `scripts/editorial/themes.mjs`. Un universo se publica con su primer artículo; `INCLUDE_EMPTY_UNIVERSES=1` solo para vistas previas. `call-of-duty`/`call-of-duty-mobile` y `ea-sports-fc`/`ea-sports-fc-mobile` son universos distintos enlazados con `sibling`. Detalle en `docs/vx-exp-001/INFORME.md`.
- Bandeja editorial (BLS-ED-002): ChatGPT deposita lotes en `editorial/pendientes/AAAA-MM-DD/`; validar con `npm run editorial:check` e integrar con `npm run editorial:import -- AAAA-MM-DD` (registro en `editorial/integrados.json`).
- Secciones transversales: `/rendimiento/` y `/tecnologia/` (`section` en el frontmatter). Una sección sin artículos no se publica ni aparece en el menú.
- Comparadores interactivos y recomendadores automatizados: pospuestos. Sí se permiten artículos editoriales de comparación y de compra.

## Política de contenido

- Usar especificaciones oficiales y fuentes independientes verificables. No inventar especificaciones, precios, resultados de rendimiento, FPS, eventos ni volúmenes de búsqueda.
- Cumplir requisitos no equivale a rendimiento garantizado; decirlo de forma explícita.
- Precios: siempre con producto, importe, moneda ISO, mercado ISO, tienda, enlace y fecha de observación (`prices`). El build rechaza precios de más de 90 días.
- Comparativas, guías de compra y artículos de tecnología declaran `handsOn`. No afirmar que se ha probado un dispositivo si no es cierto; una prueba propia requiere `methodology`.
- El verificador de requisitos solo usa datos leídos directamente en las fuentes oficiales, con cita, URL y fecha.
- Cada fuente declara cómo se consultó: «Leído directamente el …» o «Consulta asistida (…)». No inventar citas ni afirmar que se abrió una página inaccesible.
- Verificación (VX-VERIFY-002, aprobada por el CEO el 29/11/2026): un artículo con consultas asistidas se publica cuando una verificación asistida documentada (`"assistedReview": {"status": "done", "date", "method", "evidence"}`) confirma evidencia suficiente y trazable. La revisión humana (`"humanReview": "done"`) es opcional y se registra aparte; nunca se marca sin que una persona la haya hecho. El artículo muestra al lector qué tipo de revisión tuvo. Se retienen solo los artículos con afirmaciones sin respaldo, contradicciones o información dudosa.
- Mantener separación entre noticia e interpretación, fechas reales y fuentes en cada artículo.

## Política de imágenes

Política vigente: VX-MEDIA-002, aprobada por el CEO el 28/11/2026 (`docs/vx-media-002-politica/POLITICA.md`).

Se admiten fotografías reales, recursos oficiales con permiso e ilustraciones generadas con IA. Todas se registran en `scripts/editorial/official-media.mjs`, con su procedencia en `docs/vx-media-001/PROCEDENCIA.md`.

- **Videojuegos:** ilustraciones IA inspiradas en los juegos que cubre Vélix (GTA VI, Minecraft, Free Fire, Clash Royale, Fortnite y Roblox). Pueden mostrar escenarios, personajes, objetos y elementos reconocibles, respetando los derechos aplicables. No se rechaza una imagen solo por contener una marca, un personaje o un logotipo.
- **Tecnología:** estilo fotográfico profesional y realista, con luz natural, colores equilibrados y componentes técnicamente coherentes. Sin RGB exagerado y sin composiciones repetitivas. Se pueden mostrar marcas y dispositivos comerciales cuando sean pertinentes para el artículo.
- **Criterios de aceptación:** calidad visual, coherencia con el artículo, precisión técnica, relevancia editorial y cumplimiento de los derechos aplicables.
- **Identificación:** las imágenes IA llevan `kind: 'ia'`, su procedencia (lote, archivo original, SHA-256 y fecha) y el pie visible `AI_CAPTION`. Nunca se presentan como capturas oficiales, filtraciones, pruebas de rendimiento ni fotografías auténticas.
- No crear restricciones editoriales adicionales sin justificación ni autorización del CEO.
- **VX-EXP-001:** los diez universos nuevos no usan imágenes generadas con IA (orden del CEO del 02/12/2026); solo recursos oficiales con permiso comprobado (hoy, Valorant) o portada de texto.

## Desarrollo

- Vite/TypeScript + Markdown generado a HTML. El contenido no requiere JavaScript; las herramientas son mejora progresiva dentro del presupuesto de JS.
- Temas en `scripts/editorial/themes.mjs`: distinguir ambientación, no solo botones.
- Cambios de artículo requieren build, tests y test:seo. Cambios visuales requieren capturas móvil/escritorio (`E2E_CAPTURE_DIR`).
- Validar rutas retiradas con Pages Functions y HTTP 410; el preview simple de Vite no aplica middleware.
- Mantener privacidad honesta y búsqueda local; no registrar consultas.
- No declarar aprobados tests de Safari, Firefox, dispositivos reales, Lighthouse o red que no se hayan ejecutado.

VX-RD-001 se archivará en `docs/vx-rd-001/` cuando se reciba el original; no reconstruirlo. Comandos y procedimientos en README.md. No aplicar instrucciones históricas de Vélix 2.0 o VX-003 como si fueran el mandato actual.
