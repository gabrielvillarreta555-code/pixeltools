# VLX-TOOLS-001 · Vélix Herramientas: inventario e investigación SEO

15/12/2026. Rama `claude/velix-herramientas`, creada a partir de `main` (`7bb9d1f`). **Fase de investigación: no se ha cambiado el sitio, no se ha fusionado ni desplegado nada.**

Encargo del CEO: recuperar las herramientas de imagen de PixelTools como herramientas web dentro de velixblue.com, cada una con su propia URL y monetizadas con publicidad cuando AdSense apruebe el sitio. La APK de Blue Pixel Studio queda solo para uso interno.

**BLS-DOC-001** sigue sin existir en el repositorio. Se sigue la convención `docs/<id>/`.

Cómo se obtuvo cada dato:
- **Repo**: leído en el historial de Git.
- **Fuente**: leído en una referencia externa, enlazada. Todas las búsquedas web son «consulta asistida (búsqueda web, 15/12/2026)».
- **Sin datos**: no se pudo medir desde este entorno.

## 1. Inventario recuperado (Repo)

Base completa: etiqueta `vx-003-before-gaming`, commit `fa39de5`. Las ramas `feature/extraer-texto-ocr`, `feat/target-compression`, `fix/background-safe-resize`, `fix/compatibilidad-fotos-108mp`, `fix/imagenes-pesadas-eliminar-fondo` y `fix/production-indexing` ya están incluidas en esa base: no hay herramientas fuera de ella.

