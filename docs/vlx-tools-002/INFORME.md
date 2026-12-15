# VLX-TOOLS-002 — Vélix Herramientas: recuperación de las herramientas, páginas nuevas y preparación publicitaria

**Estado:** en la rama `claude/velix-herramientas`, en un PR **sin fusionar ni desplegar**, pendiente de la aprobación formal del CEO. El PR incluye la Enmienda 01 a VX-STR-001 (`docs/vx-str-001/ENMIENDA-01.md`) y los cambios en `CLAUDE.md` y `docs/VELIX_ESTADO.md`. Esos cambios solo entran en vigor si el CEO aprueba y fusiona el PR.

**Actualización del 15/12/2026 (preparación del PR):** las seis guías tienen ya una verificación independiente (`VERIFICACION-GUIAS.md`). Se añaden la comprobación de sitemap e indexabilidad, Lighthouse móvil en laboratorio y la tabla de compatibilidad (`COMPATIBILIDAD.md`), `verify:live` con su línea base y el registro de seguimiento SEO (`SEGUIMIENTO-SEO.md`).
**Fecha:** 15/12/2026 · **Base:** `main` en `7bb9d1f` · **Antecedente:** VLX-TOOLS-001 (`docs/vlx-tools-001/INVESTIGACION.md`, commit `899837c`).

## 1. Qué pidió el CEO y qué se ha hecho

| Petición | Resultado |
|---|---|
| Recuperar las ocho herramientas originales y sus URL | Restauradas con HTTP 200: `/herramientas`, `/comprimir-imagen`, `/convertir-imagen`, `/redimensionar-imagen`, `/recortar-imagen`, `/quitar-metadatos`, `/imagenes-a-pdf` y `/extraer-texto`. `/eliminar-fondo` **sigue en 410** tras su evaluación (ver `EVALUACION.md`). |
| Conservar íntegro el contenido de videojuegos | Sin cambios en artículos, universos, listados ni URL. Las guías de herramientas no entran en los listados de videojuegos. Las pruebas e2e del sitio de videojuegos pasan (136 rutas). |
| Variantes de palabras clave en español | `PALABRAS-CLAVE.md`, sin volúmenes ni previsiones. |
| Páginas de conversión con utilidad diferenciada | `/convertir-png-a-jpg` (color de fondo para la transparencia), `/convertir-jpg-a-png` (explica que no gana calidad), `/convertir-webp-a-jpg` (compatibilidad), `/convertir-webp-a-png` (conserva la transparencia). Cada una tiene un ajuste, unas instrucciones y unas advertencias distintas. |
| Redimensionar para YouTube, TikTok, Twitch, Discord, Instagram y Facebook | Seis páginas `/redimensionar-imagen-{plataforma}` con sus medidas, una tabla con la fuente de cada medida (oficial, guías de terceros o prensa) y consejos de zona segura. |
| Artículos complementarios | En `fa39de5` no había artículos de herramientas que recuperar. Se han escrito seis guías nuevas en `/herramientas/{slug}`. Han pasado una verificación independiente con correcciones (`VERIFICACION-GUIAS.md`) y se publican en producción. |
| Revisar sitemap, indexación, canonical, enlaces internos y rendimiento móvil | Ver §3. |
| Evaluar la eliminación de fondo; investigar HEIC a JPG y marca de agua | `EVALUACION.md`. |
| Consentimiento gratuito de AdSense y espacios publicitarios desactivados | `CONSENTIMIENTO-Y-ANUNCIOS.md` y `scripts/editorial/ads.mjs` (`ADS_ENABLED = false`). |
| Cabeceras | `CABECERAS.md`: sin cambios ahora; plan para cuando se activen los anuncios. |
| No inventar volúmenes de búsqueda ni previsiones de ingresos | No aparece ninguna cifra de búsquedas ni de ingresos. |
| APK a otro repositorio | Subida a la rama privada `builds/blue-pixel-studio` del repositorio Dark (commit `4e1cbb4`), con su SHA-256. No se distribuye en el sitio. |

## 2. Arquitectura

