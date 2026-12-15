// VLX-TOOLS-002: catálogo de Vélix Herramientas. Cada entrada genera una página estática con su URL,
// título SEO, descripción, instrucciones, preguntas frecuentes y un módulo JS que solo se carga en esa página.
// Las imágenes se procesan en el navegador: ningún archivo se envía a un servidor.
// Pendiente de autorización formal del CEO para publicar (VX-STR-001 no se modifica hasta entonces).

// Fuentes de las medidas de plataformas. Ninguna página oficial pudo abrirse desde el entorno de trabajo
// (los dominios de ayuda están bloqueados), así que todas se declaran como consulta asistida.
const ASSISTED = 'Consulta asistida (búsqueda web, 15/12/2026)';
export const platformSources = {
  ytThumb: { label: 'Ayuda de YouTube: añadir miniaturas de vídeo', url: 'https://support.google.com/youtube/answer/72431', basis: 'oficial', note: `${ASSISTED}: 1280 × 720 px con un ancho mínimo de 640 px.` },
  ytBlog: { label: 'Blog de YouTube: «Thumbnails: your video’s billboard»', url: 'https://blog.youtube/news-and-events/thumbnails-your-videos-billboard-on/', basis: 'oficial', note: `${ASSISTED}: en 2011 fijaba un límite de 2 MB por miniatura. Una verificación independiente (15/12/2026) encontró guías recientes que sitúan ese límite en la subida desde el móvil y uno mayor desde el ordenador; no pudimos ver la tabla oficial vigente.` },
  ytBanner: { label: 'Adobe Express: cómo diseñar un banner de YouTube', url: 'https://www.adobe.com/express/learn/blog/design-youtube-banner', basis: 'terceros', note: `${ASSISTED}: 2560 × 1440 px recomendados, 2048 × 1152 px como mínimo, 6 MB y una zona segura de 1235 × 338 px. Otras guías calculan la zona segura de otra forma. Según fragmentos de la ayuda de YouTube (answer 12950272), el banner debe medir al menos 2560 × 1440 px; no pudimos abrir la página completa.` },
  twitchBrand: { label: 'Twitch Creator Camp: personal branding', url: 'https://twitch.tv/creatorcamp/en/paths/establish-your-brand/personal-branding', basis: 'oficial', note: `${ASSISTED}: recomienda un banner de canal de 1200 × 480 px (fragmento encontrado en la verificación independiente del 15/12/2026) y da el límite de menos de 10 MB para la foto de perfil.` },
  twitchGuides: { label: 'Guía de tamaños de Twitch de Streamlabs', url: 'https://streamlabs.com/es-es/content-hub/post/twitch-size-guide-panel-sizes-profile-picture-guide-and-more', basis: 'terceros', note: `${ASSISTED}: paneles de 320 px de ancho. Para la foto de perfil las guías no coinciden (256, 512 u 800 px; según la verificación independiente, Streamlabs da 800 × 800 px). No encontramos una página oficial de Twitch con estas cifras.` },
  discordBanner: { label: 'Soporte de Discord: Server Banner Background', url: 'https://support.discord.com/hc/en-us/articles/360028716472', basis: 'oficial', note: `${ASSISTED}: 960 × 540 px (16:9); una imagen de 1920 × 1080 px se reduce automáticamente.` },
  discordGuides: { label: 'Guía de tamaños de Discord de Linearity', url: 'https://www.linearity.io/blog/discord-size-guide', basis: 'terceros', note: `${ASSISTED}: icono de servidor de 512 × 512 px y banner de perfil de 680 × 240 px (otras guías dan 600 × 240 px). No hay una página oficial que lo confirme.` },
  fbLink: { label: 'Meta for Developers: Images in Link Shares', url: 'https://developers.facebook.com/docs/sharing/webmasters/images', basis: 'oficial', note: `${ASSISTED}: al menos 1200 × 630 px para enlaces compartidos; mínimo de 200 × 200 px y 8 MB como máximo.` },
  fbCover: { label: 'Guía de portadas de Facebook de Buffer', url: 'https://buffer.com/resources/facebook-cover-photo-size/', basis: 'terceros', note: `${ASSISTED}: Facebook muestra la portada a 820 × 312 px en ordenador y 640 × 360 px en móvil (mínimo de 400 × 150 px). Las medidas de subida recomendadas varían entre guías.` },
  igGrid: { label: '9to5Mac: Instagram cambia la proporción estándar de las fotos', url: 'https://9to5mac.com/2025/05/29/instagram-changes-standard-photo-aspect-ratio/', basis: 'prensa', note: `${ASSISTED}: desde 2025 la cuadrícula del perfil recorta las miniaturas a 3:4 y la app admite fotos 3:4. La medida 1080 × 1440 px no está confirmada por Instagram.` },
  igGuides: { label: 'Guía de la cuadrícula de Instagram de Buffer', url: 'https://buffer.com/resources/instagram-grid/', basis: 'terceros', note: `${ASSISTED}: publicaciones de 1080 px de ancho en 1:1, 4:5 y 1,91:1, e historias 9:16.` },
  tiktokGuides: { label: 'Guía de la foto de perfil de TikTok de NapoleonCat', url: 'https://napoleoncat.com/blog/tiktok-profile-picture-size/', basis: 'terceros', note: `${ASSISTED}: la foto de perfil se muestra en círculo; las guías hablan de 200 × 200 px de visualización y de un mínimo de 20 × 20 px. Para vídeo y fotos a pantalla completa, 1080 × 1920 px (9:16).` },
};
const basisLabel = { oficial: 'Fuente oficial', terceros: 'Guías de terceros', prensa: 'Prensa especializada' };
export const sourceBasis = id => basisLabel[platformSources[id].basis];

