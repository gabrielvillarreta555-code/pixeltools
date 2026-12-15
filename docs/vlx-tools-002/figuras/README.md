# Vélix Herramientas · Figuras del índice (15/12/2026)

Petición del CEO: «Agrégale figuras así como la imagen de referencia». La referencia es una captura de un rediseño de `/herramientas` enviada desde el teléfono.

## Qué se añade

- **Ilustración principal:** un portátil con una foto en edición y fotos flotando. Es un SVG propio, en línea y decorativo (`aria-hidden`), no una imagen generada con IA.
- **Etiquetas:** «Gratis», «Privadas» y «Sin registro». Las tres son ciertas: las herramientas no cuestan nada, procesan los archivos en el navegador y no piden cuenta.
- **Un icono de color por herramienta:** 17 iconos SVG propios en `scripts/editorial/tool-icons.mjs`. También aparecen en las tarjetas «Otras herramientas» de cada página.
- **Iconos en los títulos de sección y flecha en cada tarjeta.**

## Diferencias con la referencia, y por qué

- **Plataformas (YouTube, Twitch, Discord, Instagram, Facebook y TikTok):** usan figuras genéricas (pantalla con reproducción, chat, auriculares, cámara, personas, nota musical), no sus logotipos. Vélix no está afiliado a ellas y las páginas lo dicen.
- **Menú:** no se añaden «Personajes», «Clanes» ni «Eventos», porque esas secciones no existen.
- **Móvil:** las tarjetas van en una columna para que el texto se lea a 390 px. Desde 560 px pasan a ser varias columnas.

## Pruebas (Chromium, `wrangler pages dev`)

- **Vitest:** 160/160 (nueva prueba: cada herramienta tiene icono y ningún SVG carga recursos externos).
- **`test:seo`:** vista previa con 136 rutas, OK.
- **`test:e2e:herramientas`:** OK, 8 motores y 18 páginas a 390 y 1440 px.
- **`test:e2e`:** OK, 136 rutas y 4 anchos.
- **Lighthouse 12.8.2 de laboratorio, móvil, en `/herramientas`:**
  - rendimiento 100, accesibilidad 100, buenas prácticas 100;
  - LCP 1,4 s, CLS 0, TBT 0 ms;
  - HTML del índice: 31,4 KB (6,3 KB en gzip).
- **Sin desbordamiento horizontal** a 390 ni a 1440 px.

Capturas: `indice-movil.jpg` e `indice-escritorio.jpg`.

**No ejecutado:** Safari, iOS, Firefox ni dispositivos reales.

## Ajuste móvil (15/12/2026, segunda petición del CEO)

Petición: un menú horizontal desplazable, una ilustración un 40 % más pequeña, menos espacio vertical y tarjetas compactas en dos columnas. El escritorio, las funciones y las URL no cambian.

- **Menú en móvil (≤ 700 px):** las cuatro filas pasan a una sola fila desplazable con desvanecido a la derecha. Se aplica a todo el sitio, porque el menú es común. Un script en línea de 170 bytes desplaza el menú hasta la sección actual al cargar, sin JS extra en el presupuesto. Las páginas de videojuegos solo cambian en el menú.
- **Índice en teléfono (≤ 560 px):**
  - La ilustración pasa de unos 320 px a 184 px de ancho (−42 %) y queda junto a las etiquetas, que van apiladas.
  - Menos márgenes en la cabecera y en las secciones.
  - Tarjetas en dos columnas con el icono arriba (38 px), título de 14,4 px y descripción de 12 px. Si una sección tiene una sola herramienta, su tarjeta ocupa todo el ancho.
- **Resultado a 390 px:**
  - La primera tarjeta empieza a 538 px del inicio (antes, a unos 995 px).
  - La página mide 3235 px de alto (antes, 4327; −25 %).
  - Sin desbordamiento horizontal a 360 ni a 390 px.
- **Pruebas:**
  - Vitest 160/160; `test:seo`, `test:e2e:herramientas` y `test:e2e` OK, todo en Chromium.
  - Lighthouse móvil de laboratorio en `/herramientas`: 100/100/100, LCP 1,2 s, CLS 0.

Capturas: `indice-movil.jpg`, `menu-movil-videojuegos.jpg` e `indice-escritorio-sin-cambios.jpg`.
