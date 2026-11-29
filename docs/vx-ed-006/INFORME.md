# VX-ED-006 · Expansión editorial de Vélix 3.0: informe

29/11/2026. Rama `vx-ed-006`, creada desde `main` (`a9fd844`). Sin cambios de diseño y sin eliminar contenido.

## Resultado

**20 artículos nuevos (67–86).**
- **8 pueden publicarse ya.** Todas sus fuentes son oficiales y las leímos directamente.
- **12 quedan retenidos en producción.** Dependen de webs que no se pueden abrir desde este entorno (Rockstar, Garena, Epic, Supercell, RoyaleAPI, Roblox Help y los fabricantes). Esas fuentes se consultaron mediante búsqueda web y están declaradas como «Consulta asistida». Según la política vigente, el build no los publica hasta que una persona confirme las citas y marque `"humanReview": "done"`.

Al fusionar, **producción pasaría de 42 a 50 artículos** y el sitemap, de 60 a 68 URL.

## Artículos que pueden publicarse (8)

| N.º | Sección o juego | Título | Fuentes leídas directamente |
|---|---|---|---|
| 67 | Rendimiento | Latencia en juegos móviles: toque, imagen y sonido | Android Developers (latencia de audio, renderizado, Frame Pacing y Thermal API) |
| 68 | Tecnología | Juegos de Android de 32 y 64 bits: qué cambia para ti | Android Developers (requisito de 64 bits) |
| 69 | Tecnología | Pantallas de 90 y 120 Hz: cómo se elige la frecuencia | Android Developers (API de frecuencia de fotogramas) |
| 70 | Tecnología | Adreno y Mali: las dos familias de GPU de Android | Android Developers (dispositivos compatibles con AGI) |
| 71 | Roblox · Rendimiento | ¿Por qué una experiencia de Roblox va lenta y otra no? | Roblox Creator Docs (repositorio oficial) |
| 72 | Minecraft | Reglas de juego de Minecraft Bedrock para sobrevivir | Microsoft Learn, Minecraft Creator (repositorio oficial) |
| 73 | Minecraft | Copiar construcciones en Minecraft Bedrock con comandos | Microsoft Learn, Minecraft Creator: `/clone`, `/fill` y `/structure` |
| 86 | Rendimiento | ¿Qué limita los FPS de un juego: el procesador o la gráfica? | Roblox Creator Docs y Android Developers |

## Artículos retenidos hasta la revisión humana (12)

| N.º | Juego o sección | Título | Qué hay que confirmar |
|---|---|---|---|
| 74 | GTA VI | ¿Cuánto ocupa GTA VI? | Los «hasta 212 GB» de la precarga en PS5, en Rockstar Newswire |
| 75 | GTA VI | Leonida, el mapa de GTA VI: sus seis regiones | Las seis regiones y su descripción en las páginas oficiales de Rockstar (hoy citadas por guías de fans) |
| 76 | Free Fire | Sensibilidad en Free Fire: cómo encontrar la tuya | Que Garena no publica un valor oficial (el artículo no da cifras) |
| 77 | Free Fire | Free Fire Daybreak: el anime se estrena en la CCXP | Estreno del 5/12 en la CCXP (Anime News Network) |
| 78 | Fortnite | Fortnite «Out of Time» | Anuncio de Epic del 24/11; fecha y hora del 5/12 a las 14:00 ET |
| 79 | Fortnite | Cómo prepararte para un evento en directo de Fortnite | Datos de la actualización 43.11 y de la prueba de servidores |
| 80 | Clash Royale | Cómo ajustar tu mazo cuando llega un balance | Calendario de los ajustes preliminares (RoyaleAPI) |
| 81 | Clash Royale | Clash Royale presenta al Rey Bárbaro | Datos de TV Royale: 7 de elixir, pasiva y habilidad, temporada del 7/12 |
| 82 | Tecnología | Snapdragon 8 Elite Gen 5 o Dimensity 9500 | Las GPU Adreno 840 y Mali-G1 Ultra en las fichas oficiales de Qualcomm y MediaTek |
| 83 | Tecnología | Teléfonos gaming: ventilador, refrigeración y batería | Especificaciones de RedMagic (11 Pro y 12 Pro) |
| 84 | Roblox | Etiquetas de madurez de Roblox | Grupos de edad y reglas de la documentación de Roblox |
| 85 | Rendimiento | ¿Qué hace el modo juego del iPhone? | Texto de la historia de Apple en la App Store |

## Criterios aplicados

- **Sin temas repetidos.** Por ejemplo:
  - el balance de diciembre de Clash Royale ya estaba en el 17, así que el 80 es un método y el 81 trata un tema nuevo;
  - el *drop* Deep Freeze de Minecraft ya estaba en el 21.
- **Sin datos dudosos.** No se incluye nada en lo que las fuentes no coinciden:
  - valores de sensibilidad de Free Fire;
  - frecuencias de las GPU;
  - fecha y contenido del Capítulo 8 de Fortnite;
  - desbloqueo del Rey Bárbaro;
  - especificaciones de los ROG Phone.
- **Sin precios.** Ningún artículo da precios, porque la política exige mercado, tienda y fecha.
- **Títulos y descripciones.** Títulos de 60 caracteres o menos y descripciones de 160 o menos.
- **Enlaces internos.**
  - Los artículos publicables solo enlazan a artículos publicados.
  - Los enlaces a artículos retenidos se eliminan automáticamente en producción.
- **Lectura continua.** Los artículos nuevos no usan tablas ni diagramas.
- **Tecnología.** Los artículos de tecnología declaran que no hubo prueba propia (`handsOn: false`).

## Pruebas

| Prueba | Resultado |
|---|---|
| `npm test` | 50 de 50 correctas (catálogo actualizado a 85 artículos) |
| `npm run test:seo` | Correcto en vista previa (106 rutas) y en producción (68 rutas, 50 artículos y 35 retenidos) |
| `npm run test:e2e` | Correcto: 106 rutas sin JS, búsqueda, teclado, 410 y 404 |
| Desbordamiento horizontal | 0 en 106 rutas a 320, 390, 768 y 1440 px. 0 errores de JS |

**No ejecutado:** Safari, Firefox, dispositivos reales y el dominio real.

## Imágenes

Ningún artículo nuevo tiene imagen todavía. Todos usan la portada de color del diseño aprobado. En `IMAGENES.md` hay una descripción para generar cada una (20 en total).