// Medidas por plataforma: `source` apunta a platformSources. height null = conservar la proporción con ese ancho.
export const platforms = {
  youtube: { name: 'YouTube', presets: [
    { id: 'yt-miniatura', label: 'Miniatura de vídeo', width: 1280, height: 720, source: 'ytThumb', tip: 'YouTube indica un ancho mínimo de 640 px. Quédate por debajo de 2 MB (el límite seguro, también al subir desde el móvil); si tu JPG pasa de ese peso, usa también el compresor.' },
    { id: 'yt-banner', label: 'Banner del canal', width: 2560, height: 1440, source: 'ytBanner', tip: 'Mínimo de 2048 × 1152 px. Deja el nombre y el logotipo en la franja central (unos 1235 × 338 px): es lo único que se ve en todos los dispositivos. Revisa la vista previa de YouTube Studio.' },
    { id: 'yt-perfil', label: 'Foto de perfil', width: 800, height: 800, source: 'ytBanner', tip: 'Medida habitual en guías de terceros, no confirmada en una página oficial. Se muestra en círculo: deja el motivo centrado.' },
  ] },
  twitch: { name: 'Twitch', presets: [
    { id: 'tw-banner', label: 'Banner del perfil', width: 1200, height: 480, source: 'twitchBrand', tip: 'Twitch Creator Camp recomienda 1200 × 480 px. Por encima de 10 MB, según guías de terceros, Twitch comprime la imagen.' },
    { id: 'tw-perfil', label: 'Foto de perfil', width: 256, height: 256, source: 'twitchGuides', tip: 'Las guías no coinciden (256, 512 u 800 px). Súbela cuadrada; 256 × 256 px es la medida más pequeña que repiten.' },
    { id: 'tw-panel', label: 'Panel de información', width: 320, height: null, source: 'twitchGuides', tip: 'Los paneles miden 320 px de ancho; el alto lo decides tú (conservamos la proporción de tu imagen).' },
  ] },
  discord: { name: 'Discord', presets: [
    { id: 'dc-banner-servidor', label: 'Banner del servidor', width: 960, height: 540, source: 'discordBanner', tip: 'Requiere un nivel de mejora del servidor; Discord acepta 1920 × 1080 px y lo reduce.' },
    { id: 'dc-icono', label: 'Icono del servidor', width: 512, height: 512, source: 'discordGuides', tip: 'Se muestra en círculo y muy pequeño: usa un motivo simple y centrado.' },
    { id: 'dc-banner-perfil', label: 'Banner del perfil', width: 680, height: 240, source: 'discordGuides', tip: 'Las guías no coinciden (680 × 240 o 600 × 240 px). Deja márgenes a los lados.' },
  ] },
  instagram: { name: 'Instagram', presets: [
    { id: 'ig-vertical', label: 'Publicación vertical 4:5', width: 1080, height: 1350, source: 'igGuides', tip: 'El formato que más espacio ocupa en el feed según las guías.' },
    { id: 'ig-34', label: 'Publicación 3:4', width: 1080, height: 1440, source: 'igGrid', tip: 'Coincide con el recorte de la cuadrícula del perfil desde 2025. Medida no confirmada por Instagram.' },
    { id: 'ig-cuadrado', label: 'Publicación cuadrada', width: 1080, height: 1080, source: 'igGuides', tip: 'En la cuadrícula del perfil se recorta a 3:4.' },
    { id: 'ig-historia', label: 'Historia o reel', width: 1080, height: 1920, source: 'igGuides', tip: 'Formato 9:16 a pantalla completa.' },
  ] },
  facebook: { name: 'Facebook', presets: [
    { id: 'fb-enlace', label: 'Imagen para enlaces compartidos', width: 1200, height: 630, source: 'fbLink', tip: 'Por debajo de 600 × 315 px, Facebook la muestra como miniatura pequeña.' },
    { id: 'fb-portada', label: 'Portada (ordenador)', width: 820, height: 312, source: 'fbCover', tip: 'En móvil se ve a 640 × 360 px: los lados se recortan. Deja lo importante en el centro.' },
    { id: 'fb-portada-movil', label: 'Portada (móvil)', width: 640, height: 360, source: 'fbCover', tip: 'Si tu público entra sobre todo desde el teléfono.' },
  ] },
  tiktok: { name: 'TikTok', presets: [
    { id: 'tt-vertical', label: 'Vídeo o foto vertical', width: 1080, height: 1920, source: 'tiktokGuides', tip: 'Formato 9:16 a pantalla completa.' },
    { id: 'tt-perfil', label: 'Foto de perfil', width: 720, height: 720, source: 'tiktokGuides', tip: 'Se muestra a unos 200 × 200 px; una imagen mayor se ve mejor en pantallas densas. Se recorta en círculo.' },
  ] },
};

