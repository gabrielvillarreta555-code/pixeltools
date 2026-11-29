# VX-DESIGN-003 · Rediseño editorial: informe

28/11/2026. Rama `vx-ed-004` (PR #21). **No se ha fusionado ni desplegado en producción**: queda a la espera de la aprobación visual del CEO.

**Estado de partida:** no existe ningún documento VX-LAUNCH-003 en el repositorio. El último estado registrado es VX-LAUNCH-002 (`docs/vx-launch-002/`).

## Qué cambió

**Componentes reutilizables** (en `scripts/editorial/template.mjs`):
- `card()`: la misma tarjeta en portada, universos, listados, Rendimiento, Tecnología y «Más en…».
- `cover()`: la portada panorámica.
- `articleBody()`: la página de los 50 artículos, tanto de videojuegos como de tecnología.
- `colorsFor()`: los tres colores de cada pieza.

**Tarjetas:**
- Portada 16:9 sobre fondo oscuro, con esquinas redondeadas.
- Una barra fina de color debajo de la imagen.
- Categoría con el color de la pieza, título grande en blanco, descripción y fecha.
- Un resplandor de color alrededor de la tarjeta.
- Toda la tarjeta es un único enlace al artículo.
- En móvil se muestran a una columna y a ancho completo.

**Artículo:**
- Portada panorámica arriba, a ancho completo.
- Juego o sección, con enlace, y tipo de artículo.
- Título grande en blanco.
- **Una sola barra** fina de color con transición suave entre sus colores.
- Fecha y tiempo de lectura.
- Texto blanco a 1,2 rem (1,1 rem en móvil), con columna de lectura de unos 760 px.
- Subtítulos moderados.
- Se ha quitado:
  - el lateral;
  - la ruta de navegación visible (la ruta para buscadores se conserva en los datos estructurados);
  - el recuadro de «Lo esencial», que pasa a ser el primer párrafo, destacado.
- Los diagramas de pasos y de costes de elixir se muestran ahora como **listas de texto**: sin círculos, barras ni gráficos.
- **Fuentes, alcance y declaración de pruebas** siguen completas, en formato discreto al final del artículo.
- Debajo, «Más en [juego o sección]» con hasta tres tarjetas.

**Color dinámico:**
- `npm run palettes` extrae de cada imagen registrada sus tres tonos dominantes y los lleva a colores puros (saturación al 100 %). Los ordena para que la transición sea suave.
- El resultado se guarda en `scripts/editorial/palettes.json`, para que el build no dependa de un navegador.
- **Con portada,** mandan los colores de la imagen.
- **Sin portada,** se usa la paleta intensa del juego (`vivid` en `themes.mjs`) o la de Rendimiento o Tecnología.
- La barra se interpola en el espacio de color OKLCH, lo que evita los tonos sucios entre colores lejanos.
- Los acentos de los seis juegos pasan de tonos pastel a tonos saturados, manteniendo un contraste mínimo de 4,5:1.

**Se conserva:**
- todas las rutas;
- el SEO: títulos, descripciones, canonical, datos estructurados y sitemap;
- la búsqueda;
- los 410;
- la retención de los artículos pendientes;
- las imágenes y sus pies de procedencia (IA y Supercell).

La cabecera, el menú y el pie no cambian.

## Pruebas

| Prueba | Resultado |
|---|---|
| `npm test` | 50 de 50 correctas. Hay 2 nuevas: paletas intensas de cada imagen; colores y barra única en cada tarjeta y artículo |
| `npm run test:seo` | Correcto en vista previa (68 rutas) y en producción (60 rutas, sin los artículos retenidos) |
| `npm run test:e2e` | Correcto: 68 rutas sin JS, búsqueda, teclado, 410 y 404 |
| Desbordamiento horizontal | 0 en las 68 rutas a 320, 390, 768 y 1440 px. 0 errores de JS |
| Lighthouse 12.2.1, móvil simulado, local | Portada, artículo de Free Fire y artículo de Tecnología: rendimiento 100, accesibilidad 100, prácticas recomendadas 100. LCP entre 1,2 y 1,7 s. CLS 0 |

**No ejecutado:** Safari, Firefox, dispositivos reales y el dominio real.

## Capturas

`capturas/`, a 390 y 1440 px, tomadas de la build servida con Wrangler Pages:
- **Portada:** `inicio`.
- **Para cada juego (GTA VI, Free Fire, Minecraft, Fortnite, Roblox y Clash Royale):** su página de universo y un artículo.
- **Tecnología:** la sección y un artículo.

## Límites y siguiente paso

- **Portadas:** solo 9 artículos (más el arte de Clash Royale) tienen imagen. El resto muestra una **portada de color**, con los colores del juego y su nombre. No es una imagen inventada. Para tener portadas fotográficas en todo el sitio hacen falta las imágenes de los prompts de `docs/vx-media-002-politica/PROMPTS.md`. Se integran sin tocar el diseño y su color se extrae con `npm run palettes`.
- **Tono editorial:** el diseño no cambia los textos. Hacerlos más ágiles para un público joven (descripciones con gancho, párrafos más cortos, menos tablas) es trabajo de contenido. Hay que hacerlo artículo por artículo para no perder precisión, y se propone como fase aparte.
- **Tablas:** se mantienen en los artículos que las usan, como texto sin adornos. Quitarlas por completo requeriría reescribir esos artículos.
