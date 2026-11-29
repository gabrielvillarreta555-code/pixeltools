# VX-LAUNCH-001 · Auditoría técnica y SEO

28/11/2026. Rama `ccr-5f89ba93-g9yb0j` (PR #21).

## Alcance y límites

Todo se midió sobre la **build local**: `SITE_URL=https://velixblue.com npm run build`, servida con Wrangler Pages.

**No se midió:**
- **velixblue.com real:** la red del entorno bloquea el dominio, pages.dev y PageSpeed Insights.
- **Datos de campo (CrUX):** no hay acceso.
- **Safari, Firefox y dispositivos reales:** no se han probado.

## Fase 1 · Consolidación editorial (42 artículos en producción)

| Revisión | Resultado | Acción |
|---|---|---|
| `<title>` de más de 60 caracteres | Muchos superaban 60 al añadir « \| Vélix Gaming» | Se añade la marca solo si cabe (`seoTitle`) |
| Meta descripción de más de 160 caracteres | 10 casos | 9 recortadas. La del 20 se rehízo |
| Relacionados en producción | 10 artículos quedaban con un único relacionado al retirar los retenidos | Completados (02, 06, 11, 12, 15, 16, 39, 41, 48 y 50) |
| Enlaces internos rotos | 0 (lo comprueba `test:seo`) | — |
| Enlaces a artículos retenidos | Se eliminan en la build de producción | Verificado |
| Fuentes sin declaración de acceso | 0 (hay un test que lo exige) | — |
| Fechas `publishedAt` y `reviewedAt` | Reales y en formato ISO | — |
| Canibalización | Similitud máxima de título y descripción: Jaccard 0,40, por debajo del umbral de duplicado | Sin fusiones |

## Fase 3 · Optimización técnica

| Elemento | Estado |
|---|---|
| `robots.txt` | En producción: `Allow: /` y la ruta del sitemap. Las builds de vista previa no son indexables, y el middleware añade `noindex` en hosts distintos de velixblue.com |
| `sitemap.xml` | 60 URL en producción, sin retenidos ni borradores |
| `canonical` | En todas las páginas, con la URL absoluta de velixblue.com |
| Datos estructurados | Article y BreadcrumbList en los artículos. **Nuevo en la portada:** WebSite y Organization (Blue Lab Studios) |
| Encabezados | Corregido el salto de h1 a h3 en la portada, los universos y los listados. Se añaden h2 visualmente ocultos («Destacados», «Artículos») |
| Imágenes | WebP de 480, 960 y 1600 px con `srcset`, `width` y `height`, y `alt` descriptivo. Las de IA llevan pie visible |
| Rutas retiradas | `/herramientas` y sus subrutas devuelven HTTP 410 (Pages Functions, comprobado en e2e) |

## Fase 6 · Pruebas

| Prueba | Resultado |
|---|---|
| `npm test` (vitest) | 48 de 48 correctas |
| `npm run test:seo` | Correcto en los modos de vista previa, producción y borradores |
| `npm run test:e2e` (Playwright y Wrangler) | Correcto: 68 rutas y 50 artículos en vista previa |
| Ancho a 320, 390, 768 y 1440 px | 0 desbordamientos en vista previa (68 rutas) y en producción (60 rutas). 0 errores de consola |
| Retenidos en producción | 404, y ausentes del sitemap y de los enlaces |

### Lighthouse 12.2.1 (móvil simulado, laboratorio)

Medido en la portada, `/tecnologia/`, `/noticias/` y artículos de muestra, sobre la build de producción en local.

| Métrica | Resultado |
|---|---|
| Rendimiento | 99–100 |
| Accesibilidad | 100 en la portada, `/tecnologia/` y `/noticias/`, tras corregir el orden de encabezados (antes 98) |
| Prácticas recomendadas | 100 |
| SEO | 69, **solo** por el `noindex` que el middleware aplica en localhost. En velixblue.com no se aplica |
| LCP | 1,4–1,8 s |
| CLS | 0 |
| TBT | 0–10 ms |
| FCP | 1,0–1,1 s |

**Son datos de laboratorio, no Core Web Vitals de campo.** Los datos reales llegarán con Search Console (informe de Core Web Vitals) cuando haya tráfico suficiente.

## Capturas

En `capturas/`, a 390 y 1440 px:
- portada;
- `/juegos/`;
- `/rendimiento/`;
- `/tecnologia/`;
- `/juegos/free-fire/`;
- `/noticias/`.

Se tomaron de la build de producción.
