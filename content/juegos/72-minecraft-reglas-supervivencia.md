---
{
  "status": "published",
  "publishedAt": "2026-11-29",
  "reviewedAt": "2026-11-29",
  "byline": "Redacción Vélix",
  "cover": "sin-portada",
  "coverAlt": "Sin imagen: portada de texto",
  "id": "72-minecraft-reglas-supervivencia",
  "game": "minecraft",
  "slug": "reglas-de-juego-supervivencia-bedrock",
  "kind": "guia",
  "title": "Reglas de juego de Minecraft Bedrock para sobrevivir",
  "description": "Conservar el inventario al morir, parar el ciclo del día o evitar que el fuego se propague: las reglas de juego que cambian tu partida y cómo activarlas.",
  "answer": "En Minecraft Bedrock, el comando /gamerule cambia reglas del mundo. Para la supervivencia, las más útiles son keepinventory (conservas el inventario al morir), dodaylightcycle (detiene el ciclo de día y noche), doweathercycle (fija el tiempo), dofiretick (el fuego deja de propagarse) y doinsomnia (desactiva efectos de no dormir, como los fantasmas). Según la documentación de Microsoft, /gamerule no requiere activar trucos, pero sí permisos de operador en el mundo.",
  "scope": "Basado en la documentación oficial de Microsoft para Minecraft Bedrock Edition, leída directamente el 29/11/2026. Java Edition tiene reglas parecidas, pero no las cubrimos aquí.",
  "related": [
    "02-minecraft-coordenadas",
    "73-minecraft-copiar-construcciones",
    "27-minecraft-copia"
  ],
  "featured": true,
  "sources": [
    {
      "label": "Microsoft Learn (Minecraft Creator): comando /gamerule",
      "url": "https://github.com/MicrosoftDocs/minecraft-creator/blob/main/creator/Commands/commands/gamerule.md",
      "supports": "Nivel de permiso: Game Directors; no requiere trucos. Reglas booleanas como keepinventory (conservar el inventario al morir), dodaylightcycle, doweathercycle, dofiretick, doinsomnia (efectos de no dormir como los fantasmas), mobgriefing, naturalregeneration, falldamage, showcoordinates y doimmediaterespawn. Leído directamente el 29/11/2026."
    },
    {
      "label": "Microsoft Learn (Minecraft Creator): comandos más usados",
      "url": "https://github.com/MicrosoftDocs/minecraft-creator/blob/main/creator/Documents/CommandsPopularCommands.md",
      "supports": "Con dodaylightcycle en false, la hora fijada se mantiene; con doweathercycle en false, el tiempo se queda como está. Las reglas se pueden listar con el autocompletado del chat. Leído directamente el 29/11/2026."
    }
  ]
}
---

Minecraft tiene **reglas de juego** que cambian cómo funciona tu mundo: si pierdes los objetos al morir, si avanza el día o si el fuego se extiende. En Bedrock se ajustan con el comando **/gamerule**, y no hace falta reinstalar nada ni crear un mundo nuevo.

## Antes de empezar

Según la documentación oficial de Microsoft, **/gamerule no requiere activar trucos**, pero sí un nivel de permiso de operador en el mundo. Escribe en el chat `/gamerule` seguido de un espacio y el autocompletado te mostrará la lista de reglas.

## Las reglas más útiles para sobrevivir

- **Conservar el inventario al morir:** `/gamerule keepinventory true`. Ideal si juegas con niños o quieres explorar sin miedo a perderlo todo en la lava.
- **Detener el ciclo del día:** `/gamerule dodaylightcycle false`. La hora se queda fija; útil para construir con luz.
- **Fijar el tiempo:** `/gamerule doweathercycle false`. La lluvia o el sol se mantienen como estén.
- **Evitar incendios:** `/gamerule dofiretick false`. El fuego deja de propagarse, así que tus construcciones de madera están más seguras.
- **Sin fantasmas:** `/gamerule doinsomnia false`. Desactiva los efectos de no dormir, como la aparición de fantasmas.
- **Mostrar coordenadas:** `/gamerule showcoordinates true`. Si prefieres hacerlo desde los ajustes, te lo explicamos en [cómo activar las coordenadas sin trucos](/juegos/minecraft/activar-coordenadas-bedrock).

Hay más reglas, como `mobgriefing` (que los monstruos no rompan bloques) o `naturalregeneration` (recuperar vida de forma natural). Para volver a la normalidad, repite el comando con el valor contrario.

## Antes de cambiar reglas en un mundo importante

Algunas reglas cambian mucho la experiencia. Si vas a experimentar, haz antes una copia de tu mundo. Te contamos cómo en [cómo hacer una copia de seguridad de tu mundo](/juegos/minecraft/copia-seguridad-mundo-java-snapshot).
