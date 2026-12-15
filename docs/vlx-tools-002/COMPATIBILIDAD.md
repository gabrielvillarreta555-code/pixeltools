# VLX-TOOLS-002 · Rendimiento móvil y compatibilidad de navegadores

Fecha: 15/12/2026. Todo se midió en Chromium (`/opt/pw-browsers/chromium`) sobre `wrangler pages dev dist` (build de vista previa). **No se ha ejecutado** Firefox (no está instalado en el entorno), Safari, iOS, dispositivos reales, red real ni Lighthouse sobre velixblue.com.

## Lighthouse 12.8.2 de laboratorio (emulación móvil por defecto: Moto G Power, CPU ×4, red 4G lenta simulada)

| Página | Rendimiento | Accesibilidad | Buenas prácticas | FCP | LCP | TBT | CLS |
|---|---|---|---|---|---|---|---|
| / | 99 | 100 | 100 | 1.0 s | 2.2 s | 0 ms | 0 |
| /herramientas | 100 | 100 | 100 | 1.0 s | 1.2 s | 0 ms | 0 |
| /redimensionar-imagen-youtube | 100 | 100 | 100 | 1.1 s | 1.3 s | 0 ms | 0 |
| /extraer-texto | 100 | 100 | 100 | 1.1 s | 1.4 s | 0 ms | 0 |
| /herramientas/medidas-miniatura-y-banner-de-youtube | 100 | 100 | 100 | 0.9 s | 1.4 s | 0 ms | 0 |
| /comprimir-imagen | 100 | 100 | 100 | 0.9 s | 1.4 s | 0 ms | 0 |
| /imagenes-a-pdf | 100 | 100 | 100 | 1.1 s | 1.5 s | 0 ms | 0 |
| /juegos/minecraft (videojuegos, referencia) | 99 | 100 | 100 | 1.1 s | 2.0 s | 0 ms | 0 |

- Hubo ejecuciones que fallaron con `NO_NAVSTART` (un error de traza de Lighthouse) y se repitieron hasta 3 veces. La tabla recoge la ejecución válida.
- Es laboratorio en local, sin la latencia de Cloudflare: no son datos de campo (CrUX/Search Console). Los datos reales se recogen en `SEGUIMIENTO-SEO.md`.
- La categoría SEO no se midió aquí porque la vista previa es noindex a propósito. La indexabilidad de producción la comprueba `test:seo` en modo producción.
- Corrección aplicada a raíz de Lighthouse: el enlace de las migas de pan de las herramientas no se distinguía solo por el color (`link-in-text-block`); ahora va subrayado.
- Aviso que se mantiene: `label-content-name-mismatch` en el logotipo común del sitio (`aria-label="Vélix Gaming, inicio"` frente al texto «VÉLIXGAMING»). Afecta también a las páginas de videojuegos y no se ha tocado para no modificarlas.

JS inicial (gzip, `test:seo`): editorial 1624 B. Herramientas: imagen 11 387 B, pdf 12 326 B, recortar 5795 B, ocr 3700 B. Bajo demanda: pdf-lib ≈180 KB y el motor OCR ≈3,9 MB más el idioma (2,1 MB español / 3 MB inglés).

## Compatibilidad según MDN (`npm run check:compat`)

La tabla sale de `@mdn/browser-compat-data` (devDependency fijada a 8.1.13): son datos de MDN, no pruebas ejecutadas.

