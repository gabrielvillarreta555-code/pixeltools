# VLX-TOOLS-002 — Cabeceras de seguridad

## Ahora (anuncios desactivados): sin cambios

`public/_headers` mantiene para todo el sitio:
- COOP `same-origin`;
- COEP `require-corp`;
- CORP `same-origin`;
- `nosniff`;
- `Referrer-Policy`;
- `Permissions-Policy`.

Las herramientas funcionan con ellas. Todo lo que cargan (módulos, worker y datos de OCR en `/motor/ocr/`) es del mismo origen. La prueba e2e lo confirmó con `wrangler pages dev`: ninguna petición salió a otro origen.

## Cuando se activen los anuncios (requiere orden del CEO)

La documentación de Google Publisher Tag indica que COEP `require-corp` es incompatible con los anuncios, y `credentialless` no resuelve los iframes de anuncios (VLX-TOOLS-001 §5). Plan:

1. Quitar COEP **solo en las rutas con anuncios** mediante reglas de ruta en `_headers`, manteniendo el resto de cabeceras.
2. Las herramientas ya no dependen de `crossOriginIsolated`: ni Canvas, ni pdf-lib, ni Tesseract en modo de un hilo lo necesitan. El único motor que lo aprovechaba era ONNX (eliminar fondo), que sigue retirado.
3. Revisar la política de contenido si se añade una CSP: los anuncios necesitan los dominios de Google indicados en su documentación oficial, que habría que leer en ese momento.
4. Volver a ejecutar `npm run test:seo`, las dos pruebas e2e y una prueba de red en un preview antes de pasar a producción.
