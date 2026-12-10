# VEL-ADS-001 · Verificación de Google AdSense

- **Fecha:** 10/12/2026 (America/Panama).
- **Rama:** `vel-ads-001`, creada desde `main` (`b1bc8e9`).
- **Revisión:** registro para Dark.

## Cambio

**Metaetiqueta de verificación.** Se añade en el `<head>` de todas las páginas que genera el sitio, justo después de `viewport`:

```html
<meta name="google-adsense-account" content="ca-pub-2150093744862116">
```

**Dónde está:** en un único sitio, el `layout()` de `scripts/editorial/template.mjs`, con el valor en la constante `ADSENSE_ACCOUNT`. Todas las páginas usan ese layout, así que la etiqueta no puede quedar duplicada.

**Qué no se ha añadido:**
- el script `adsbygoogle`;
- bloques de anuncios;
- `ads.txt`;
- cambios de cabeceras;
- ningún otro recurso de terceros.

**Pruebas nuevas:**
- **`scripts/check-site.mjs` (`test:seo`).** En cada ruta publicada exige:
  - exactamente una metaetiqueta con ese valor;
  - que esté dentro del `<head>`;
  - que no haya ningún script ni referencia publicitaria (`adsbygoogle` o `googlesyndication`).
- **`tests/gaming.test.ts`.** Dos pruebas:
  - el layout genera una sola etiqueta correcta y ningún script publicitario;
  - el middleware de producción deja pasar una petición con el agente `Mediapartners-Google`, el rastreador de AdSense: responde 200, sin `X-Robots-Tag`, y no sustituye `robots.txt`.

## Resultados antes de publicar

| Prueba | Resultado |
|---|---|
| `npm test` | 54 de 54 correctas, 2 nuevas |
| `npm run test:seo`, vista previa | Correcto: 112 rutas |
| `npm run test:seo`, producción (como Cloudflare `main`) | Correcto: 110 rutas |
| Páginas HTML con la etiqueta | Vista previa: 123 de 123. Producción: 121 de 121. Sin duplicados |
| `npm run test:e2e` | Correcto: 112 rutas sin JS, búsqueda, teclado, 410 y 404 |
| Desbordamiento | 0 en 112 rutas a 320, 390, 768 y 1440 px. 0 errores de JS |
| `robots.txt` de producción | `User-agent: *` · `Allow: /` · sitemap |
| Petición local con agente `Mediapartners-Google` | 200 |

## Acceso del rastreador de AdSense

- **`robots.txt` en producción.** Permite todo y no bloquea a `Mediapartners-Google`.
- **Middleware.** En `velixblue.com` no añade `noindex` ni cambia nada según el agente.
- **Vistas previas.** Los dominios de vista previa (`*.pages.dev`) responden con `noindex` y `Disallow: /`, como hasta ahora. AdSense debe verificar `https://velixblue.com/`.

## Incidencias pendientes

1. **No se puede abrir velixblue.com desde el entorno de trabajo.** La comprobación en producción se apoya en el despliegue correcto de Cloudflare Pages sobre el commit fusionado y en la build idéntica verificada en local. Hay que confirmarla desde fuera:
   ```
   curl -s https://velixblue.com/ | grep -c 'google-adsense-account'
   ```
   Debe devolver `1`.
2. **Cabeceras incompatibles con los anuncios.** `public/_headers` aplica `Cross-Origin-Embedder-Policy: require-corp`, que **impedirá cargar los scripts y marcos de AdSense** cuando se activen los anuncios. No afecta a la verificación por metaetiqueta. Hay que revisarlo en la entrega que active los anuncios.
3. **`ads.txt`.** No se ha creado porque no se pidió. Google lo recomienda al empezar a servir anuncios: `google.com, pub-2150093744862116, DIRECT, f08c47fec0942fa0`.
4. **Requisitos pendientes para la aprobación de AdSense**, ya registrados en `docs/vx-launch-001/MONETIZACION_ANALITICA.md`:
   - textos legales sin revisión;
   - correo de contacto sin configurar;
   - plataforma de consentimiento (CMP) para el EEE, el Reino Unido y Suiza.
5. **`www.velixblue.com`.** El middleware solo trata como producción `velixblue.com`. Si `www` sirve el sitio sin redirigir, recibiría `noindex`. Conviene comprobar en Cloudflare que `www` redirige a `velixblue.com`.
