# Vélix — estado permanente

Actualizado: 2026-12-15. Dirección vigente: **VX-STR-001 · Gaming & Tecnología** (aprobada con modificaciones por el CEO el 27/11/2026), con la **Enmienda 01** (videojuegos, tecnología y herramientas digitales gratuitas; aprobada el 15/12/2026).

## Dirección y autorización

- Vélix evoluciona hacia una plataforma de videojuegos y tecnología que ayuda a jugar mejor y a elegir qué comprar. La tecnología siempre se relaciona con videojuegos.
- Documentos rectores: `docs/vx-str-001/RESOLUCION.md` (decisiones, reglas y plan de entregas) y `docs/vx-str-001/INFORME.md` (auditoría, arquitectura, fuentes y costes).
- Autorizado: preparar entregas pequeñas en ramas independientes, con pruebas y revisión. **No autorizado:** fusionar ni desplegar sin aprobación del CEO (incluido el PR #17), instalar CMS, añadir cuentas ni contratar servicios de pago.
- **VX-RD-001:** no se ha recibido; no está en el repositorio. Se archivará sin cambios en `docs/vx-rd-001/` cuando se proporcione el original.

## VLX-TOOLS-002 · Vélix Herramientas (aprobada por el CEO el 15/12/2026)

PR desde `claude/velix-herramientas` con la Enmienda 01 a VX-STR-001 (`docs/vx-str-001/ENMIENDA-01.md`): videojuegos, tecnología y herramientas digitales gratuitas. Contenido:

- Recupera `/herramientas` y las 7 URL originales.
- Añade 10 URL nuevas y 6 guías verificadas de forma asistida e independiente.
- Los archivos se procesan en el navegador, sin subirlos.
- Anuncios desactivados; etiqueta de AdSense intacta.

El CEO autorizó la fusión del PR #31 y el despliegue el 15/12/2026. **Lanzado:** fusión `cbaa911` a las 11:03:37 UTC; despliegue de Cloudflare Pages terminado a las 11:04:32 UTC; verificado en velixblue.com (134 URL con 200, las 8 herramientas funcionando y anuncios desactivados). No empezar herramientas nuevas hasta que el CEO confirme esta versión. Seguimiento: `verify:live` y seguimiento SEO a los 7, 14 y 30 días (`docs/vlx-tools-002/SEGUIMIENTO-SEO.md`). Registro para Dark: `projects/vlx-tools-002/REGISTRO.md`.

## VX-EXP-001 · Diez universos nuevos (02/12/2026)

Autorizado por el CEO con integración en `main` y publicación. Resident Evil, Assassin's Creed, Red Dead Redemption, Battlefield, Counter-Strike 2, Valorant, EA Sports FC, The Elder Scrolls, God of War y Call of Duty (PC y consolas): temas completos y bandeja editorial `editorial/pendientes/` con `npm run editorial:check` e `editorial:import`. Se publicarán con su primer artículo (sin relleno). Imágenes: solo Valorant tiene arte oficial con permiso comprobado; los demás, portada de texto. Detalle en `docs/vx-exp-001/INFORME.md`.

## Sitio en `main` (último merge verificado: `3aee488`, PR #20)

- 30 artículos sobre 6 juegos (GTA VI, Free Fire, Clash Royale, Minecraft, Fortnite, Roblox); secciones Noticias, Videojuegos, Actualizaciones, Estrategias y Guías.
- Las ocho herramientas de imagen y `/herramientas` están retiradas con HTTP 410 (VX-003). Recuperación: etiqueta `vx-003-before-gaming` (`fa39de5`). No se reutiliza `/herramientas`.
- Imágenes: solo dos obras oficiales de Clash Royale (Supercell Fan Kit). Las portadas IA de VX-003 están retiradas.
- Infraestructura: Cloudflare Pages (build `npm run build`, salida `dist`, Pages Functions). Solo velixblue.com es indexable.

## Entrega en curso

**E1 · rama `vx-str-001-entrega-1`** (sin fusionar):

- `/rendimiento/` agrupa los artículos 04, 05 y 07 sin cambiar sus URLs.
- `/tecnologia/` tiene estructura y reglas, pero no se publica hasta tener su primer artículo verificado.
- Validador nuevo: comparativas, guías de compra, precios con mercado y fecha, y declaración de pruebas.
- Menú, documentación y política de imágenes actualizados.

Validación de E1 ejecutada en este entorno: `npm test` (37), build y `test:seo` en preview y en la matriz de producción, y e2e en Chromium con Wrangler Pages (47 rutas, 410/404, 30 capturas en `docs/vx-str-001/capturas`). **No ejecutado:** Firefox (no instalado en el entorno), Safari, dispositivos reales, Lighthouse.

Siguiente entrega, E2: fichas de requisitos y verificador. Bloqueada hasta que se puedan leer en directo las fuentes oficiales (epicgames.com, roblox.com, garena.com, minecraft.net, supercell.com). La red del entorno actual no alcanza esos dominios.

**VX-ED-004 · rama `vx-ed-004`** (antes `vx-ed-003-tecnologia`; sobre E1, sin fusionar). Renumeración aprobada el 27/11/2026:

- 10 artículos en **borrador** (31–40) para `/rendimiento/` y `/tecnologia/`. Se conservan; no se crean artículos nuevos por ahora.
- Banco de 150 preguntas, registro de fuentes, 20 prioridades, metodologías de experimento e informe en `docs/vx-ed-004/`.
- **Verificación pendiente:** 32 fuentes y 9 afirmaciones sin fuente, listadas en `docs/vx-ed-004/VERIFICACION.md` (y `verificacion.csv`) para verificarlas con el equipo. Solo se pueden leer directamente `developer.android.com` y `developer.apple.com` desde este entorno.
- **Ronda 1 de verificación (consulta asistida mediante ChatGPT, 27/11/2026; incorporada el 28/11):** 33 y 34 quedan listos para revisión editorial; 31, 32 y 36 corregidos. Registro en `docs/vx-ed-004/VERIFICACION.md` §6. Toda consulta asistida está pendiente de revisión humana.
- **28/11 (ronda 2):** 33, 34, 35, 36, 37 y 39 preparados (`published` en la rama: 36 artículos y 54 rutas; fusionar equivale a publicarlos). Antes de fusionar, hace falta la revisión humana de sus fuentes asistidas (VERIFICACION.md §7 y §8). 31, 32, 38 y 40 siguen en borrador; sus fuentes pendientes están en §8. La portada muestra el bloque «Rendimiento y tecnología».
- Recomendaciones de compra pendientes hasta tener precios verificables. Experimentos físicos y herramientas nuevas, pospuestos.
- Vista previa de borradores con `INCLUDE_DRAFTS=1`; diagramas con bloques `flujo`.

**VX-ED-005 · rama `vx-ed-004`** (sin fusionar). Detalle en `docs/vx-ed-005/INFORME.md`:

- 51 artículos en total: 30 originales, 20 de Tecnología y Rendimiento publicables (31–37 y 39–51) y 1 borrador (38).
- **Producción protegida:** los artículos con fuentes de consulta asistida (31–37 y 40) se excluyen automáticamente del build indexable hasta su revisión humana (`"humanReview": "done"`). Fusionar hoy publicaría 42 artículos (los 30 originales, el 39 y del 41 al 51).
- Guías de compra por presupuesto: pendientes, porque no hay precios observables desde el entorno.

**VX-MEDIA-001** (rama `vx-ed-004`): primer lote de 10 imágenes IA recibido. 4 integradas (portadas de 28, 36, 44 y 47) y 6 no asignadas por no corresponder con ningún artículo o por la estética. Ver `docs/vx-media-001/PROCEDENCIA.md`.

## Políticas vigentes

- Imágenes (política VX-MEDIA-002, 28/11/2026): fotografías reales, recursos oficiales e ilustraciones IA, que pueden incluir personajes, marcas y logotipos pertinentes. Siempre identificadas en su pie y registradas con su procedencia; nunca presentadas como capturas oficiales, filtraciones, pruebas ni fotografías auténticas.
- Datos: especificaciones oficiales y fuentes independientes verificables. Sin especificaciones, precios, FPS, rendimiento ni volúmenes de búsqueda inventados. Cumplir requisitos ≠ rendimiento garantizado.
- Precios: siempre con mercado y fecha. No afirmar pruebas de dispositivos no realizadas.
- Comparadores interactivos y recomendadores automatizados: pospuestos. Los artículos de comparación y compra sí están permitidos.

## Pendientes conocidos

- Cloudflare Web Analytics observado en producción y sin resolver (`npm run test:analytics`). No ocultarlo.
- Sin acceso a Search Console; no hay mediciones de demanda ni garantía de indexación.
- Mercado de referencia de precios por decidir (bloquea las guías de compra).
- Textos legales pendientes de revisión jurídica y de los datos del responsable; correo de contacto sin configurar.
- PR #17 (documentación de Vélix 2.0) abierto y sin fusionar.

## Historial

- **Vélix 2.0** (16/11/2026, PR #15/#16): consultas de juegos en HTML estático junto a las herramientas de imagen. Su investigación sigue en `VELIX_2_0_INVESTIGACION.md` y su validación en `VELIX_2_0_VALIDACION.md`, como referencia histórica.
- **VX-003** (25/11/2026, PR #18): Vélix Gaming y retirada de las herramientas. Documentación en `docs/vx-003/`.
- **VX-ED-002/003** (25/11/2026, PR #19/#20): ampliación a 30 artículos (`docs/VX-ED-003.md`).
- **VX-STR-001** (27/11/2026): informe y resolución de la línea Gaming & Tecnología.

El detalle anterior de este archivo puede consultarse en Git (`git show 3aee488:docs/VELIX_ESTADO.md`).
