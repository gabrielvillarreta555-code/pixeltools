# VX-LAUNCH-001 · Informe final

28/11/2026. Rama `ccr-5f89ba93-g9yb0j`, PR #21. **Sin fusionar ni desplegar**, a la espera de la autorización del CEO.

## Estado real frente a los objetivos

| Objetivo | Estado | Detalle |
|---|---|---|
| 60 artículos | **42 en producción**, 8 retenidos y 1 en borrador | 50 publicables en la vista previa. Faltan la revisión humana de los 8 y 10 piezas nuevas (`CALENDARIO_DICIEMBRE.md`) |
| Inventario visual completo | Parcial | 9 imágenes IA y 2 recursos oficiales de Supercell integrados. El resto, con portada de texto (no bloquea la publicación). Faltan imágenes de juegos (prompts en `docs/vx-media-002-politica/PROMPTS.md`) |
| 1.000 visitas orgánicas al mes | **Sin datos** | No hay acceso a Search Console ni a la analítica. Es un objetivo, no una previsión |
| 30 publicaciones en redes | Plan completo | `REDES_SOCIALES.md`. No hay cuentas creadas |
| Listo para monetizar | **No todavía** | El bloqueo principal son los textos legales en borrador. Ver `MONETIZACION_ANALITICA.md` |

## Qué se hizo

1. **Consolidación editorial** de los 42 artículos de producción:
   - títulos de 60 caracteres o menos;
   - 9 descripciones ajustadas a 160;
   - relacionados completados en 10 artículos;
   - enlaces y fuentes verificados por tests.
2. **SEO técnico:**
   - datos estructurados WebSite y Organization en la portada;
   - orden de encabezados corregido (accesibilidad 100);
   - sitemap, robots y canonical revisados;
   - retenidos excluidos y comprobados.
3. **Calidad móvil:** 0 desbordamientos a 320, 390, 768 y 1440 px en las 60 rutas de producción y las 68 de vista previa.
4. **Investigación de diciembre:** 8 eventos clasificados como confirmados o no confirmados, con fuente, y un calendario de 18 piezas. Sin volúmenes inventados.
5. **Documentación:** `RETENIDOS.md`, `AUDITORIA_TECNICA_SEO.md`, `MONETIZACION_ANALITICA.md`, `REDES_SOCIALES.md` y `CALENDARIO_DICIEMBRE.md`.

## Evidencias

- **Tests:** `npm test` (48 de 48), `npm run test:seo` (vista previa, producción y borradores) y `npm run test:e2e`, todos correctos.
- **Lighthouse en local, laboratorio:**
  - rendimiento 99–100;
  - accesibilidad 100;
  - prácticas recomendadas 100;
  - LCP 1,4–1,8 s, CLS 0, TBT 0–10 ms.
- **Capturas** a 390 y 1440 px en `capturas/`.

## Lo que no se ha podido hacer (y por qué)

| Pendiente | Motivo |
|---|---|
| **Cloudflare Web Analytics** | Hay que activarlo en el panel. `test:analytics` no se puede ejecutar porque velixblue.com está bloqueado en este entorno |
| Search Console, Trends y PageSpeed (datos de campo) | Sin acceso o bloqueados en la red del entorno |
| Revisión humana de 31–37 y 40 | Requiere que una persona confirme unas 22 citas |
| Safari, Firefox, dispositivos reales y Lighthouse sobre el dominio real | No ejecutados |

## Recomendaciones, por orden

1. **Revisar los 8 retenidos** (`RETENIDOS.md`, una sesión) y autorizar el despliegue del PR #21. Producción pasaría a 50 artículos.
2. **Activar Web Analytics y verificar Search Console** el mismo día del despliegue, y enviar el sitemap.
3. **Revisión legal** de privacidad, términos y cookies, antes de AdSense.
4. **Publicar 10 piezas del calendario** con fuente oficial, para llegar a 60.
5. **Crear las cuentas sociales**, si el CEO lo autoriza, y empezar por las piezas 1, 2, 5, 12 y 26 (la 26 caduca el 05/12).
6. **Afiliados:** solo después de las guías de compra con precios observados.