- `scripts/editorial/tools.mjs`: catálogo de 17 páginas (URL, título, descripción, H1, instrucciones, secciones propias, preguntas frecuentes y enlaces) y medidas por plataforma con su fuente.
- `scripts/editorial/tool-template.mjs`: HTML estático de cada herramienta, del índice y los datos estructurados (`WebApplication` + `BreadcrumbList`; `CollectionPage` en el índice). El formulario está en el HTML; el JS solo añade el comportamiento.
- `src/tools/{imagen,recortar,pdf,ocr}.ts`: un módulo por motor, cargado solo en sus páginas. `pdf-lib` y Tesseract se descargan de forma diferida al pulsar el botón.
- Motores restaurados desde `fa39de5` en `src/lib/` con sus pruebas. Mejoras portadas de la app Android:
  - **L1:** el motor detecta y elimina las credenciales C2PA en JPEG, PNG (`caBX`) y WebP (`C2PA`); antes solo lo hacía en JPEG y sin avisar.
  - **L2/L4:** detecta la etiqueta IPTC de IA en XMP y los parámetros de generación en PNG, y marca el prompt como dato sensible.
  - **L9:** lee los textos EXIF en Latin-1 cuando no son UTF-8 válido.
- OCR servido desde `/motor/ocr/`, porque `/ocr` sigue retirada con 410. `scripts/copy-tool-runtime.mjs` copia los archivos a `dist` tras Vite, así que no se versionan binarios.
- Guías: `section: "herramientas"` con `tools` (rutas de herramientas existentes) en lugar de `games`. La validación está en `content.mjs`.
- Navegación: enlace «Herramientas» en el menú principal y «Vélix Herramientas» en el pie. En el ancho de tablet (701–1000 px), el menú pasa a ser desplazable para no desbordar.

## 3. SEO técnico

- **Sitemap:** incluye las 18 rutas de herramientas solo en producción. Las guías retenidas no aparecen. `check-site` compara el sitemap con las rutas.
- **Indexación:** las vistas previas siguen en `noindex` (meta, `X-Robots-Tag` y `robots.txt`). En producción, las herramientas restauradas son indexables, y `check-site` lo comprueba.
- **Canonical:** una por página, igual a `https://velixblue.com` + la ruta (verificado en el modo de producción).
- **Títulos y descripciones:** son únicos y `check-site` lo comprueba. Los títulos miden ≤ 60 caracteres, porque se quita « | Vélix» si no cabe.
- **Enlaces internos:**
  - índice → todas las herramientas;
  - cada herramienta → índice, tres herramientas relacionadas y sus guías;
  - cada guía → sus herramientas;
  - página general de redimensionar → las seis plataformas;
  - página general de convertir → las cuatro conversiones.
  - `check-site` verifica que no hay enlaces rotos.
- **410:** solo `/eliminar-fondo` y los prefijos `/models`, `/ort` y `/ocr`. La página 410 enlaza ahora a las herramientas y a los videojuegos.
- **Rendimiento móvil:** comprobado en laboratorio, sin Lighthouse ni métricas de campo.
  - Las páginas editoriales siguen en 1 624 B gzip de JS, con un presupuesto de 10 KB.
  - Carga inicial de JS de cada herramienta, con presupuesto de 20 KB gzip:

    | Herramienta | JS inicial (gzip) |
    |---|---|
    | imagen | 11 410 B |
    | PDF | 12 326 B |
    | recortar | 5 789 B |
    | OCR | 3 700 B |

  - Descargas diferidas: `pdf-lib` pesa unos 180 KB gzip al crear el PDF. El OCR descarga unos 3,9 MB de motor y 2,1–3 MB de idioma al pulsar «Extraer texto».
  - No hay desbordamiento horizontal en 390 y 1440 px, según e2e.

## 4. Guías y política de verificación

Se han escrito seis guías:
- quitar la ubicación de una foto;
- qué revela el EXIF;
- saber si una imagen se creó con IA;
- medidas de YouTube;
- medidas de Twitch y Discord;
- WebP a JPG/PNG.

