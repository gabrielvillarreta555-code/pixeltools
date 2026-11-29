# VX-LAUNCH-001 · Artículos retenidos en producción

28/11/2026.

## Por qué están retenidos

**Regla vigente:** un artículo con alguna fuente de «Consulta asistida» y sin `"humanReview": "done"` no se publica en producción. El build los excluye, elimina los enlaces que apuntan a ellos y los quita del sitemap.

**Verificado en la build de producción:** los 8 devuelven 404 y no aparecen en `sitemap.xml`. En la vista previa siguen visibles para su revisión.

**Para liberar uno**, una persona debe:
1. abrir cada URL de la tabla;
2. confirmar que la cita aparece tal cual, o corregir el texto;
3. cambiar en la fuente «Consulta asistida (ChatGPT) del 27/11/2026…» por «Leído directamente el DD/MM/AAAA»;
4. añadir `"humanReview": "done"` en el frontmatter;
5. ejecutar `npm run build`, `npm test` y `npm run test:seo`.

## Qué hay que confirmar en cada uno

| Artículo | Ruta | Fuentes a confirmar | Qué comprobar |
|---|---|---|---|
| 31 | `/tecnologia/antutu-sirve-para-videojuegos` | antutu.com/en/doc/129591.htm; support.benchmarks.ul.com (artículo 44002134931) | Que la V10 incluye escenas de Unreal y Vulkan, y que V9 y V10 no son comparables. La fórmula de estabilidad de UL y que el 97 % se refiere a PC |
| 32 | `/tecnologia/gta-san-andreas-precio-google-play` | Ficha de Google Play `com.rockstargames.gtasa`; Android Authority (21/12/2013); Gameranx (salida de Netflix) | Que es de pago y tiene compras integradas. Los 6,99 USD de lanzamiento. La fecha de salida de Netflix, el 12/12/2025 |
| 33 | `/rendimiento/modo-juego-android-como-funciona` | samsung.com/au (Game Booster); mi.com KA-03436 (Game Turbo) | La descripción de Game Booster y la lista de optimizaciones de Game Turbo |
| 34 | `/rendimiento/redmi-sin-modo-juego-game-turbo` | mi.com KA-710923, KA-710924, KA-529999, KA-492711, KA-515623, KA-03436; Xiaomitime | Las frases exactas «doesn't support Game Turbo» del Redmi 12 y del 12C. Que el Note 14 sea compatible. La ruta Seguridad → Game Turbo |
| 35 | `/rendimiento/ram-virtual-mejora-juegos` | samsung.com/ca (RAM Plus); mi.com KA-541717 | Que Samsung dice que es más lenta y no garantiza rendimiento. La fecha de la página, el 03/11/2026 |
| 36 | `/rendimiento/juego-pierde-fps-despues-de-minutos` | Soporte de Garena (Singapur); UL Benchmarks; Notebookcheck (02/02/2022) | Los tres consejos de Garena. La caída de alrededor del 37 % del OnePlus 10 Pro |
| 37 | `/tecnologia/mismo-procesador-distinto-rendimiento` | Notebookcheck (02/02/2022) | Que el Xiaomi 12 Pro cerró la prueba hacia los 17 minutos y la caída de alrededor del 37 % del OnePlus |
| 40 | `/tecnologia/como-elegir-telefono-para-jugar` | Soporte de Garena (Singapur); blog de Supercell (01/10/2024) | Que hay que evitar jugar mientras carga. El fin del soporte de Android 5 y 6 |

**Cuánto lleva:** unas 22 fuentes, a dos o tres minutos cada una. Es una sola sesión de revisión, sin volver a escribir los artículos.

Desde este entorno no es posible: los dominios de Xiaomi, Samsung, Garena, UL y Notebookcheck están bloqueados para la red del agente. **No se ha marcado ningún artículo como revisado.**

## Otros pendientes editoriales

- **38** (cámara de vapor): sigue en borrador. Le faltan las fuentes F26 y F27.
- **Guías de compra por presupuesto:** bloqueadas hasta que haya precios observados, con producto, importe, moneda, mercado, tienda, enlace y fecha.
