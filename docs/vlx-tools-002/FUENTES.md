# VLX-TOOLS-002 — Registro de fuentes (consulta asistida)

Todas las consultas se hicieron el 15/12/2026 mediante búsqueda web desde el entorno de trabajo de Claude. Los dominios de ayuda oficiales (support.google.com, twitch.tv, support.discord.com, facebook.com, help.instagram.com y support.tiktok.com) **no se pudieron abrir directamente**: el entorno los bloquea. Lo que se cita procede de los fragmentos que devolvió el buscador, y por eso se marca como «Consulta asistida».

| Dato | Fuente | Tipo | Lo que dice el fragmento |
|---|---|---|---|
| Miniatura de YouTube | [Ayuda de YouTube 72431](https://support.google.com/youtube/answer/72431) | Oficial | 1280 × 720 px, ancho mínimo de 640 px |
| Límite de 2 MB | [Blog de YouTube](https://blog.youtube/news-and-events/thumbnails-your-videos-billboard-on/) | Oficial | Menos de 2 MB |
| Banner de YouTube | [Adobe Express](https://www.adobe.com/express/learn/blog/design-youtube-banner) | Terceros | 2560 × 1440 px, mínimo 2048 × 1152 px, zona segura de 1235 × 338 px, 6 MB. Otras guías calculan la zona segura de otra forma. |
| Banner de Twitch | [Creator Camp](https://twitch.tv/creatorcamp/en/paths/establish-your-brand/personal-branding) | Oficial (parcial) | Describe el banner y el límite de 10 MB. La medida 1200 × 480 px solo aparece en guías (Kapwing, Creatopy). |
| Perfil y paneles de Twitch | [Streamlabs](https://streamlabs.com/es-es/content-hub/post/twitch-size-guide-panel-sizes-profile-picture-guide-and-more) | Terceros | 256 × 256 px; paneles de 320 px |
| Banner de servidor de Discord | [Soporte de Discord 360028716472](https://support.discord.com/hc/en-us/articles/360028716472) | Oficial | 960 × 540 px (16:9); 1920 × 1080 px se reduce |
| Icono y banner de perfil de Discord | [Linearity](https://www.linearity.io/blog/discord-size-guide) | Terceros | 512 × 512 px; 680 × 240 px (otras guías: 600 × 240 px) |
| Enlaces de Facebook | [Meta for Developers](https://developers.facebook.com/docs/sharing/webmasters/images) | Oficial | Al menos 1200 × 630 px; mínimo 200 × 200 px; 8 MB |
| Portada de Facebook | [Buffer](https://buffer.com/resources/facebook-cover-photo-size/) | Terceros | 820 × 312 px en ordenador, 640 × 360 px en móvil, mínimo 400 × 150 px |
| Instagram 3:4 | [9to5Mac](https://9to5mac.com/2025/05/29/instagram-changes-standard-photo-aspect-ratio/) | Prensa | Cuadrícula del perfil 3:4 y fotos 3:4. 1080 × 1440 px no está confirmado por Instagram. |
| Formatos de Instagram | [Buffer](https://buffer.com/resources/instagram-grid/) | Terceros | 1:1, 4:5, 1,91:1 y 9:16 a 1080 px de ancho |
| TikTok | [NapoleonCat](https://napoleoncat.com/blog/tiktok-profile-picture-size/) | Terceros | Perfil mostrado a unos 200 × 200 px; mínimo de 20 × 20 px; vídeo 9:16 |
| Ubicación en iPhone | [Apple, seguridad personal](https://support.apple.com/guide/personal-safety/ips0d7a5df82) | Oficial | Desactivar Ubicación en Opciones al compartir |
| Ubicación en Google Fotos | [Ayuda de Google Fotos 6153599](https://support.google.com/photos/answer/6153599) | Oficial | Solo afecta a lo que se comparte por enlace |
| EXIF | [CIPA DC-008 (traducción de 2016)](https://people.cs.umass.edu/~liberato/courses/2017-spring-compsci365/files/DC-008-Translation-2016-E.pdf), [ExifTool GPS](https://exiftool.org/TagNames/GPS.html) | Estándar / referencia | Bloque GPS 0x8825; DateTimeOriginal 0x9003 |
| IA en metadatos | [IPTC](https://iptc.org/news/iptc-publishes-metadata-guidance-for-ai-generated-synthetic-media/), [IPTC DST](https://metawatch.iptc.org/dst/), [C2PA 2.2](https://c2pa.org/specifications/specifications/2.2/guidance/Guidance.html) | Oficial | trainedAlgorithmicMedia; los metadatos se eliminan con frecuencia |
| WebP | [Google Developers](https://developers.google.com/speed/webp), [estudio](https://developers.google.com/speed/webp/docs/webp_study) | Oficial (cifras de Google) | 26 % menos que PNG; entre 25 % y 34 % menos que JPEG a igual SSIM. La referencia JPEG está cuestionada por terceros. |

Antes de publicar en producción, una persona o una verificación asistida independiente debe abrir las páginas oficiales y confirmar estas cifras.
