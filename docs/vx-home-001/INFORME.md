# VX-HOME-001 · Reorganización de la portada y tres nuevos universos

28/11/2026. Rama `vx-ed-004` (PR #21). **No se ha fusionado ni publicado.**

## 1. Portada

El orden nuevo es:
1. **Universos de videojuegos**: «Elige tu universo».
2. Últimas noticias.
3. Actualizaciones y eventos.
4. Estrategias y guías.
5. Tecnología y rendimiento.

Detalles:
- Se retiran el bloque principal de noticias, la lista «En el radar» y el bloque «Juega con más contexto».
- La navegación superior, la identidad VX-DESIGN-003 y el cierre «Menos ruido. Más juego.» se mantienen.
- Las secciones 2 a 4 muestran primero lo más reciente.
- **Tarjeta de universo:** portada panorámica, nombre grande en blanco sobre la imagen y una sola barra con los colores de la portada (o los del juego, si aún no tiene imagen).
  - En escritorio, tres columnas.
  - En móvil, dos columnas. El noveno universo ocupa todo el ancho, de modo que los nueve caben casi en la primera pantalla.
- La página `/juegos/` usa la misma tarjeta.

## 2. Nueve universos

Se añaden **Call of Duty: Mobile**, **EA Sports FC Mobile** y **Clash of Clans**. Cada uno tiene:
- su página `/juegos/{id}/`;
- su paleta intensa;
- su ambientación de cabecera: táctica, de estadio o medieval.

**Regla de publicación.** Un universo solo se publica, y solo aparece en la portada y en el sitemap, si tiene artículos en ese modo. Lo comprueba `test:seo`.

## 3. Quince artículos nuevos (52–66)

| Universo | Noticia | Actualización o evento | Estrategias | Guía |
|---|---|---|---|---|
| Call of Duty: Mobile | Mundial 2026 en Ciudad de México (4–6/12) | Temporada 10: Verdansk y Gulag (11/11) | Gulag; facciones de Verdansk Convergence | Canjear códigos |
| EA Sports FC Mobile | RYU77, campeón del primer Mundial de FC Pro Mobile (Seúl, 21–25/10) | Rango 6 con Elite Rank Up Points (19/11) | A quién subir a rango 6; PlayStyles plata y oro | Subir a un jugador a rango 6 |
| Clash of Clans | Clash of Titans: Ayuntamiento 19 (16/11) | Equipamiento legendario: Hacha de Ventisca | Escuadras; atacar las nuevas defensas | Bonificación de estrellas |

### Cómo se verificaron

- **Las webs oficiales están bloqueadas desde este entorno:** callofduty.com, ea.com, supercell.com, Google Play y App Store. Todo se contrastó mediante búsqueda web, con la URL oficial o especializada de cada dato.
- **Por eso, cada fuente está declarada como «Consulta asistida».** Según la política vigente, **los 15 quedan retenidos en producción** hasta que una persona confirme las citas y marque `"humanReview": "done"`.
- **No incluimos los datos en los que las fuentes no coinciden:**
  - el subcampeón de Seúl;
  - los premios de la clasificatoria de Garena;
  - el coste de los Elite Rank Up Points;
  - el coste y el tiempo de mejora del Ayuntamiento 19;
  - la fecha del evento del Hacha de Ventisca;
  - la temporada 11 de CODM.
- **Precios:** no se cita ningún precio, por ejemplo el pase opcional de Clash of Clans, porque la política exige mercado, tienda y fecha.

### Consecuencia en producción

Hoy la build de producción tiene los mismos **42 artículos, 6 universos y 60 URL** que antes: los nuevos universos no salen vacíos. En la vista previa aparecen 65 artículos, 9 universos y 86 rutas.

## 4. Pruebas

| Prueba | Resultado |
|---|---|
| `npm test` | 50 de 50 correctas (catálogo de 9 temas con ambientación propia; 65 artículos en la vista previa) |
| `npm run test:seo` | Correcto en vista previa (86 rutas) y en producción (60 rutas, sin universos vacíos ni artículos retenidos en el sitemap) |
| `npm run test:e2e` | Correcto: 86 rutas sin JS, búsqueda, teclado, 410 y 404 |
| Desbordamiento | 0 en 86 rutas a 320, 390, 768 y 1440 px. 0 errores de JS |

**No ejecutado:** Safari, Firefox, dispositivos reales y el dominio real.

## 5. Capturas

`capturas/`, a 390 y 1440 px:
- la portada;
- `/juegos/`;
- los tres universos nuevos;
- un artículo de Clash of Clans.

Son de la **vista previa**, que incluye los artículos retenidos.

## 6. Para publicar los tres universos

1. Revisar las citas de los artículos 52–66. Ver `IMAGENES_PENDIENTES.md` y las fuentes de cada artículo.
2. Entregar las portadas de universo, prioridad 1 del inventario.
3. Aprobar el PR.