const formats = { 'image/jpeg': 'JPG', 'image/png': 'PNG', 'image/webp': 'WebP' };
const allTypes = 'image/jpeg,image/png,image/webp';

// Frases comunes, escritas para que el lector sepa qué pasa con sus archivos.
const privacy = 'Tus imágenes se procesan en tu navegador con JavaScript. No se suben a ningún servidor, no las vemos y no se guardan cuando cierras la página.';
const steps = {
  batch: (verb) => ['Pulsa «Elegir imágenes» o arrastra tus archivos JPG, PNG o WebP.', `Ajusta las opciones y pulsa «${verb}».`, 'Descarga cada imagen o todas juntas en un ZIP.'],
};

const convert = (from, to, extra) => ({ engine: 'imagen', mode: 'convert', accept: from === '*' ? allTypes : from, to, ...extra });

export const tools = [
  {
    path: '/quitar-metadatos', name: 'Quitar metadatos', short: 'Ubicación GPS, cámara, autor y fechas',
    title: 'Quitar metadatos y ubicación GPS de tus fotos | Vélix',
    description: 'Borra la ubicación GPS, el modelo de cámara, el autor y otros metadatos EXIF de tus fotos JPG, PNG o WebP sin perder calidad y sin subirlas.',
    h1: 'Quitar metadatos y ubicación de tus fotos',
    intro: 'Mira qué datos esconde tu foto (ubicación GPS, cámara, fecha, autor, credenciales de contenido y señales de IA) y descarga una copia limpia. Los píxeles no se tocan: la calidad es exactamente la misma.',
    config: { engine: 'imagen', mode: 'metadata', accept: allTypes },
    action: 'Limpiar metadatos',
    how: ['Elige una o varias fotos JPG, PNG o WebP.', 'Revisa el informe: los datos que pueden identificarte aparecen marcados.', 'Pulsa «Limpiar metadatos» y descarga las copias limpias.'],
    sections: [
      ['Qué se elimina y qué se conserva', '<p>Se eliminan EXIF (incluida la ubicación GPS, la cámara y las fechas), XMP, IPTC, comentarios, textos de PNG, credenciales de contenido C2PA y parámetros de generación con IA. Se conservan el perfil de color y la orientación, para que la foto no aparezca girada ni con otros colores.</p><p>En las fotos Ultra HDR se descarta la imagen adicional del final del archivo, así que dejan de verse en HDR. Te lo avisamos en el informe.</p>'],
      ['Credenciales de contenido e IA', '<p>Algunas cámaras, editores y generadores de imágenes añaden un manifiesto C2PA o la etiqueta IPTC «contenido generado por IA». Si tu imagen los tiene, te lo mostramos antes de limpiarla. Al eliminarlos se pierde la prueba de procedencia: si publicas una imagen generada con IA, decláralo igualmente donde la compartas.</p><p>La ausencia de estas señales no demuestra que una imagen sea auténtica.</p>'],
    ],
    faq: [
      ['¿Se pierde calidad?', 'No. La herramienta reescribe los bloques de metadatos del archivo sin volver a comprimir la imagen.'],
      ['¿WhatsApp o Instagram ya borran la ubicación?', 'Muchas apps eliminan parte de los metadatos al publicar, pero no todas ni en todos los modos de envío (por ejemplo, al enviar como documento). Limpiar antes de compartir evita depender de cada app.'],
      ['¿Funciona con HEIC?', 'Todavía no. Admite JPG, PNG y WebP. Estamos evaluando HEIC.'],
    ],
    related: ['/comprimir-imagen', '/convertir-imagen', '/redimensionar-imagen'], guides: ['h01-quitar-ubicacion-foto', 'h02-que-revela-exif', 'h03-imagen-creada-con-ia'],
    keywords: ['quitar metadatos foto', 'borrar ubicación foto', 'eliminar datos exif', 'quitar gps imagen', 'ver metadatos de una foto'],
  },
  {
    path: '/comprimir-imagen', name: 'Comprimir imagen', short: 'Reduce el peso de JPG, PNG y WebP',
    title: 'Comprimir imagen online gratis: JPG, PNG y WebP | Vélix',
    description: 'Reduce el peso de tus imágenes por calidad o hasta un tamaño objetivo (por ejemplo, 100 KB) sin subirlas. Varias a la vez, con descarga en ZIP.',
    h1: 'Comprimir imágenes sin subirlas',
    intro: 'Baja el peso de tus fotos para enviarlas, subirlas a un formulario o publicarlas. Elige la calidad o escribe el tamaño máximo que necesitas, como 100 KB o 1 MB, y la herramienta busca la mejor calidad que cabe.',
    config: { engine: 'imagen', mode: 'compress', accept: allTypes },
    action: 'Comprimir',
    how: steps.batch('Comprimir'),
    sections: [
      ['Tamaño objetivo: cómo funciona', '<p>Con un tamaño objetivo, la herramienta prueba hasta nueve calidades y se queda con la más alta que no lo supera. Si ni con la calidad mínima se alcanza, reduce también el lado máximo. Una foto con mucho detalle no siempre llega a 100 KB sin perder nitidez: te decimos si se ha conseguido.</p>'],
      ['¿JPG, WebP o PNG?', '<p>Para fotos, JPG o WebP. WebP suele pesar menos con la misma calidad visual, pero algunas webs y programas antiguos no lo aceptan. PNG no tiene pérdida: sirve para capturas con texto o gráficos, pero en fotos pesa mucho más y el control de calidad no se aplica.</p>'],
    ],
    faq: [
      ['¿Cuánto se reduce?', 'Depende de la foto. Una imagen de móvil sin comprimir suele bajar mucho; una que ya estaba optimizada, poco. Verás el antes y el después de cada archivo.'],
      ['¿Hay límite de imágenes?', 'Puedes elegir varias a la vez. El límite real es la memoria de tu dispositivo: en móviles, mejor por tandas.'],
    ],
    related: ['/redimensionar-imagen', '/convertir-imagen', '/quitar-metadatos'], guides: ['h06-webp-a-jpg'],
    keywords: ['comprimir imagen', 'reducir peso imagen', 'comprimir foto a 100 kb', 'reducir tamaño de imagen kb', 'comprimir jpg'],
  },
  {
    path: '/convertir-imagen', name: 'Convertir imagen', short: 'JPG, PNG y WebP en cualquier dirección',
    title: 'Convertir imágenes a JPG, PNG o WebP gratis | Vélix',
    description: 'Convierte imágenes entre JPG, PNG y WebP en tu navegador, sin subirlas. Varias a la vez, con calidad ajustable y color de fondo para la transparencia.',
    h1: 'Convertir imágenes a JPG, PNG o WebP',
    intro: 'Cambia el formato de tus imágenes cuando una web, una app o un programa no acepta el que tienes. Elige el formato de destino y descarga el resultado.',
    config: convert('*', 'image/jpeg', { choose: true }),
    action: 'Convertir',
    how: steps.batch('Convertir'),
    sections: [['Conversiones más buscadas', '<p>Tenemos páginas preparadas para cada caso, con los ajustes que importan en cada uno: <a href="/convertir-webp-a-jpg">WebP a JPG</a>, <a href="/convertir-png-a-jpg">PNG a JPG</a>, <a href="/convertir-jpg-a-png">JPG a PNG</a> y <a href="/convertir-webp-a-png">WebP a PNG</a>.</p>']],
    faq: [['¿Puedo convertir HEIC o GIF?', 'Todavía no. La herramienta admite JPG, PNG y WebP como entrada. Si tu navegador no puede codificar WebP, te lo avisamos.']],
    related: ['/convertir-webp-a-jpg', '/convertir-png-a-jpg', '/comprimir-imagen'], guides: ['h06-webp-a-jpg'],
    keywords: ['convertir imagen', 'cambiar formato de imagen', 'convertir a jpg', 'convertidor de imágenes'],
  },
  {
    path: '/convertir-webp-a-jpg', name: 'WebP a JPG', short: 'Para apps y webs que no aceptan WebP',
    title: 'Convertir WebP a JPG gratis y sin subir archivos | Vélix',
    description: 'Pasa imágenes WebP a JPG para abrirlas en cualquier programa o subirlas donde no aceptan WebP. Varias a la vez, con calidad ajustable y sin subirlas.',
    h1: 'Convertir WebP a JPG',
    intro: 'Muchas webs guardan sus imágenes en WebP, pero algunos formularios, editores y programas antiguos solo aceptan JPG. Conviértelas aquí sin instalar nada.',
    config: convert('image/webp', 'image/jpeg', { background: true }),
    action: 'Convertir a JPG',
    how: ['Elige uno o varios archivos .webp.', 'Ajusta la calidad (85 % es un buen equilibrio) y el color de fondo si la imagen tiene partes transparentes.', 'Pulsa «Convertir a JPG» y descarga.'],
    sections: [['Lo que conviene saber', '<p>JPG no admite transparencia: las zonas transparentes del WebP se rellenan con el color que elijas (blanco por defecto). Un WebP animado se convierte en una imagen fija con su primer fotograma. Convertir no recupera calidad: el JPG no será más nítido que el WebP original.</p>']],
    faq: [['¿Por qué el JPG pesa más que el WebP?', 'WebP comprime mejor. A igual calidad visual, el JPG suele ocupar más. Si necesitas un peso concreto, usa después el compresor.']],
    related: ['/convertir-webp-a-png', '/comprimir-imagen', '/convertir-imagen'], guides: ['h06-webp-a-jpg'],
    keywords: ['webp a jpg', 'convertir webp a jpg', 'pasar webp a jpg', 'abrir archivo webp'],
  },
  {
    path: '/convertir-webp-a-png', name: 'WebP a PNG', short: 'Conserva la transparencia',
    title: 'Convertir WebP a PNG con transparencia | Vélix',
    description: 'Convierte WebP a PNG conservando la transparencia, para editar logotipos, stickers o recortes en programas que no abren WebP. Sin subir archivos.',
    h1: 'Convertir WebP a PNG',
    intro: 'Si tu WebP tiene fondo transparente (un logotipo, un sticker, un recorte), PNG lo conserva y lo abre prácticamente cualquier editor.',
    config: convert('image/webp', 'image/png'),
    action: 'Convertir a PNG',
    how: ['Elige uno o varios archivos .webp.', 'Pulsa «Convertir a PNG».', 'Descarga cada imagen o un ZIP con todas.'],
    sections: [['Transparencia y peso', '<p>PNG guarda la transparencia y no pierde calidad al volver a guardar, por eso es buena opción para seguir editando. A cambio, pesa más que WebP, sobre todo en fotografías. Si es una foto sin transparencia, <a href="/convertir-webp-a-jpg">WebP a JPG</a> te dará un archivo más ligero.</p>']],
    faq: [['¿Se mantiene el fondo transparente?', 'Sí. Las zonas transparentes del WebP siguen siéndolo en el PNG.']],
    related: ['/convertir-webp-a-jpg', '/convertir-png-a-jpg', '/recortar-imagen'], guides: ['h06-webp-a-jpg'],
    keywords: ['webp a png', 'convertir webp a png', 'webp a png transparente'],
  },
  {
    path: '/convertir-png-a-jpg', name: 'PNG a JPG', short: 'Archivos más ligeros con fondo a tu elección',
    title: 'Convertir PNG a JPG y elegir el color de fondo | Vélix',
    description: 'Convierte PNG a JPG para reducir el peso de capturas y fotos. Elige el color que sustituye a la transparencia y la calidad. Sin subir archivos.',
    h1: 'Convertir PNG a JPG',
    intro: 'Un PNG de una foto o una captura de pantalla puede pesar varias veces más que el mismo contenido en JPG. Conviértelo para enviarlo o subirlo más rápido.',
    config: convert('image/png', 'image/jpeg', { background: true }),
    action: 'Convertir a JPG',
    how: ['Elige uno o varios archivos .png.', 'Elige el color de fondo (sustituye a la transparencia) y la calidad.', 'Pulsa «Convertir a JPG» y descarga.'],
    sections: [['Cuándo no conviene', '<p>Si el PNG tiene texto pequeño, líneas finas o colores planos (un logotipo, un esquema), el JPG puede mostrar ruido alrededor de los bordes. En esos casos, sube la calidad al 90-95 % o mantén el PNG. Si necesitas conservar la transparencia, JPG no sirve.</p>']],
    faq: [['¿Qué pasa con el fondo transparente?', 'Se rellena con el color que elijas. Por defecto, blanco.']],
    related: ['/convertir-jpg-a-png', '/comprimir-imagen', '/convertir-imagen'], guides: [],
    keywords: ['png a jpg', 'convertir png a jpg', 'pasar png a jpg', 'png a jpeg'],
  },
  {
    path: '/convertir-jpg-a-png', name: 'JPG a PNG', short: 'Para editar sin perder más calidad',
    title: 'Convertir JPG a PNG gratis y sin subir fotos | Vélix',
    description: 'Convierte JPG a PNG cuando una web o un editor exige PNG o para editar sin volver a perder calidad. Explicamos qué cambia y qué no. Sin subir archivos.',
    h1: 'Convertir JPG a PNG',
    intro: 'Algunas plataformas piden PNG, y algunos flujos de edición lo prefieren porque no pierde calidad al guardar varias veces. Convierte tus JPG aquí.',
    config: convert('image/jpeg', 'image/png'),
    action: 'Convertir a PNG',
    how: ['Elige uno o varios archivos .jpg o .jpeg.', 'Pulsa «Convertir a PNG».', 'Descarga cada imagen o un ZIP con todas.'],
    sections: [['Lo que no hace esta conversión', '<p>Pasar de JPG a PNG no mejora la calidad ni quita los artefactos de compresión que ya tenga la foto: solo evita perder más al seguir editando. Tampoco crea un fondo transparente; para eso hace falta recortar el fondo. El PNG resultante pesará bastante más que el JPG.</p>']],
    faq: [['¿El PNG tendrá fondo transparente?', 'No. JPG no tiene transparencia, así que el PNG conserva el mismo fondo que la foto.']],
    related: ['/convertir-png-a-jpg', '/recortar-imagen', '/convertir-imagen'], guides: [],
    keywords: ['jpg a png', 'convertir jpg a png', 'jpeg a png'],
  },
  {
    path: '/redimensionar-imagen', name: 'Redimensionar imagen', short: 'Medidas exactas en píxeles y para redes',
    title: 'Redimensionar imágenes en píxeles online gratis | Vélix',
    description: 'Cambia el tamaño de tus imágenes a medidas exactas en píxeles o a los formatos de YouTube, Twitch, Discord, Instagram, Facebook y TikTok, sin subirlas.',
    h1: 'Redimensionar imágenes',
    intro: 'Escribe el ancho y el alto en píxeles o elige una medida de plataforma. Decide si la imagen se recorta para llenar el formato o se ajusta entera con bordes.',
    config: { engine: 'imagen', mode: 'resize', accept: allTypes, platforms: Object.keys(platforms) },
    action: 'Redimensionar',
    how: steps.batch('Redimensionar'),
    sections: [
      ['Rellenar, ajustar o estirar', '<p><strong>Rellenar</strong> ocupa todo el formato y recorta lo que sobra, centrado. <strong>Ajustar</strong> muestra la imagen entera y añade bordes del color que elijas. <strong>Estirar</strong> deforma la imagen para que encaje: úsalo solo si sabes que lo necesitas.</p>'],
      ['Medidas por plataforma', `<p>Tenemos páginas con las medidas, las zonas seguras y las fuentes de cada plataforma: ${['youtube', 'twitch', 'discord', 'instagram', 'facebook', 'tiktok'].map(p => `<a href="/redimensionar-imagen-${p}">${platforms[p].name}</a>`).join(', ').replace(/, ([^,]+)$/, ' y $1')}.</p>`],
    ],
    faq: [['¿Se pierde calidad al agrandar?', 'Al ampliar una imagen pequeña no se crea detalle nuevo: se verá más suave. Para un resultado nítido, parte de una imagen igual o mayor que la medida final.']],
    related: ['/recortar-imagen', '/comprimir-imagen', '/redimensionar-imagen-youtube'], guides: ['h04-medidas-youtube', 'h05-medidas-twitch-discord'],
    keywords: ['redimensionar imagen', 'cambiar tamaño de imagen en píxeles', 'reducir tamaño de foto', 'ajustar imagen a medida'],
  },
  ...Object.entries({
    youtube: { title: 'Redimensionar imagen para YouTube: miniatura y banner | Vélix', description: 'Ajusta tu imagen a 1280 × 720 px para miniaturas, al banner del canal o a la foto de perfil de YouTube. Con fuentes y zonas seguras, sin subir archivos.', intro: 'Prepara la miniatura de tu vídeo, el banner del canal o la foto de perfil con la medida exacta. La imagen se procesa en tu navegador.', keywords: ['tamaño miniatura youtube', 'medidas banner youtube', 'redimensionar miniatura youtube', 'miniatura youtube 1280x720'], guides: ['h04-medidas-youtube'] },
    twitch: { title: 'Redimensionar imagen para Twitch: banner, perfil y paneles | Vélix', description: 'Ajusta tus imágenes al banner de 1200 × 480 px, la foto de perfil y los paneles de 320 px de Twitch. Con la fuente de cada medida y sin subir archivos.', intro: 'Prepara el banner, la foto de perfil y los paneles de tu canal de Twitch. Cada medida indica de dónde sale.', keywords: ['tamaño banner twitch', 'medidas paneles twitch', 'foto de perfil twitch tamaño'], guides: ['h05-medidas-twitch-discord'] },
    discord: { title: 'Redimensionar imagen para Discord: banner e icono | Vélix', description: 'Ajusta imágenes al banner de servidor de 960 × 540 px, al icono de 512 × 512 px y al banner de perfil de Discord. Con fuentes y sin subir archivos.', intro: 'Prepara el banner y el icono de tu servidor o el banner de tu perfil de Discord con la medida adecuada.', keywords: ['tamaño banner discord', 'icono servidor discord tamaño', 'banner perfil discord medidas'], guides: ['h05-medidas-twitch-discord'] },
    instagram: { title: 'Redimensionar imagen para Instagram: 4:5, 3:4 e historias | Vélix', description: 'Ajusta fotos a 1080 × 1350 (4:5), 1080 × 1440 (3:4), cuadrado o historias de Instagram. Te explicamos el recorte 3:4 del perfil. Sin subir archivos.', intro: 'Prepara publicaciones verticales, cuadradas o historias sin que Instagram recorte lo importante.', keywords: ['tamaño foto instagram', 'medidas publicación instagram 4:5', 'instagram 3:4', 'tamaño historia instagram'], guides: [] },
    facebook: { title: 'Redimensionar imagen para Facebook: portada y enlaces | Vélix', description: 'Ajusta imágenes a la portada de Facebook (820 × 312 px y vista móvil) y a las imágenes de enlaces de 1200 × 630 px, con fuentes y sin subir archivos.', intro: 'Prepara la portada de tu página o perfil y la imagen que aparece al compartir un enlace.', keywords: ['tamaño portada facebook', 'medidas imagen facebook 1200x630', 'portada facebook móvil'], guides: [] },
    tiktok: { title: 'Redimensionar imagen para TikTok: 9:16 y foto de perfil | Vélix', description: 'Ajusta tus imágenes al formato vertical 1080 × 1920 px (9:16) y a la foto de perfil de TikTok, con la fuente de cada medida y sin subir archivos.', intro: 'Prepara fotos y portadas verticales a pantalla completa o tu foto de perfil para TikTok.', keywords: ['tamaño foto tiktok', 'medidas tiktok 1080x1920', 'foto de perfil tiktok tamaño'], guides: [] },
  }).map(([id, p]) => ({
    path: `/redimensionar-imagen-${id}`, name: `Imagen para ${platforms[id].name}`, short: platforms[id].presets.map(x => x.label.toLowerCase()).slice(0, 2).join(' y '), platform: id,
    title: p.title, description: p.description, h1: `Redimensionar imágenes para ${platforms[id].name}`, intro: p.intro,
    config: { engine: 'imagen', mode: 'resize', accept: allTypes, platforms: [id] },
    action: 'Redimensionar',
    how: [`Elige el formato de ${platforms[id].name} que necesitas.`, 'Añade tu imagen y decide si se recorta (rellenar) o se ajusta con bordes.', 'Pulsa «Redimensionar» y descarga el resultado.'],
    sections: [],
    faq: [['¿Las medidas son oficiales?', 'Cada medida indica su fuente y si es oficial o de guías de terceros. Las plataformas cambian sus formatos sin aviso: comprueba la vista previa al subir la imagen.']],
    related: ['/redimensionar-imagen', '/recortar-imagen', '/comprimir-imagen'], guides: p.guides, keywords: p.keywords,
  })),
  {
    path: '/recortar-imagen', name: 'Recortar imagen', short: 'Proporciones libres o fijas, giro y volteo',
    title: 'Recortar imágenes online gratis y sin subirlas | Vélix',
    description: 'Recorta tus fotos con proporción libre o fija (1:1, 4:5, 16:9, 9:16), gíralas y voltéalas en tu navegador, sin subirlas y sin marcas de agua.',
    h1: 'Recortar imágenes',
    intro: 'Elige la zona que quieres conservar arrastrando el marco. Usa una proporción fija para redes sociales o recorta libremente.',
    config: { engine: 'recortar', accept: allTypes },
    action: 'Recortar y descargar',
    how: ['Elige una imagen JPG, PNG o WebP.', 'Elige una proporción, mueve el marco y ajusta sus esquinas. Si hace falta, gira o voltea la imagen.', 'Elige el formato de salida y pulsa «Recortar y descargar».'],
    sections: [['Con teclado', '<p>Con el marco seleccionado, las flechas lo mueven 10 px (1 px con Mayús).</p>']],
    faq: [['¿Recortar reduce la calidad?', 'En PNG, no. En JPG y WebP la imagen se vuelve a comprimir con calidad alta (92 %).']],
    related: ['/redimensionar-imagen', '/comprimir-imagen', '/redimensionar-imagen-instagram'], guides: [],
    keywords: ['recortar imagen', 'recortar foto online', 'recortar imagen 1:1', 'girar imagen'],
  },
  {
    path: '/imagenes-a-pdf', name: 'Imágenes a PDF', short: 'Une fotos en un PDF A4 o carta',
    title: 'Convertir imágenes a PDF gratis y sin subirlas | Vélix',
    description: 'Une hasta 10 fotos JPG, PNG o WebP en un solo PDF de tamaño A4 o carta, en el orden que elijas. Sin subir archivos: ideal para documentos.',
    h1: 'Convertir imágenes a PDF',
    intro: 'Junta fotos de documentos, recibos o apuntes en un PDF para enviarlo o subirlo a un trámite. Como no se suben a ningún servidor, sirve también para documentos personales.',
    config: { engine: 'pdf', accept: allTypes },
    action: 'Crear PDF',
    how: ['Elige hasta 10 imágenes (80 MB en total).', 'Ordénalas con los botones de subir y bajar y elige el tamaño de página.', 'Pulsa «Crear PDF» y descarga el archivo.'],
    sections: [['Cómo se colocan las imágenes', '<p>Cada imagen ocupa una página, centrada con un margen pequeño. Las imágenes horizontales van en una página horizontal. La transparencia se rellena de blanco.</p>']],
    faq: [['¿Desde el móvil funciona?', 'Sí. Puedes elegir fotos de la galería o hacerlas con la cámara desde el selector de archivos del teléfono.']],
    related: ['/comprimir-imagen', '/recortar-imagen', '/extraer-texto'], guides: [],
    keywords: ['imágenes a pdf', 'convertir fotos a pdf', 'jpg a pdf', 'pasar fotos a pdf desde el celular'],
  },
  {
    path: '/extraer-texto', name: 'Extraer texto', short: 'Copia el texto de una foto (OCR)',
    title: 'Extraer texto de una imagen gratis, sin subirla | Vélix',
    description: 'Copia el texto de una foto o captura con reconocimiento óptico de caracteres (OCR) en español o inglés, en tu navegador y sin subir la imagen.',
    h1: 'Extraer texto de una imagen',
    intro: 'Convierte en texto editable lo que aparece en una foto, una captura o un documento escaneado. El reconocimiento se hace en tu dispositivo con Tesseract.',
    config: { engine: 'ocr', accept: allTypes },
    action: 'Extraer texto',
    how: ['Elige una imagen con texto.', 'Elige el idioma del texto.', 'Pulsa «Extraer texto»; después copia el resultado o descárgalo en .txt.'],
    sections: [['Para mejores resultados', '<p>La primera vez se descargan el motor (unos 3,9 MB) y el idioma (2,1 MB el español; 3 MB el inglés), desde este mismo sitio. Funciona mejor con texto impreso, bien iluminado y recto. Recorta antes la zona de texto con la <a href="/recortar-imagen">herramienta de recorte</a>. La letra manuscrita y los textos muy pequeños suelen dar errores: revisa siempre el resultado.</p>']],
    faq: [['¿Qué idiomas reconoce?', 'Español e inglés.']],
    related: ['/recortar-imagen', '/imagenes-a-pdf', '/convertir-imagen'], guides: [],
    keywords: ['extraer texto de imagen', 'copiar texto de una foto', 'ocr online', 'imagen a texto'],
  },
];

for (const t of tools) {
  t.privacy = privacy;
  if (t.title.length > 70) throw new Error(`Título demasiado largo: ${t.path}`);
  if (t.description.length > 170) throw new Error(`Descripción demasiado larga: ${t.path}`);
}
export const toolPaths = tools.map(t => t.path);
export const toolHub = { path: '/herramientas', title: 'Vélix Herramientas: editar imágenes gratis y en privado', description: 'Herramientas gratuitas para comprimir, convertir, redimensionar y recortar imágenes, quitar metadatos, crear PDF y extraer texto, sin subir tus archivos.' };
export const formatName = type => formats[type];
// Herramientas evaluadas y aún no publicadas (ver docs/vlx-tools-002/EVALUACION.md).
export const upcoming = [
  { name: 'HEIC a JPG', note: 'En evaluación: necesita un decodificador en WebAssembly con licencia compatible.' },
  { name: 'Marca de agua', note: 'En evaluación: texto o logotipo sobre tus imágenes, en el navegador.' },
];
