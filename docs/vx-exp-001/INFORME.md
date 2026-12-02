# VX-EXP-001 · Expansión de Vélix Gaming: diez universos nuevos

Orden del CEO de Blue Lab Studios del 02/12/2026, con autorización para implementar, integrar en `main` y publicar tras las validaciones.

## Universos nuevos

| Identificador (`game`) | Universo | Categorías (`context`) | Imagen de cabecera |
|---|---|---|---|
| `resident-evil` | Resident Evil | Remakes · Supervivencia · Guías | Portada de texto |
| `assassins-creed` | Assassin's Creed | Entregas · Historia · Guías | Portada de texto |
| `red-dead-redemption` | Red Dead Redemption | Red Dead Redemption 2 · Red Dead Online · Guías | Portada de texto |
| `battlefield` | Battlefield | Temporadas · Clases · Estrategias | Portada de texto |
| `counter-strike` | Counter-Strike 2 | Actualizaciones · Competición · Estrategias | Portada de texto |
| `valorant` | Valorant | Agentes · Actos · Estrategias | **Arte oficial de Riot Games** |
| `ea-sports-fc` | EA Sports FC (consolas y PC) | Ultimate Team · Carrera · Guías | Portada de texto |
| `the-elder-scrolls` | The Elder Scrolls | Skyrim · The Elder Scrolls Online · Guías | Portada de texto |
| `god-of-war` | God of War | Ragnarök · Mitología · Guías | Portada de texto |
| `call-of-duty` | Call of Duty (PC y consolas) | Temporadas · Warzone · Estrategias | Portada de texto |

- **Identidad:** cada tema tiene colores, tipografía, encabezado (`heading-*`), textura (`texture-*`), tarjeta, decoración y paleta intensa propios. Los acentos superan un contraste de 4,5:1 sobre su fondo (prueba automática). El CSS añadido son 20 reglas por tema en `src/style.css`; el diseño general no cambia.
- **Plantilla y navegación:** la misma arquitectura que los nueve universos existentes: página `/juegos/<id>/`, navegación de contexto, actualidad, guías, archivo y artículos `/juegos/<id>/<slug>`.
- **Versiones móviles:** `call-of-duty` ↔ `call-of-duty-mobile` y `ea-sports-fc` ↔ `ea-sports-fc-mobile` son universos distintos, con descripciones que lo indican y enlace cruzado (`sibling`) en la navegación cuando ambos están publicados.
- **Publicación:** se mantiene la regla VX-HOME-001: un universo aparece en el sitio con su primer artículo publicado. No se han creado artículos de relleno, así que los diez universos quedan preparados y no visibles hasta que llegue su contenido. Para revisarlos en una vista previa: `INCLUDE_EMPTY_UNIVERSES=1 npm run build`, opción prohibida en el build indexable.

## Imágenes: verificación de permisos (02/12/2026)

Sin imágenes generadas con IA, por orden expresa del CEO para esta expansión. Solo se usa una imagen cuando la política oficial del editor permite el uso de forma comprobable.

| Universo | Política consultada | Resultado |
|---|---|---|
| Valorant | Página de medios de VALORANT y «Legal Jibber Jabber» de Riot | **Permitido.** La página ofrece sus archivos a prensa y creadores: «if you see it here it's yours to use». Riot prohíbe sus logotipos en sitios web, por eso se descartaron los fondos con el logotipo. Aviso obligatorio publicado. Antes de monetizar con anuncios, confirmarlo con Riot: «Legal Jibber Jabber» solo menciona ingresos publicitarios de jugadores individuales. |
| EA Sports FC, Battlefield | Acuerdo de usuario de EA | No permitido: licencia personal y no comercial; prohíbe copiar o distribuir contenido. |
| God of War | Índice legal de PlayStation | No permitido: sin política de fans o de prensa; todos los derechos reservados. |
| Counter-Strike 2 | Política de contenido de Valve y counter-strike.net | Sin verificar: la página no mostraba la política y el sitio respondió vacío. |
| Assassin's Creed | Aviso legal de Ubisoft | Sin verificar: HTTP 404. |
| The Elder Scrolls | Términos de Bethesda | Sin verificar: HTTP 404. |
| Resident Evil | Política de Capcom | Sin verificar: HTTP 403. |
| Red Dead Redemption | Política de Rockstar | Sin verificar: HTTP 503 en dos intentos. |
| Call of Duty | Términos de Activision | Sin verificar: tiempo agotado en dos intentos. |

Los universos sin permiso comprobado usan la portada de texto existente. Para añadir una imagen basta un permiso escrito o un kit de prensa con condiciones claras: registrarla en `official-media.mjs`, en `docs/vx-media-001/PROCEDENCIA.md` y ejecutar `npm run palettes`.

## Bandeja editorial (BLS-ED-002)

- `editorial/pendientes/README.md`: protocolo BLS-ED-002, formato de entrega, identificadores `game` válidos y pasos de integración.
- `npm run editorial:check`: valida los lotes con las mismas reglas que el build (frontmatter, fuentes, relacionados, nombre de archivo, duplicados con lo publicado y con lotes integrados) sin publicar nada.
- `npm run editorial:import -- AAAA-MM-DD`: copia el lote a `content/juegos/`, lo retira de la bandeja y lo registra en `editorial/integrados.json`.
- `editorial/` no forma parte del sitio publicado: el README no se publica como artículo.