| API | chrome | chrome_android | edge | firefox | firefox_android | safari | safari_ios | samsunginternet_android | Nota |
|---|---|---|---|---|---|---|---|---|---|
| createImageBitmap imageOrientation | 52 | 52 | 79 | 93 | 93 | 15 | 15 | 6.0 | Con alternativa <img> |
| createImageBitmap resizeWidth | 54 | 54 | 79 | 98 | 98 | 15 | 15 | 6.0 | Imagen a PDF (backgroundInput), con alternativa |
| createImageBitmap | 50 | 50 | 79 | 42 | 42 | 15 | 15 | 5.0 | Con alternativa <img> |
| canvas.toBlob | 50 | 50 | 79 | 18 | 18 | 11 | 11 | 5.0 |  |
| imageSmoothingQuality | 54 | 54 | 79 | ✗ | ✗ | 9.1 | 9.3 | 6.0 | Opcional: si falta, se usa el suavizado por defecto |
| Blob.arrayBuffer | 76 | 76 | 79 | 69 | 79 | 14 | 14.5 | 12.0 |  |
| URL.createObjectURL | 19 | 25 | 12 | 19 | 19 | 6 | 6 | 1.5 |  |
| TextDecoder | 38 | 38 | 79 | 19 | 19 | 10.1 | 10.3 | 3.0 |  |
| TextDecoder fatal | 38 | 38 | 79 | 36 | 36 | 10.1 | 10.3 | 3.0 |  |
| AbortController | 66 | 66 | 16 | 57 | 57 | 12.1 | 12.2 | 9.0 |  |
| Element.setPointerCapture | 55 | 55 | 12 | 59 | 79 | 13 | 13 | 6.0 |  |
| Pointer events | 55 | 55 | 12 | 59 | 79 | 13 | 13 | 6.0 |  |
| Element.replaceChildren | 86 | 86 | 86 | 78 | 79 | 14 | 14 | 14.0 |  |
| Element.prepend | 54 | 54 | 17 | 49 | 49 | 10 | 10 | 6.0 |  |
| Element.closest | 41 | 41 | 15 | 35 | 35 | 6 | 9 | 4.0 |  |
| HTMLSelectElement.selectedOptions | 19 | 25 | 12 | 26 | 26 | 6 | 6 | 1.5 |  |
| HTMLElement.dataset | 7 | 18 | 12 | 6 | 6 | 5.1 | 5 | 1.0 |  |
| Clipboard.writeText | 66 | 66 | 79 | 63 | 63 | 13.1 | 13.4 | 9.0 | Con alternativa: selección manual del texto |
| Web Workers (OCR) | 2 | 18 | 12 | 3.5 | 4 | 4 | 5 | 1.0 |  |
| WebAssembly (OCR) | 57 | 57 | 16 | 52 | 52 | 11 | 11 | 7.0 | tesseract.js elige núcleo con o sin SIMD |
| import() dinámico | 63 | 63 | 79 | 67 | 67 | 11.1 | 11.3 | 8.0 |  |
| Módulos ES (<script type=module>) | 61 | 61 | 79 | 60 | 60 | 10.1 | 10.3 | 8.0 |  |
| CSS color-scheme | 81 | 81 | 81 | 96 | 96 | 13 | 13 | 13.0 |  |
| CSS accent-color | 93 | 93 (parcial) | 93 | 92 | 92 | 26.2 | 26.2 | 17.0 (parcial) | Cosmético |

Datos: @mdn/browser-compat-data 8.1.13 (2026-12-10T14:22:00.510Z).

Conclusión, basada en datos y no en pruebas:

- El conjunto mínimo para usar todas las herramientas es Chrome/Edge 86, Firefox 78 (Android 79), Safari 14 (iOS 14.5) y Samsung Internet 14. Lo fijan `replaceChildren`, `Blob.arrayBuffer` en iOS y los eventos de puntero en Firefox Android. `color-scheme` (Firefox 96) y `accent-color` son solo cosméticos.
- `imageSmoothingQuality` no existe en Firefox y se ignora sin error.
- `createImageBitmap` con opciones tiene alternativa con `<img>` en `imageProcessing` y `backgroundInput`.
- En este cambio, `recortar.ts` e `imagen.ts` dejan de depender de `createImageBitmap` con `resizeWidth`, que en Firefox llega en la 98. La vista previa del recorte se reduce ahora con un canvas.
- Sin JavaScript, las páginas siguen mostrando instrucciones, preguntas frecuentes y fuentes (el e2e de videojuegos recorre 136 rutas sin JS).

## Pruebas ejecutadas (15/12/2026)

- `npx vitest run`: 159/159.
- `npm run build` + `npm run test:seo` (vista previa): 136 rutas, OK.
- `CF_PAGES=1 CF_PAGES_BRANCH=main` build + `test:seo` (producción): 134 rutas, OK. Solo quedan retenidos los artículos 74 y 75.
- `npm run test:e2e:herramientas` (Chromium + wrangler): 8 motores con archivos reales, 18 páginas a 390 y 1440 px, sin peticiones externas ni envíos de datos.
- `npm run test:e2e` (Chromium + wrangler): 136 rutas sin JS, 4 anchos, búsqueda, teclado, 410 y 404.
