# VX-STR-001 · Enmienda 01 — Videojuegos, tecnología y herramientas digitales gratuitas

Estado: **APROBADA por el CEO el 15/12/2026** («Autorizo formalmente la nueva dirección estratégica de Vélix Blue: videojuegos, tecnología y herramientas digitales gratuitas. Procede con la fusión del PR #31 y el despliegue en producción.»). Vigente desde la fusión del PR #31.

Fecha de la propuesta: 15/12/2026. Origen: encargo «BLUE LAB STUDIOS — Vélix Herramientas» y la orden de preparar el PR y la actualización de VX-STR-001.

## Dirección propuesta

Vélix pasa a tener tres áreas: **videojuegos**, **tecnología** y **herramientas digitales gratuitas**. El objetivo declarado es aumentar el tráfico orgánico y generar ingresos publicitarios. Sin previsiones de tráfico ni de ingresos: los resultados se medirán con `docs/vlx-tools-002/SEGUIMIENTO-SEO.md`.

La regla de que la tecnología se relaciona con videojuegos se mantiene para los artículos de tecnología. Las herramientas son un área propia: utilidades de imagen, PDF y texto que funcionan en el navegador, sin subir archivos.

## Decisiones de RESOLUCION.md que cambian

| N.º | Decisión vigente | Cambio propuesto |
|---|---|---|
| 4 | No reutilizar `/herramientas/`; sigue en 410 y `test:seo` falla si aparece una ruta `/herramientas*` | Se recuperan `/herramientas` y las 7 URL originales con su contenido: `/comprimir-imagen`, `/convertir-imagen`, `/redimensionar-imagen`, `/recortar-imagen`, `/quitar-metadatos`, `/extraer-texto` y `/imagenes-a-pdf`. Se añaden 10 URL nuevas y las guías en `/herramientas/{slug}`. **`/eliminar-fondo` sigue en 410** (evaluación en `docs/vlx-tools-002/EVALUACION.md`). `test:seo` exige ahora que las 8 URL recuperadas estén en el sitemap de producción, sean indexables y no figuren como retiradas. |

El resto de decisiones no cambia: política de contenido, VX-VERIFY-002, imágenes VX-MEDIA-002, nada de CMS, cuentas ni servicios de pago, y no ocultar el pendiente de Cloudflare Web Analytics.

## Condiciones que acompañan la enmienda

1. Bloques publicitarios **desactivados** (`ADS_ENABLED=false`, y `adSlot()` falla si se activa). Activarlos requiere otra aprobación del CEO, un CMP certificado por Google para el EEE, el Reino Unido y Suiza, y revisar la cabecera `Cross-Origin-Embedder-Policy: require-corp`, que bloquearía los scripts de AdSense.
2. La etiqueta de verificación de AdSense (`ca-pub-2150093744862116`) se mantiene una vez en cada página, sin scripts publicitarios. Lo comprueba `test:seo`.
3. Las páginas de videojuegos se conservan sin cambios de URL. Las guías de herramientas no aparecen en los listados de videojuegos.
4. El APK de Blue Pixel Studio es interno y no se distribuye en el sitio.
5. Tras el despliegue, se ejecuta `verify:live` contra velixblue.com y se rellena el registro de seguimiento a los 7, 14 y 30 días.

## Documentos que se actualizan con la aprobación

- `docs/vx-str-001/RESOLUCION.md`: nota en la decisión 4.
- `CLAUDE.md`: dirección y reglas de `/herramientas`.
- `docs/VELIX_ESTADO.md`: estado del sitio y entrega.

## Aprobación

| Campo | Valor |
|---|---|
| Aprobado por | CEO de Blue Lab Studios |
| Fecha | 15/12/2026 |
| PR fusionado | pixeltools#31 (commit de fusión en `docs/VELIX_ESTADO.md` y en el registro de Dark) |