Cada fuente declara «Consulta asistida (búsqueda web de Claude, 15/12/2026)», porque los dominios de ayuda oficiales no se pudieron abrir desde el entorno de trabajo. Las redacté yo mismo, así que la verificación la hizo después un agente separado, sin el contexto de redacción. Su resultado y las correcciones están en `VERIFICACION-GUIAS.md`. Las fuentes y los fragmentos usados están en `FUENTES.md`.

## 5. Pruebas ejecutadas (15/12/2026)

| Prueba | Resultado |
|---|---|
| `npm test` (Vitest) | 12 archivos, 159 pruebas superadas. Incluye las nuevas `tests/tools.test.ts` y las de procedencia y Latin-1 de `tests/metadata.test.ts`. |
| `npm run build` + `npm run test:seo` (vista previa) | OK: 136 rutas. |
| `CF_PAGES=1 CF_PAGES_BRANCH=main npm run build` + `test:seo` (producción) | OK: 128 rutas; 8 artículos retenidos (las 6 guías nuevas + 2 anteriores). |
| `node e2e/herramientas.mjs` (Chromium, `wrangler pages dev`) | OK. Detalle abajo. |
| `npm run test:e2e` (sitio de videojuegos, Chromium) | OK: 136 rutas sin JS, búsqueda, teclado, 4 anchos, 410 y 404. |
| Firefox | **No ejecutado:** el navegador no está instalado en el entorno. |
| Safari, dispositivos reales, Lighthouse, red real | **No ejecutados.** |

Detalle de `e2e/herramientas.mjs`. Se probaron los 8 motores con archivos reales:
- se quitaron GPS, autor y dispositivo;
- 100 KB → 101 001 B;
- 4 conversiones con la firma correcta y un ZIP;
- YouTube 1280×720 y panel de Twitch 320×240;
- recorte 1:1 tras girar: 900×900;
- PDF;
- OCR: «Hola desde Velix Herramientas».

Durante el uso de las herramientas no hubo **ninguna petición a otro origen ni ningún envío de datos** (POST/PUT). Las 18 páginas responden 200, en 390 y 1440 px.

Los archivos de prueba son ficticios y se generan con `e2e/fixtures/make-fixtures.py`:

| Archivo | SHA-256 |
|---|---|
| `foto-gps.jpg` | `3d05c33e1b814795ca5e8a3cfa6de24f0305e0afea785581eca8862ccb048e1f` |
| `logo.png` | `f8ec1cedd2c8d0141e40dc251233818ab2c809aa6ddc0d02b235b8545f7f0874` |
| `logo.webp` | `02aec8a932bb76649ab66eceb626662544baafd47e0b4338795c3b674fa15178` |
| `texto.png` | `9637603e8d2e013aed35535f94af871a75400820f8bb8a48cbb1bbe86f6cc452` |

Capturas: `capturas/` (las 18 páginas en 390 px, más 4 en 1440 px) y `gaming/capturas/` (portada en 390 y 1440 px).

Defectos encontrados y corregidos durante las pruebas:
- `display:grid` anulaba el atributo `hidden` en el bloque de la herramienta;
- las casillas se veían oscuras por `color-scheme: dark`;
- el menú desbordaba a 768 px;
- Pillow escribía «Ana P?rez» (mismo caso que en la app Android).

## 6. Pendiente de decisión del CEO

1. Autorizar formalmente la nueva dirección (videojuegos, tecnología y herramientas digitales gratuitas): Enmienda 01 de VX-STR-001.
2. Aprobar la fusión del PR y el despliegue. Después: `NODE_USE_ENV_PROXY=1 npm run verify:live` y el registro de seguimiento SEO de los días 0, 7, 14 y 30.
3. Activar los anuncios: aprobación de AdSense, mensaje de consentimiento publicado, revisión jurídica de la privacidad y cambio de cabeceras (ver los documentos citados).
4. Pendiente que no se oculta: **Cloudflare Web Analytics** sigue sin verificarse (se observó en noviembre); la política de privacidad lo mantiene a la vista.
