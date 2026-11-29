---
{
  "status": "published",
  "publishedAt": "2026-11-29",
  "reviewedAt": "2026-11-29",
  "byline": "Redacción Vélix",
  "cover": "sin-portada",
  "coverAlt": "Sin imagen: portada de texto",
  "id": "86-fps-cuello-de-botella",
  "section": "rendimiento",
  "games": [
    "Roblox",
    "Fortnite",
    "Free Fire",
    "Minecraft"
  ],
  "slug": "fps-bajos-cpu-o-gpu-cuello-de-botella",
  "kind": "guia",
  "title": "¿Qué limita los FPS de un juego: el procesador o la gráfica?",
  "description": "Si un juego va a pocos FPS, la causa suele ser el procesador, la GPU o ambos. Cómo distinguirlo con pruebas sencillas y qué ajustes ayudan en cada caso.",
  "answer": "Los FPS bajos suelen deberse a que el procesador (CPU), la gráfica (GPU) o ambos no llegan a tiempo para preparar cada fotograma. Si bajar la resolución o la calidad gráfica sube mucho los FPS, el límite era la GPU. Si apenas cambia, probablemente es la CPU, que se satura con escenas llenas de jugadores, física o efectos. A 60 FPS, cada fotograma tiene unos 16,7 milisegundos.",
  "scope": "Basado en documentación oficial de Roblox y Android leída directamente. Las pruebas propuestas son orientativas de Vélix; no hemos medido juegos concretos.",
  "related": [
    "50-ver-fps-juego-telefono",
    "42-como-funciona-gpu-telefono",
    "51-escalado-resolucion"
  ],
  "featured": false,
  "sources": [
    {
      "label": "Roblox Creator Docs: optimización del rendimiento",
      "url": "https://github.com/Roblox/creator-docs/blob/main/content/en-us/performance-optimization/index.md",
      "supports": "La causa de los FPS bajos suele ser una operación costosa que sobrecarga la CPU, la GPU o ambas; 60 FPS equivalen a un fotograma cada 16,67 ms. Leído directamente el 29/11/2026."
    },
    {
      "label": "Android Developers: intervenciones de Game Mode",
      "url": "https://developer.android.com/games/optimize/adpf/gamemode/gamemode-interventions",
      "supports": "Reducir la resolución puede dar más FPS a un juego limitado por la GPU. Leído directamente el 28/11/2026."
    },
    {
      "label": "Android Developers: Thermal API",
      "url": "https://developer.android.com/games/optimize/adpf/thermal",
      "supports": "El rendimiento está limitado por el estado térmico; la resolución es uno de los parámetros que un motor puede reducir. Leído directamente el 28/11/2026."
    }
  ]
}
---

Cada fotograma de un juego pasa por dos manos. El **procesador (CPU)** decide qué ocurre: dónde está cada jugador, qué ha chocado con qué, qué hace la inteligencia artificial. La **gráfica (GPU)** lo dibuja. Si cualquiera de los dos tarda demasiado, los FPS bajan. La documentación de Roblox lo resume así: los FPS bajos suelen venir de operaciones que **sobrecargan la CPU, la GPU o ambas**.

## La prueba de la resolución

La forma más sencilla de saber quién manda es **bajar la resolución o la calidad gráfica** y mirar los FPS:

- **Si suben mucho,** el límite era la **GPU**. Dibujar menos píxeles o menos efectos le quita trabajo. Android lo confirma: reducir la resolución puede dar más FPS a un juego limitado por la GPU.
- **Si apenas cambian,** el límite está probablemente en la **CPU**. Pasa en escenas llenas de jugadores, con mucha física o cuando el juego hace muchos cálculos a la vez.

Para ver los FPS con precisión, sigue [cómo ver los FPS de un juego en el teléfono](/rendimiento/ver-fps-juego-telefono).

## Qué ajustar en cada caso

**Si el límite es la GPU:** baja la resolución, las sombras o los efectos. Te explicamos cómo funciona eso en [qué es el escalado de resolución](/tecnologia/escalado-resolucion-juegos-moviles).

**Si el límite es la CPU:** reduce lo que dependa de la cantidad de cosas en pantalla, como la distancia de visión o el número de jugadores visibles, si el juego lo permite. Liberar RAM cerrando apps no suele cambiar los FPS: lo explicamos en [por qué un teléfono con mucha RAM puede ir lento](/rendimiento/mucha-ram-telefono-lento).

## El tercer factor: el calor

Si los FPS empiezan bien y caen con el tiempo, el problema no es la CPU ni la GPU en sí, sino la **temperatura**: el teléfono baja su velocidad para no sobrecalentarse. En ese caso, bajar la calidad también ayuda, porque genera menos calor.

A 60 FPS, cada fotograma tiene unos **16,7 milisegundos**. Cada ajuste que libere unos milisegundos se nota.
