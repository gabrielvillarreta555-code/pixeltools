# VX-BRAND-001 · Vélix Blue y sus dos divisiones — propuesta

Estado: **PROPUESTA para aprobación del CEO.** No se ha modificado producción.
Fecha: 15/12/2026.

## Encargo del CEO

> La identidad principal del sitio sigue siendo Vélix Gaming. Eso debe corregirse. Vélix Blue será la marca general de velixblue.com, con dos divisiones independientes: Vélix Gaming y Vélix Herramientas. Cada división debe tener su propia portada, navegación, identidad visual y categorías. No quiero que el usuario que entra a comprimir una fotografía tenga que atravesar un menú de noticias, videojuegos, estrategias y actualizaciones. Actualiza también los títulos SEO, las descripciones generales y los datos estructurados para reflejar esta nueva organización. Conserva las URL existentes, el posicionamiento, las funciones y el contenido publicado. Presenta una propuesta visual de la nueva estructura antes de modificar producción.

## Situación actual (medida en el código el 15/12/2026)

- **Portada `/`:** se titula «Vélix Gaming — Noticias, videojuegos y guías».
- **Datos estructurados de la portada:** `WebSite` «Vélix Gaming» y `Organization` Blue Lab Studios con `brand` «Vélix Gaming».
- **Social:** `og:site_name` es «Vélix Gaming» en todas las páginas.
- **Cabecera y pie:** comunes a todo el sitio. Las herramientas llevan el logotipo VÉLIX GAMING y el menú de noticias, videojuegos, actualizaciones, etc.
- **Páginas legales y 404/410:** se titulan «… | Vélix Gaming».

## Propuesta

### Arquitectura

```
velixblue.com  ─  VÉLIX BLUE (marca general, Blue Lab Studios)
│
├── /                     Portada de Vélix Blue: presenta las dos divisiones
│
├── VÉLIX GAMING          identidad actual (negro + lima, VX-DESIGN-003)
│   ├── /gaming/          NUEVA portada de la división (la portada de videojuegos actual se traslada aquí)
│   └── /noticias/ /juegos/… /actualizaciones/ /estrategias/ /guias/ /rendimiento/ /tecnologia/   (sin cambios de URL)
│
├── VÉLIX HERRAMIENTAS    identidad propia (azul noche + violeta/cian)
│   ├── /herramientas     portada de la división (sin cambios de URL)
│   ├── /comprimir-imagen … /extraer-texto   (17 herramientas, sin cambios de URL)
│   └── /herramientas/{guía}                   (6 guías, sin cambios de URL)
│
└── /privacidad /terminos /contacto /creditos  → páginas de Vélix Blue (comunes)
```

### Elementos de interfaz

1. **Barra Vélix Blue** (fina, en todas las páginas): logotipo «VÉLIX BLUE» y un selector «Gaming | Herramientas» que marca la división actual. Es la única conexión entre divisiones.
2. **Cabecera de Vélix Gaming:** el logotipo actual VÉLIX GAMING enlaza a `/gaming/`. El menú queda en Portada, Noticias, Videojuegos, Actualizaciones, Estrategias, Guías, Rendimiento y Tecnología, sin «Herramientas». La búsqueda solo busca contenido de videojuegos.
3. **Cabecera de Vélix Herramientas:** logotipo propio VÉLIX HERRAMIENTAS con distintivo en degradado. Su menú lo forman las categorías de herramientas: Todas, Formatos, Tamaño, Redes sociales, Documentos, Privacidad y Guías.
   - Las categorías son anclas del índice (`/herramientas#formatos`, etc.), no páginas nuevas. Así no aparecen URL duplicadas o casi vacías que compitan con las existentes.
   - **El usuario que entra a comprimir una foto no ve ningún enlace de noticias ni de videojuegos**, salvo «Gaming» en la barra fina de Vélix Blue.
4. **Pies propios:** «Vélix Gaming · una división de Vélix Blue» y «Vélix Herramientas · una división de Vélix Blue», cada uno con los enlaces legales comunes.
5. **Móvil:** los menús de las divisiones son una sola fila desplazable, que incorpora el trabajo del PR #34, y las tarjetas de herramientas van en dos columnas.

### Identidad visual

| | Vélix Blue | Vélix Gaming | Vélix Herramientas |
|---|---|---|---|
| Fondo | negro #05060a / #0b0b10 | negro #0b0b10 (sin cambios) | azul noche con degradado #1a1240 → #0b0b10 |
| Acento | azul #60a5fa → violeta #a78bfa | lima #e9f868 (sin cambios) | violeta #a78bfa → cian #38bdf8 |
| Logotipo | VÉLIX + «BLUE» | VÉLIX \| GAMING (actual) | distintivo en degradado + VÉLIX + «HERRAMIENTAS» |
| Tipografía | Plus Jakarta Sans (la misma en todo el sitio) | ← | ← |

Vélix Gaming conserva su identidad aprobada (VX-DESIGN-003). Vélix Herramientas consolida la identidad de los PR #33 y #34.

### Maqueta visual

Las capturas de `maqueta/` salen de una maqueta estática (`maqueta/generar.mjs` → `maqueta.html`). Usa los iconos reales y los títulos reales de artículos; **no es el sitio**.

