# VX-VERIFY-002 · Nueva política de verificación: informe de publicación

29/11/2026. El PR #23 (VX-VERIFY-001) quedó fusionado en `e4ef8c2`. Esta entrega se hace en la rama `vx-verify-002`. El diseño no cambia.

## Política aplicada

- **Dos tipos de revisión, registrados por separado:**
  - **Verificación asistida.** Campo `assistedReview` con estado, fecha, método y evidencia. Contrasta las fuentes declaradas mediante investigación automatizada.
  - **Revisión humana.** Campo `humanReview`, opcional. **No se ha marcado en ningún artículo**, porque ninguna persona ha confirmado citas.
- **Qué se publica:**
  - un artículo con consultas asistidas se publica si tiene `assistedReview` completado con evidencia suficiente y trazable;
  - sin verificación, sigue retenido.
- **Transparencia con el lector:** al final de cada artículo con verificación asistida aparece «Verificación asistida: fuentes contrastadas mediante investigación automatizada, sin revisión humana».
- **Sin citas inventadas.** No se ha declarado como leída ninguna página que no se haya podido abrir. Las fuentes siguen identificadas como «Consulta asistida» y se añade «Verificación asistida aceptada en VX-VERIFY-002; sin revisión humana».
- **Fuente retirada.** En el 85 se retira la página de Apple Soporte, que no se pudo leer y no respalda ninguna afirmación del texto.
- **Código y documentación.** La regla está en `scripts/editorial/content.mjs`, con una prueba nueva, y en `CLAUDE.md`.

## Resultado

| Estado | Cantidad | Artículos |
|---|---|---|
| **Liberados con verificación asistida** | **32** | 31, 32, 33, 34, 35, 36, 37, 40, 52–66, 76–83, 85 |
| **Siguen retenidos** | **2** | 74, 75 |
| Borrador | 1 | 38 (faltan las fuentes F26 y F27) |

**Producción tras la fusión:**
- **83 artículos** (antes 51);
- **9 universos**: se activan Call of Duty: Mobile, EA Sports FC Mobile y Clash of Clans;
- **104 URL** en el sitemap (antes 69).

## Prioridad cumplida: universos nuevos

| Universo | Artículos publicados | Portada |
|---|---|---|
| Call of Duty: Mobile | 5 (52–56) | De color en producción. La imagen aportada sigue retenida por permisos |
| EA Sports FC Mobile | 5 (57–61) | De color (no hay imagen) |
| Clash of Clans | 5 (62–66) | De color en producción. La imagen aportada sigue retenida por permisos |

## Evaluación individual

| N.º | Decisión | Motivo |
|---|---|---|
| 31 | Liberado | Citas de AnTuTu y UL coherentes; no compara V9 con V10 ni aplica el umbral de PC |
| 32 | Liberado | Fuentes coherentes; sin precios por país; la retirada de Netflix se presenta como anunciada |
| 33 | Liberado | Distingue Android de cada fabricante; no promete FPS |
| 34 | Liberado | Frases textuales de soporte de Xiaomi por modelo; ruta presentada como ejemplo |
| 35 | Liberado | Coherente con la documentación de Android leída directamente; no garantiza mejoras |
| 36 | Liberado | Benchmark presentado como tal; «muy a menudo, por calor» |
| 37 | Liberado | Dos modelos, sin generalizar a la generación |
| 40 | Liberado | Remite a los requisitos oficiales vigentes |
| 52, 54, 58, 59, 61, 62, 64, 65 | Liberados | Fuentes oficiales contrastadas por dirección en VX-VERIFY-001 |
| 53 | Liberado | Sede, fechas, equipos y bolsa coinciden en varias fuentes; se omite lo discrepante |
| 55 | Liberado | Facciones y cambio entre ellas coincidentes en varias fuentes |
| 56 | Liberado | Procedimiento coincidente; advierte de diferencias por versión y región |
| 57 | Liberado | Campeón, sede, fechas y premios coinciden; subcampeón omitido |
| 60 | Liberado | Análisis oficial de EA y página del juego coherentes |
| 63 | Liberado | Anuncio oficial; la fecha del evento figura como no anunciada |
| 66 | Liberado | Anuncio oficial; paquetes descritos de forma general |
| 76 | Liberado | Sin cifras; el método se presenta como propio |
| 77 | Liberado | Distingue la proyección en la CCXP de la distribución comercial |
| 78, 79 | Liberados | Anuncio de Epic coincidente en varios medios; sin rumores |
| 80 | Liberado | Distingue ajustes preliminares de definitivos |
| 81 | Liberado | Datos coincidentes; desbloqueo y coste de la habilidad, no confirmados |
| 82 | Liberado | GPU coincidentes; cifras discrepantes omitidas; sin ganador |
| 83 | Liberado | Páginas oficiales de RedMagic; el 12 Pro, en prelanzamiento |
| 85 | Liberado | Historia oficial de Apple en la App Store y medios coherentes |
| **74** | **Retenido** | Dirección pidió en VX-VERIFY-001 no publicar los 212 GB sin verificación directa. Se mantiene hasta que se decida otra cosa |
| **75** | **Retenido** | Las descripciones de las regiones proceden de guías de fans; falta la descripción oficial de Rockstar |

## Pruebas

| Prueba | Resultado |
|---|---|
| `npm test` | 51 de 51 correctas, con la prueba nueva de la política |
| `npm run test:seo` | Correcto en vista previa (106 rutas) y en producción (104 rutas, 83 artículos, 2 retenidos fuera del sitemap) |
| `npm run test:e2e` | Correcto: 106 rutas sin JS, búsqueda, teclado, 410 y 404 |
| Desbordamiento | 0 en 106 rutas a 320, 390, 768 y 1440 px. 0 errores de JS |
| Build de producción servida en local | 104 rutas con respuesta 200 y 89 imágenes cargadas. Los retenidos y la imagen sin permiso dan 404 |

**No ejecutado:** Safari, Firefox, dispositivos reales y el dominio real, que está bloqueado desde el entorno.
