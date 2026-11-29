---
{
  "status": "published",
  "publishedAt": "2026-11-29",
  "reviewedAt": "2026-11-29",
  "byline": "Redacción Vélix",
  "cover": "sin-portada",
  "coverAlt": "Sin imagen: portada de texto",
  "id": "67-latencia-juegos-moviles",
  "section": "rendimiento",
  "games": [
    "Free Fire",
    "Fortnite",
    "Call of Duty: Mobile",
    "Roblox"
  ],
  "slug": "latencia-juegos-moviles-toque-imagen-sonido",
  "kind": "guia",
  "title": "Latencia en juegos móviles: toque, imagen y sonido",
  "description": "Por qué un disparo parece llegar tarde aunque tengas buena conexión: la latencia del toque, de los fotogramas y del audio, y qué puedes ajustar tú.",
  "answer": "La latencia es el tiempo que tarda algo en llegar de un punto a otro. En un juego móvil se suman varias: la del toque (desde que tocas la pantalla hasta que el juego lo recibe), la de la imagen (cuánto tarda cada fotograma en dibujarse y mostrarse) y la del sonido. Además está la de la red, que es otra distinta. Mantener unos FPS estables y usar audio con cable o de baja latencia ayuda a que todo se sienta más inmediato.",
  "scope": "Basado en documentación oficial de Android leída directamente entre el 28 y el 29/11/2026. No hemos medido la latencia de teléfonos ni de juegos concretos.",
  "related": [
    "41-120-hz-30-fps",
    "50-ver-fps-juego-telefono",
    "47-mando-telefono"
  ],
  "featured": false,
  "sources": [
    {
      "label": "Android Developers: latencia de audio",
      "url": "https://developer.android.com/ndk/guides/audio/audio-latency",
      "supports": "Define la latencia de salida y entrada de audio, la de ida y vuelta, la latencia táctil (del toque a que la app recibe el evento) y la de arranque; el documento de compatibilidad de Android fija 20 ms o menos de ida y vuelta para el audio profesional y 45 ms o menos de salida continua para el indicador de baja latencia. Leído directamente el 29/11/2026."
    },
    {
      "label": "Android Developers: renderizado lento",
      "url": "https://developer.android.com/topic/performance/vitals/render",
      "supports": "Para 60 FPS cada fotograma debe generarse en menos de 16 ms; los que tardan más producen tirones. Leído directamente el 28/11/2026."
    },
    {
      "label": "Android Developers: biblioteca Frame Pacing",
      "url": "https://developer.android.com/games/sdk/frame-pacing",
      "supports": "Un juego a 30 FPS mal sincronizado puede mostrar fotogramas de 49, 16 y 33 ms; los tiempos irregulares empeoran la experiencia. Leído directamente el 28/11/2026."
    },
    {
      "label": "Android Developers: Thermal API",
      "url": "https://developer.android.com/games/optimize/adpf/thermal",
      "supports": "El rendimiento está limitado por el estado térmico, que depende del uso reciente y del diseño térmico del teléfono. Leído directamente el 28/11/2026."
    }
  ]
}
---

Cuando un disparo parece salir tarde o un salto no responde al instante, solemos culpar a la conexión. Pero en un teléfono hay **varias latencias** distintas, y la de la red es solo una de ellas.

## Del dedo al juego

La documentación de Android llama **latencia táctil** al tiempo que pasa entre que tocas la pantalla y que el juego recibe ese toque. Es la primera parada del recorrido. Depende del teléfono y del sistema, y no es algo que puedas ajustar desde el juego.

## Del juego a tus ojos

Después, el juego tiene que dibujar el fotograma con tu acción. A 60 FPS, cada fotograma dispone de unos **16 milisegundos**; si tarda más, se acumula retraso y aparecen tirones. Android pone un ejemplo claro: un juego a 30 FPS mal sincronizado con la pantalla puede mostrar fotogramas de 49, 16 y 33 ms seguidos. La media parece correcta, pero tú notas saltos.

Por eso unos **FPS estables** suelen sentirse más rápidos que unos FPS altos pero irregulares. Lo explicamos con más detalle en [por qué un teléfono de 120 Hz puede ejecutar un juego a 30 FPS](/rendimiento/120-hz-juego-30-fps).

## Del juego a tus oídos

El sonido tiene su propio retraso: el tiempo entre que el juego genera un sonido y que suena por el altavoz o los auriculares. Android solo da garantías en los teléfonos que declaran funciones de audio de **baja latencia**, con un máximo de 45 ms de salida continua, o de **audio profesional**, con 20 ms o menos de ida y vuelta. No hay una forma de medirlo desde los ajustes del teléfono; depende del modelo y de la versión de Android.

## Qué puedes hacer tú

- **Prioriza la estabilidad.** Si el juego permite limitar los FPS, un valor que tu teléfono mantenga sin caídas suele responder mejor que uno más alto con altibajos. Puedes comprobarlo como contamos en [cómo ver los FPS de un juego](/rendimiento/ver-fps-juego-telefono).
- **Cuida el calor.** Cuando el teléfono se calienta reduce su rendimiento, y los fotogramas empiezan a tardar más.
- **Revisa el audio.** Si notas que el sonido llega tarde, prueba con auriculares con cable para descartar que el retraso venga de la conexión inalámbrica.
- **Separa la red del resto.** Si el problema aparece también en el menú o en modos sin conexión, no es la red.

La latencia de la red, el famoso ping, se suma a todo lo anterior, pero depende de tu conexión y de los servidores del juego, no del teléfono.
