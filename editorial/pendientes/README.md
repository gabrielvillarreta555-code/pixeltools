# BLS-ED-002 — Bandeja editorial
ChatGPT deposita artículos completos, independientes, con fuentes verificadas y metadatos compatibles, organizados por fecha. Claude recoge los lotes, evita duplicados, integra desde main actualizado, ejecuta validación esencial y build, publica y devuelve URLs. No repetir investigación salvo errores detectados. No modificar diseño ni ejecutar pruebas exhaustivas de navegadores para cambios exclusivamente editoriales. La autorización editorial del CEO cubre publicación y correcciones factuales, conservando URLs; respetar permisos efectivos del entorno. No publicar este README como artículo. Registrar lotes ya integrados para evitar duplicados.

## Formato técnico de entrega (VX-EXP-001)

- **Un lote por fecha:** `editorial/pendientes/AAAA-MM-DD/` (si hay varios el mismo día, `AAAA-MM-DD-b`).
- **Un archivo por artículo:** `<id>.md`, con el mismo frontmatter JSON entre `---` que `content/juegos/` y el cuerpo en Markdown con secciones `##` (sin `#`).
- **Campos obligatorios:** `id`, `slug`, `title`, `description`, `answer`, `scope`, `kind` (`noticia`, `actualizacion`, `estrategia`, `guia` o `analisis`), `status`, `publishedAt`, `reviewedAt`, `cover`, `coverAlt`, `sources` (cada una con `label`, `url` https y `supports`, indicando «Leído directamente el …» o «Consulta asistida (…)») y `related` (al menos un `id` ya publicado o del mismo lote).
- **Sin imagen:** `"cover": "sin-portada"` y `"coverAlt": "Sin imagen: portada de texto"`. No incluir imágenes generadas con IA.
- **Consultas asistidas:** requieren `assistedReview` (`status`, `date`, `method`, `evidence`) para publicarse.
- **`game`, uno de estos identificadores:**

| `game` | Universo |
|---|---|
| `gta-vi` | GTA VI |
| `free-fire` | Free Fire |
| `clash-royale` | Clash Royale |
| `minecraft` | Minecraft |
| `fortnite` | Fortnite |
| `roblox` | Roblox |
| `call-of-duty-mobile` | Call of Duty: Mobile |
| `ea-sports-fc-mobile` | EA Sports FC Mobile |
| `clash-of-clans` | Clash of Clans |
| `resident-evil` | Resident Evil |
| `assassins-creed` | Assassin's Creed |
| `red-dead-redemption` | Red Dead Redemption |
| `battlefield` | Battlefield |
| `counter-strike` | Counter-Strike 2 |
| `valorant` | Valorant |
| `ea-sports-fc` | EA Sports FC |
| `the-elder-scrolls` | The Elder Scrolls |
| `god-of-war` | God of War |
| `call-of-duty` | Call of Duty |

`call-of-duty` es Call of Duty en PC y consolas; `call-of-duty-mobile`, la versión para teléfonos. `ea-sports-fc` es EA Sports FC en consolas y PC; `ea-sports-fc-mobile`, FC Mobile. Un universo nuevo se publica automáticamente con su primer artículo.

## Integración

1. `npm run editorial:check`: valida los lotes con las mismas reglas que el build. Detecta nombres de archivo, duplicados con lo publicado y con lotes ya integrados, y relacionados inexistentes. No publica nada.
2. `npm run editorial:import -- AAAA-MM-DD`: copia el lote a `content/juegos/`, lo retira de la bandeja y lo anota en `editorial/integrados.json`.
3. `npm test`, `npm run build` y `npm run test:seo`; después, integración en `main`.

