# VLX-TOOLS-002 — Consentimiento de AdSense y espacios publicitarios (desactivados)

## Estado

- `scripts/editorial/ads.mjs`: `ADS_ENABLED = false`. Con `enabled: true`, `adSlot()` **lanza un error** a propósito, para que nadie active los anuncios por accidente.
- No hay ningún script publicitario: `check-site` rechaza `adsbygoogle`/`googlesyndication`. Sigue solo la metaetiqueta de verificación VEL-ADS-001.
- `ADS_PREVIEW=1`, solo en builds no indexables, muestra marcadores vacíos con la etiqueta «Publicidad», para revisar la maqueta. Está prohibido en producción y el build falla si se intenta.

## Espacios previstos

| Id | Ubicación | Regla |
|---|---|---|
| `herramienta-contenido` | Tras «Cómo usarla» | Nunca dentro del bloque de la herramienta ni junto a sus botones de elegir o descargar. Hay una prueba automatizada que lo comprueba. |
| `herramienta-final` | Al final, tras los enlaces relacionados | — |
| `herramientas-indice` | En el índice, entre las guías y «Próximamente» | — |

No se colocarán anuncios en las páginas 404 y 410, ni en páginas sin contenido propio o en construcción, de acuerdo con las políticas del programa citadas en VLX-TOOLS-001.

## Consentimiento (gratuito)

Se usará **«Privacidad y mensajes» de Google AdSense** (mensaje para las normativas europeas), una plataforma de gestión del consentimiento certificada por Google y sin coste. No hay que instalar una CMP de terceros ni contratar servicios de pago.

Pasos el día de la activación. Los hace el titular de la cuenta en el panel de AdSense; nada se ha hecho todavía:
1. En «Privacidad y mensajes», crear el mensaje para las normativas europeas (EEE, Reino Unido y Suiza), en español, con el enlace a `/privacidad`.
2. Elegir las opciones de consentimiento: aceptar, rechazar y gestionar opciones.
3. Publicar el mensaje y añadir al sitio un enlace permanente para revisar el consentimiento.
4. Con la orden del CEO, cambiar `ADS_ENABLED`, insertar el código de AdSense, aplicar el cambio de cabeceras (`CABECERAS.md`) y actualizar la política de privacidad.
5. Verificar en un preview: mensaje visible desde una IP o un perfil del EEE, ningún anuncio personalizado antes del consentimiento, `test:seo` y pruebas e2e.

## Política de privacidad

Actualizada en el build (`/privacidad`):
- los archivos de las herramientas no se suben;
- el OCR descarga el motor desde el mismo sitio;
- hoy no hay anuncios, y si se activan, se avisará antes y se pedirá consentimiento.

El pendiente de Cloudflare Web Analytics se mantiene visible. Sigue siendo un **borrador pendiente de revisión jurídica**.
