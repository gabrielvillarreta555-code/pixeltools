---
{
  "status": "published",
  "publishedAt": "2026-11-29",
  "reviewedAt": "2026-11-29",
  "byline": "Redacción Vélix",
  "cover": "sin-portada",
  "coverAlt": "Sin imagen: portada de texto",
  "id": "69-frecuencia-pantalla-adaptativa",
  "section": "tecnologia",
  "games": [
    "Fortnite",
    "Free Fire",
    "Call of Duty: Mobile"
  ],
  "slug": "pantalla-90-120-hz-frecuencia-adaptativa",
  "kind": "analisis",
  "handsOn": false,
  "title": "Pantallas de 90 y 120 Hz: cómo se elige la frecuencia",
  "description": "Tu teléfono no siempre usa su frecuencia máxima. Cómo eligen Android y el juego entre 60, 90 o 120 Hz y por qué a veces la pantalla parpadea al cambiar.",
  "answer": "En Android, el juego puede indicar al sistema a cuántos fotogramas por segundo quiere funcionar, y el sistema elige la frecuencia de pantalla que mejor encaja entre las disponibles. No es una garantía: Android tiene en cuenta otros factores y puede no darle al juego la frecuencia que pide. Algunos teléfonos cambian de frecuencia sin que se note y otros muestran la pantalla en negro durante un instante, normalmente un segundo.",
  "scope": "Basado en la documentación oficial de Android leída directamente el 29/11/2026. No hemos medido el comportamiento de modelos concretos.",
  "related": [
    "41-120-hz-30-fps",
    "50-ver-fps-juego-telefono",
    "51-escalado-resolucion"
  ],
  "featured": false,
  "sources": [
    {
      "label": "Android Developers: frecuencia de fotogramas",
      "url": "https://developer.android.com/media/optimize/performance/frame-rate",
      "supports": "La API de frecuencia de fotogramas (Android 11 o superior) permite a las apps indicar su frecuencia preferida; muchos dispositivos admiten 90 o 120 Hz además de 60 Hz; algunos cambian de frecuencia sin cortes y otros muestran brevemente una pantalla negra, normalmente de un segundo; el sistema tiene en cuenta varios factores y no garantiza la frecuencia solicitada. Leído directamente el 29/11/2026."
    }
  ]
}
---

Durante años, casi todos los teléfonos funcionaban a **60 Hz**: la pantalla se actualizaba 60 veces por segundo. Hoy muchos admiten también **90 o 120 Hz**. Pero tener una pantalla rápida no significa que el teléfono la use siempre al máximo.

## Quién decide la frecuencia

Desde Android 11, una app o un juego puede decirle al sistema **a qué ritmo quiere funcionar**. Android toma esa preferencia y elige, entre las frecuencias que admite la pantalla, la que mejor encaja. La documentación de Google lo deja claro: el sistema tiene en cuenta **varios factores** y **no garantiza** que el juego reciba la frecuencia que pide.

Por eso un juego puede funcionar a 60 Hz en un teléfono de 120 Hz. A veces es una decisión del estudio, que prefiere un ritmo estable; otras, del sistema, por ejemplo para ahorrar energía. Lo explicamos en [por qué un teléfono de 120 Hz puede ejecutar un juego a 30 FPS](/rendimiento/120-hz-juego-30-fps).

## El parpadeo al cambiar

Algunos teléfonos cambian de frecuencia **sin que se note**. Otros, según Google, muestran **la pantalla en negro durante un momento**, normalmente un segundo. Si al entrar o salir de una partida ves un breve fundido a negro, puede ser ese cambio, no un fallo del juego.

## Hz y FPS no son lo mismo

Los **Hz** son las veces por segundo que se refresca la pantalla; los **FPS**, los fotogramas que dibuja el juego. Una pantalla a 120 Hz solo muestra 120 imágenes distintas por segundo si el juego consigue dibujarlas. Si el juego va a 40 FPS, la pantalla repetirá imágenes. Para saber a cuántos FPS va de verdad, consulta [cómo ver los FPS de un juego en el teléfono](/rendimiento/ver-fps-juego-telefono).

## Qué buscar en un teléfono

Una pantalla de 120 Hz es útil si los juegos que usas la aprovechan y si el procesador puede mantener esos FPS sin calentarse demasiado. Antes de pagar más por la pantalla, comprueba en los ajustes de tu juego qué límite de FPS ofrece.