| Pantalla | Móvil (390 px) | Escritorio (1440 px) |
|---|---|---|
| Portada de Vélix Blue `/` | `portal-movil.png` | `portal-escritorio.png` |
| Portada de Vélix Herramientas `/herramientas` | `herramientas-movil.png` | `herramientas-escritorio.png` |
| Una herramienta `/comprimir-imagen` | `herramienta-movil.png` | `herramienta-escritorio.png` |
| Portada de Vélix Gaming `/gaming/` | `gaming-movil.png` | `gaming-escritorio.png` |

## SEO

### Títulos y descripciones

| Página | Título actual | Título propuesto |
|---|---|---|
| `/` | Vélix Gaming — Noticias, videojuegos y guías | Vélix Blue: videojuegos y herramientas gratuitas |
| `/gaming/` (nueva) | — | Vélix Gaming — Noticias, videojuegos y guías |
| Páginas de videojuegos | «… \| Vélix Gaming» | sin cambios |
| `/herramientas` | Vélix Herramientas: editar imágenes gratis y en privado | sin cambios |
| Herramientas | «… \| Vélix» (se quita si pasa de 60 caracteres) | «… \| Vélix Herramientas» si cabe en 60 caracteres; si no, sin sufijo |
| Guías de herramientas | «… \| Vélix Gaming» | «… \| Vélix Herramientas» |
| Legales, 404 y 410 | «… \| Vélix Gaming» | «… \| Vélix Blue» |

Descripción de `/`: «Vélix Blue reúne Vélix Gaming (noticias, guías y estrategias de videojuegos) y Vélix Herramientas (herramientas gratuitas para editar imágenes sin subirlas)».

### Datos estructurados

- **En `/`:**
  - `WebSite` `{name: "Vélix Blue", alternateName: "Vélix", url: "https://velixblue.com/"}`;
  - `Organization` `{name: "Vélix Blue", parentOrganization: Blue Lab Studios, department: [Vélix Gaming → /gaming/, Vélix Herramientas → /herramientas]}`.
- **Páginas de cada división:** `isPartOf` → `WebSite` Vélix Blue y `CollectionPage` de su división.
  - Los artículos conservan `NewsArticle`/`Article` con `publisher` Blue Lab Studios.
  - Las herramientas conservan `WebApplication` y `BreadcrumbList`, con la ruta Vélix Herramientas › herramienta.
- **`og:site_name`:** el nombre de la división («Vélix Gaming» o «Vélix Herramientas»). En `/` y en las páginas legales, «Vélix Blue».

### Conservación de URL y posicionamiento

- **No cambia ni desaparece ninguna URL**, y no hace falta ninguna redirección. Solo se añade `/gaming/`, que entra en el sitemap (135 URL).
- **`/` cambia de contenido:** de portada de videojuegos a portada de marca. Para no perder relevancia sobre videojuegos, la nueva `/` enlaza de forma destacada a `/gaming/` y muestra las últimas noticias con enlace a cada artículo. Los artículos, que son los que posicionan para búsquedas concretas, no cambian.
  - Riesgo a vigilar: Google puede tardar en reflejar el cambio. Se añadirá al registro de seguimiento SEO (impresiones de `/` y de `/gaming/` a los 7, 14 y 30 días).
- **Nombre del sitio en Google:** al cambiar el `WebSite` de la portada, el nombre en los resultados debería pasar de «Vélix Gaming» a «Vélix Blue». Google lo decide y puede tardar.
- **Enlazado interno:** las herramientas dejan de recibir enlaces desde el menú de cada artículo de videojuegos. A cambio, la barra Vélix Blue enlaza a `/herramientas` desde todas las páginas, así que el índice sigue a un clic.

## Lo que no cambia

- Las 134 URL publicadas, su contenido, el funcionamiento de las 17 herramientas y las guías.
- La etiqueta de AdSense, una vez por página. Los anuncios siguen desactivados.
- El pendiente de Cloudflare Web Analytics, que la página de privacidad mantiene visible.
- La identidad de Vélix Gaming aprobada en VX-DESIGN-003.

## Plan de implantación, tras la aprobación

1. **Plantillas por división** (`template.mjs`): barra Vélix Blue, cabecera, menú, pie y `og:site_name` según la división de cada ruta. Las páginas legales pasan a Vélix Blue.
2. **Portadas:** `/` nueva y `/gaming/` con la portada actual de videojuegos. Anclas de categoría en `/herramientas`.
3. **Búsqueda separada:** la de Vélix Gaming indexa solo videojuegos.
4. **Títulos, descripciones y datos estructurados** según las tablas anteriores.
5. **Pruebas nuevas en `test:seo`:**
   - las páginas de herramientas no enlazan secciones de videojuegos en la cabecera;
   - cada página declara su división;
   - el `WebSite` de `/` es Vélix Blue;
   - el sitemap tiene 135 URL;
   - ninguna URL anterior desaparece.
6. **Comprobación:** Vitest, `test:seo` en vista previa y en producción, los dos e2e, Lighthouse móvil y capturas a 390 y 1440 px. Después, una vista previa de Cloudflare para el CEO **antes de publicar**.
7. **Tras publicar:** `verify:live` y el registro de seguimiento SEO.

## Decisiones que se piden al CEO

1. Aprobar la estructura: Vélix Blue en `/` con dos divisiones.
2. Aprobar **`/gaming/`** como nueva URL de la portada de Vélix Gaming. La alternativa es `/videojuegos/`; `/juegos/` ya es el índice de universos.
3. Aprobar las identidades visuales y las categorías de Vélix Herramientas.
4. Que el PR #34 (versión móvil) se integre en esta entrega en lugar de publicarse por separado.