Las herramientas estuvieron publicadas del **29/10/2026** (`4213341`, marca «Vélix Blue») al **25/11/2026** (VX-003, PR #18). Desde entonces sus URL responden **410**: unas 3 semanas de retirada tras unas 4 semanas en línea.

| # | Herramienta | URL original | Título SEO original | Motor (en `fa39de5`) | Estado |
|---|---|---|---|---|---|
| 1 | Eliminar fondo | `/eliminar-fondo` | Eliminar el fondo de una imagen en privado \| Vélix Blue | ONNX Runtime Web + U²-Netp (4,57 MB, Apache-2.0); editor de máscara; fondo transparente, de color, degradado, imagen o desenfoque; hasta 108 MP | Publicada |
| 2 | Comprimir imagen | `/comprimir-imagen` | Comprimir imágenes online gratis y en privado \| Vélix Blue | Canvas; por calidad o tamaño objetivo; lotes con ZIP | Publicada |
| 3 | Convertir formato | `/convertir-imagen` | Convertir imágenes a JPG, PNG o WebP gratis \| Vélix Blue | Canvas; lotes | Publicada |
| 4 | Redimensionar | `/redimensionar-imagen` | Redimensionar imágenes online gratis \| Vélix Blue | Canvas; medidas exactas y tamaños para redes | Publicada |
| 5 | Recortar imagen | `/recortar-imagen` | Recortar imágenes online gratis \| Vélix Blue | Proporciones 1:1, 4:5, 16:9…, giro y volteo | Publicada |
| 6 | Quitar metadatos | `/quitar-metadatos` | Quitar metadatos y ubicación GPS de tus fotos \| Vélix Blue | `src/lib/metadata.ts` sin recompresión (recuperado también en la rama `claude/recuperar-quitar-metadatos`) | Publicada |
| 7 | Imágenes a PDF | `/imagenes-a-pdf` | Convertir imágenes a PDF gratis y en privado \| Vélix Blue | pdf-lib 1.17.1 (MIT) | Publicada |
| 8 | Extraer texto (OCR) | `/extraer-texto` | Extraer texto de imágenes gratis y en privado \| Vélix Blue | Tesseract.js 7 con datos en español e inglés; recorte previo | Publicada |
| 9 | HEIC a JPG | — | — | No se implementó | «Próximamente» |
| 10 | Marca de agua | — | — | No se implementó | «Próximamente» |
| — | Portada de herramientas | `/herramientas` | Vélix Blue — Herramientas de imagen privadas y gratuitas | Catálogo con buscador | Publicada |

Más elementos recuperables:
- `AdPlaceholder.tsx`: espacio reservado para publicidad, nunca activado.
- La guía contextual «Blue».
- Pruebas e2e específicas: `smoke`, `mask-brush`, `ocr-crop`.

**Mejoras disponibles desde Blue Pixel Studio** (rama `claude/blue-pixel-studio`, motor Kotlin probado byte a byte contra `metadata.ts`). Se pueden llevar de vuelta a TypeScript:
- Corrección L1: el motor web deja la credencial C2PA en PNG y WebP y la borra sin avisar en JPEG.
- Corrección L9: los textos EXIF en Latin-1 salen con caracteres rotos.
- Modo «Solo privados», que conserva la autoría y el aviso de IA.
- Lectura de XMP, IPTC y C2PA.

## 2. Demanda: lo que se puede y lo que no se puede medir

**Sin datos de volumen.** Este entorno no tiene acceso a Google Search Console, Keyword Planner ni herramientas de pago. Una búsqueda específica de volúmenes no devolvió cifras fiables. Por la política del repositorio, **no se estiman volúmenes de búsqueda**.

Para medir la demanda real, sin coste:
1. **Search Console de velixblue.com** (el CEO ya tiene acceso, según VX-SEO-001): exportar el informe de Páginas y Consultas filtrado por las 9 URL retiradas, del 29/10 al 25/11/2026. Es la única evidencia de tráfico propio. Las exportaciones privadas no deben subirse a este repositorio público.
2. **Google Keyword Planner**: gratuito con una cuenta de Google Ads, sin campañas activas. Da volúmenes por país (Panamá, México, España, Colombia, Argentina).
3. **Google Trends**: tendencia relativa entre términos.

Lo que sí se observó es la **oferta**. Muchos sitios compiten por las mismas consultas, lo que indica que la demanda existe, pero no permite cuantificarla.

## 3. Competencia por consulta (Fuente: resultados de búsqueda del 15/12/2026)

| Consulta | Quién aparece | Competencia | Oportunidad para Vélix |
|---|---|---|---|
| comprimir imagen online gratis | Adobe Express, CapCut, FreeConvert, Website Planet, iLoveIMG, Tiendanube y muchas herramientas pequeñas ([resultados](https://www.adobe.com/es/express/feature/image/compress), [FreeConvert](https://www.freeconvert.com/es/image-compressor)) | Muy alta | Media: diferenciarse con «sin subir la imagen» y la compresión a un tamaño objetivo |
| convertir webp a jpg | Canva (una página por país), Adobe, CapCut, Kapwing, FreeConvert, Ezgif, Movavi ([Canva](https://www.canva.com/es_es/funciones/webp-a-jpg/), [Ezgif](https://ezgif.com/webp-to-jpg)) | Muy alta | Media: intención muy concreta, herramienta sencilla y página propia por par de formatos |
| quitar fondo imagen | remove.bg, Canva, Fotor, Pixelcut, Recraft, QuillBot ([Canva](https://www.canva.com/es_es/funciones/quitar-fondo-imagen/), [Fotor](https://www.fotor.com/es/features/background-remover)) | Extrema, con modelos de IA más potentes que U²-Netp | Baja: la calidad de U²-Netp no compite con remove.bg |
| convertir heic a jpg | Adobe, Canva, FreeConvert, Ezgif, Zamzar, Cloudinary ([Adobe](https://www.adobe.com/es/express/feature/image/convert/heic-to-jpg)) | Muy alta | Media-baja: requiere un decodificador HEIC en WebAssembly (no implementado) |
| quitar metadatos / ubicación GPS de una foto | Proton, IONOS, Androidphoria, Privacy Guides y herramientas pequeñas ([Proton](https://proton.me/es-es/drive/metadata-remover), [IONOS](https://www.ionos.com/es-us/digitalguide/paginas-web/diseno-web/borrar-los-metadatos-de-las-fotos/)) | Media: hay pocas herramientas grandes en español | **Alta**: motor propio verificado, sin recompresión, y con detección de IA y C2PA que los competidores observados no ofrecen |

**Ángulo propio coherente con VX-STR-001** (tecnología relacionada con videojuegos): herramientas de imagen **para jugadores y creadores**. Ajustes predefinidos con medidas de fuentes oficiales:
- **Miniatura de YouTube**: 1280×720, ancho mínimo 640 ([Ayuda de YouTube](https://support.google.com/youtube/answer/72431), [blog de YouTube](https://blog.youtube/news-and-events/thumbnails-your-videos-billboard-on/)). El límite de 2 MB aparece en el blog y en una versión antigua de la ayuda; hay que confirmarlo.
- **Banner de perfil de Twitch**: 1200×480; imágenes de menos de 10 MB ([Twitch Creator Camp](https://twitch.tv/creatorcamp/en/paths/establish-your-brand/personal-branding)).
- **Banner de servidor de Discord**: 960×540, 16:9 ([soporte de Discord](https://support.discord.com/hc/en-us/articles/360028716472)). Para el banner de perfil, las fuentes secundarias no coinciden (600×240 o 680×240). No se publica hasta leer la fuente oficial.

Esto da consultas de cola larga con menos competencia que «comprimir imagen» y une las herramientas con el público que ya visita Vélix.

## 4. ¿Recuperar las URL antiguas, redirigir con 301 o mantener el 410?

Evidencia:
- **Fuente**: Google no indexa las URL que responden 4xx, y retira del índice las que ya lo estaban. Un 410 suele reducir la frecuencia de rastreo; para la indexación, 404 y 410 se tratan igual ([Google Search Central: códigos HTTP](https://developers.google.com/search/docs/crawling-indexing/http-network-errors), [Search Engine Journal](https://www.searchenginejournal.com/google-404-guide-410-crawl-frequency/599287/), [Search Engine Land](https://searchengineland.com/?p=189060)).
- **Fuente**: un 301 o 308 indica que el contenido se ha trasladado para siempre; Google lo usa como señal de URL canónica y no pierde PageRank. Se recomienda mantenerlo al menos 180 días ([Redirecciones y Google Search](https://developers.google.com/search/docs/crawling-indexing/301-redirects), [Cómo trasladar un sitio](https://developers.google.com/search/docs/crawling-indexing/site-move-with-url-changes?hl=es)). Redirigir páginas eliminadas a la portada en bloque se desaconseja.
- **Repo**: las URL antiguas ya tienen nombres en español que coinciden con la búsqueda (`/comprimir-imagen`, `/quitar-metadatos`…). Estuvieron unas 4 semanas en línea y llevan unas 3 semanas en 410.
- **Sin datos**: impresiones, clics y enlaces externos de esas URL. Hace falta la exportación de Search Console (§2).

**Recomendación: recuperar las URL originales con respuesta 200**, con la misma función y un contenido mejor, y no crear URL nuevas con 301.

Motivos:
1. La herramienta vuelve con la misma intención de búsqueda. Servirla en su URL es la señal más directa: sin un salto de redirección, y los marcadores, enlaces y resultados que aún apunten ahí funcionan sin más.
2. Un 301 solo aporta si la URL de destino es distinta. Crear `/vx-herramientas/comprimir-imagen` y redirigir la antigua añadiría un salto y empezaría con una URL sin historial, sin ningún beneficio.
3. El 410 solo es correcto mientras no exista contenido equivalente, y eso deja de ser así. Mantenerlo dejaría fuera del índice las mejores URL para esas consultas.
4. El efecto del 410 se puede revertir: al volver a 200, entrar en el sitemap y recibir enlaces internos, Google vuelve a rastrearlas. Que el 410 baje la frecuencia de rastreo puede retrasar la reindexación; se puede pedir la inspección de URL en Search Console.

Excepciones y condiciones:
- Herramientas nuevas (HEIC a JPG, marca de agua, páginas por par de formatos como `/convertir-webp-a-jpg`): URL nuevas, sin redirección.
- `/eliminar-fondo`: recomiendo **no** recuperarla por ahora. La competencia es extrema y U²-Netp ofrece una calidad inferior. Además añade 4,6 MB de modelo y ONNX. Mientras tanto seguiría en 410. Si se recupera más adelante, en su misma URL.
- `/herramientas`: recuperarla como portada de «Vélix Herramientas».
- **Requiere una decisión expresa del CEO**: CLAUDE.md y VX-003 prohíben hoy reutilizar `/herramientas` y sus rutas, y VX-STR-001 define Vélix como gaming y tecnología. Esta recomendación cambia ambas reglas. Si se aprueba, se actualizan CLAUDE.md, el middleware, las pruebas de retirada y `docs/VELIX_ESTADO.md`.

## 5. Publicidad, consentimiento y cabeceras

**Publicidad (Fuente: políticas de AdSense):**
- No se permiten anuncios en pantallas sin contenido del editor, en construcción o de poco valor ([Google Publisher Policies](https://support.google.com/publisherpolicies/answer/11112688)). Cada herramienta necesita instrucciones, explicación y preguntas frecuentes propias, lo que coincide con el objetivo SEO.
- Está prohibido colocar anuncios que se confundan con la navegación o con enlaces de descarga, o cerca de botones de descarga ([política de colocación](https://support.google.com/adsense/answer/1346295), [ayuda de AdSense](https://support.google.com/adsense/answer/3394713)). Los espacios irán lejos de los botones de subir y descargar, con la etiqueta «Publicidad».
- Los espacios se preparan **desactivados**, con un interruptor de configuración. Hoy no se carga ningún script publicitario, y `test:seo` sigue exigiendo que no haya ninguno mientras el interruptor esté apagado.

**Consentimiento (Fuente):**
- Para mostrar anuncios personalizados en el EEE, el Reino Unido y Suiza, Google exige una plataforma de consentimiento certificada e integrada con IAB TCF. Se aplica desde el 16/01/2024 (EEE y Reino Unido) y el 31/07/2024 (Suiza) ([ayuda de AdSense](https://support.google.com/adsense/answer/13554116), [blog de Google](https://blog.google/products/adsense/new-consent-management-platform-requirements-for-serving-ads-in-the-eea-and-uk/)).
- El mensaje «Normativas europeas» de la pestaña **Privacidad y mensajes de AdSense** está certificado y es gratuito. Es la opción propuesta, porque no añade servicios de pago.
- La política de privacidad se actualizará con:
  - las cookies publicitarias de Google y sus socios;
  - el consentimiento;
  - que las imágenes se procesan en el navegador y no se suben;
  - el pendiente de Cloudflare Web Analytics, que se mantiene sin ocultar.

**Cabeceras de seguridad (Repo + Fuente):**
- Hoy todo el sitio envía `Cross-Origin-Embedder-Policy: require-corp` y `Cross-Origin-Opener-Policy: same-origin`. Se añadieron para aislar el sitio y que ONNX (eliminar fondo) usara varios hilos.
- Google indica que su etiqueta de anuncios **no admite páginas con COEP** ([Google Publisher Tag: COEP](https://developers.google.com/publisher-tag/guides/cross-origin-embedder-policy)). La variante `credentialless` no resuelve los iframes de terceros ([Chrome](https://developer.chrome.com/blog/coep-credentialless-origin-trial), [MDN](https://developer.mozilla.org/en-US/docs/Web/HTTP/Headers/Cross-Origin-Embedder-Policy)).
- Propuesta: **quitar COEP solo en las páginas con espacios publicitarios** (herramientas y artículos complementarios) cuando se activen los anuncios, y mantenerla en el resto.
- Ninguna de las herramientas propuestas necesita el aislamiento: el código antiguo de ONNX ya usaba un hilo si `crossOriginIsolated` era falso.
- COOP pasaría a `same-origin-allow-popups` solo en esas páginas, si las pruebas muestran que los anuncios necesitan abrir ventanas.
- Se mantienen `nosniff`, `Referrer-Policy`, `Permissions-Policy` y `CORP same-origin` de los recursos propios.
- Antes de activar, se probarán el middleware, Wrangler y los navegadores.

## 6. Propuesta priorizada

| Prioridad | Página | URL | Motivo |
|---|---|---|---|
| 1 | Quitar metadatos (con detección de IA y C2PA) | `/quitar-metadatos` | Menor competencia, diferenciación real y motor verificado |
| 1 | Comprimir imagen (calidad, tamaño objetivo, lotes) | `/comprimir-imagen` | Gran demanda observada; código recuperable |
| 1 | Redimensionar, con medidas para YouTube, Twitch y Discord | `/redimensionar-imagen` | Ángulo gamer coherente con Vélix |
| 1 | Convertir formato, con páginas propias para WebP→JPG, PNG→JPG y JPG→WebP | `/convertir-imagen` y URL nuevas | Intenciones concretas; cada página con instrucciones distintas, sin duplicados |
| 2 | Recortar imagen | `/recortar-imagen` | Recuperable; complementa los ajustes de redes y streaming |
| 2 | Imágenes a PDF | `/imagenes-a-pdf` | Recuperable; dependencia pdf-lib |
| 2 | Extraer texto (OCR) | `/extraer-texto` | Recuperable; descarga pesada de Tesseract (solo en esa página) |
| 3 | HEIC a JPG, marca de agua | URL nuevas | Nunca se implementaron |
| — | Eliminar fondo | sigue en 410 | Ver §4 |

**Artículos complementarios propuestos**, con enlaces a las herramientas y fuentes leídas:
1. Cómo quitar la ubicación de una foto antes de compartirla (→ quitar metadatos).
2. Qué revelan los metadatos EXIF de tus fotos (→ quitar metadatos).
3. Cómo saber si una imagen está hecha con IA: credenciales C2PA y avisos IPTC (→ quitar metadatos).
4. Medidas de la miniatura de YouTube (→ redimensionar y comprimir).
5. Medidas de banner y foto de perfil para Twitch y Discord (→ redimensionar y recortar).
6. Por qué las imágenes se descargan en WebP y cómo pasarlas a JPG (→ convertir).

**Implementación prevista** (en una rama, sin fusionar):
- Cada herramienta es HTML estático generado con su título, descripción, H1, instrucciones, preguntas frecuentes, datos estructurados y enlaces a sus artículos, más un módulo JS que solo se carga en su página. El presupuesto de JS de las páginas editoriales (< 10 KB gzip) no cambia; las herramientas tendrán su propio presupuesto.
- Sin React: Canvas y TypeScript.
- Ninguna sección de Vélix Gaming se elimina ni cambia de URL. El menú añade «Herramientas».

## 7. Decisiones pendientes del CEO

1. Aprobar que se reutilicen las URL originales (§4), lo que modifica CLAUDE.md, VX-003 y VX-STR-001.
2. Facilitar la exportación de Search Console de las 9 URL (29/10–25/11/2026) y, si es posible, datos de Keyword Planner. Sin ellos, el orden de prioridades se basa en la competencia, no en el volumen.
3. Confirmar que no se recupera «Eliminar fondo» por ahora.
4. Confirmar el uso del mensaje de consentimiento gratuito de AdSense (Privacidad y mensajes).
