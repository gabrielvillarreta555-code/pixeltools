---
{
  "status": "published",
  "publishedAt": "2026-11-29",
  "reviewedAt": "2026-11-29",
  "byline": "Redacción Vélix",
  "cover": "sin-portada",
  "coverAlt": "Sin imagen: portada de texto",
  "id": "73-minecraft-copiar-construcciones",
  "game": "minecraft",
  "slug": "copiar-construcciones-clone-fill-structure-bedrock",
  "kind": "guia",
  "title": "Copiar construcciones en Minecraft Bedrock con comandos",
  "description": "Duplica una casa, rellena un terreno o guarda un edificio para cargarlo en otro sitio: /clone, /fill y /structure explicados para constructores.",
  "answer": "En Minecraft Bedrock, /clone copia los bloques de una zona a otra, /fill rellena una zona con el bloque que elijas y /structure guarda una construcción con nombre para cargarla después, girada o reflejada. Los tres necesitan trucos activados y permisos de operador. Para usarlos solo hacen falta las coordenadas de dos esquinas opuestas.",
  "scope": "Basado en la documentación oficial de Microsoft para Minecraft Bedrock Edition, leída directamente el 29/11/2026. Haz una copia del mundo antes de probar.",
  "related": [
    "72-minecraft-reglas-supervivencia",
    "02-minecraft-coordenadas",
    "27-minecraft-copia"
  ],
  "featured": true,
  "sources": [
    {
      "label": "Microsoft Learn (Minecraft Creator): comando /clone",
      "url": "https://github.com/MicrosoftDocs/minecraft-creator/blob/main/creator/Commands/commands/clone.md",
      "supports": "Copia un conjunto de bloques de una región a otra; requiere trucos; el modo masked copia solo bloques que no son aire; el modo move mueve la región y deja aire en el origen; force ignora el solapamiento. Leído directamente el 29/11/2026."
    },
    {
      "label": "Microsoft Learn (Minecraft Creator): comando /fill",
      "url": "https://github.com/MicrosoftDocs/minecraft-creator/blob/main/creator/Commands/commands/fill.md",
      "supports": "Rellena una región entre dos posiciones con un bloque; puede reemplazar solo un tipo de bloque; requiere trucos. Leído directamente el 29/11/2026."
    },
    {
      "label": "Microsoft Learn (Minecraft Creator): comando /structure",
      "url": "https://github.com/MicrosoftDocs/minecraft-creator/blob/main/creator/Commands/commands/structure.md",
      "supports": "Guarda o carga estructuras con nombre; al cargar permite rotación, reflejo, animación bloque a bloque o por capas e integridad; el modo disk guarda la estructura en el mundo de forma persistente y memory la guarda temporalmente; requiere trucos. Leído directamente el 29/11/2026."
    }
  ]
}
---

Construir bloque a bloque tiene su encanto, pero cuando quieres **duplicar una casa**, aplanar un terreno o probar un edificio en otro sitio, los comandos te ahorran horas. En Minecraft Bedrock hay tres que todo constructor debería conocer.

## Lo que necesitas

Los tres comandos **requieren trucos activados** y permisos de operador, según la documentación de Microsoft. También necesitas **coordenadas**: dos esquinas opuestas de la zona con la que vas a trabajar. Si no las ves en pantalla, activa la opción como explicamos en [cómo activar las coordenadas en Bedrock](/juegos/minecraft/activar-coordenadas-bedrock).

Activar trucos cambia la configuración de tu mundo, así que **haz una copia** antes de empezar.

## /clone: duplicar o mover

`/clone` copia todos los bloques entre dos esquinas y los pega a partir de una tercera posición. Tiene modos útiles:

- **masked:** copia solo los bloques que no son aire, así no borras lo que haya en el destino.
- **move:** mueve la construcción y deja aire en el sitio original.

## /fill: rellenar o reemplazar

`/fill` llena una zona con el bloque que elijas. Sirve para hacer suelos, paredes o despejar un terreno llenándolo de aire. También puede **reemplazar solo un tipo de bloque**, por ejemplo cambiar toda la piedra de una zona por ladrillos.

## /structure: guardar para después

`/structure save` guarda una construcción con un nombre, y `/structure load` la coloca donde quieras. Al cargarla puedes **girarla** 90, 180 o 270 grados, **reflejarla**, e incluso hacer que aparezca bloque a bloque o por capas, como una animación. Si la guardas en modo *disk*, la estructura se queda guardada en el mundo aunque cierres la partida.

## Un flujo sencillo

Construye un prototipo en una zona apartada, guárdalo con `/structure save`, cárgalo donde quieras con la rotación que necesites y ajusta los detalles a mano. Si te equivocas, tu copia de seguridad te salva.
