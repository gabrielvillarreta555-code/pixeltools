---
{
  "status": "published",
  "publishedAt": "2026-11-29",
  "reviewedAt": "2026-11-29",
  "byline": "Redacción Vélix",
  "cover": "sin-portada",
  "coverAlt": "Sin imagen: portada de texto",
  "id": "70-gpu-adreno-mali",
  "section": "tecnologia",
  "games": [
    "Fortnite",
    "Call of Duty: Mobile",
    "Free Fire",
    "Roblox"
  ],
  "slug": "gpu-adreno-mali-telefonos-android",
  "kind": "analisis",
  "handsOn": false,
  "title": "Adreno y Mali: las dos familias de GPU de Android",
  "description": "Qualcomm usa GPU Adreno y Arm diseña las Mali. Por qué un mismo modelo puede llevar una u otra según el país y qué significa para tus juegos.",
  "answer": "La mayoría de los teléfonos Android que aparecen en la lista oficial de Google para su herramienta de análisis gráfico usan GPU Qualcomm Adreno o Arm Mali. Un mismo modelo puede llevar una u otra según la versión: Google cita, por ejemplo, la serie Galaxy S21 con Adreno 660 y con Mali-G78. Por eso dos teléfonos con el mismo nombre pueden comportarse distinto en un juego.",
  "scope": "Basado en la lista oficial de dispositivos compatibles con Android GPU Inspector, leída directamente el 29/11/2026. No hemos comparado el rendimiento de estas GPU en juegos.",
  "related": [
    "42-como-funciona-gpu-telefono",
    "43-vulkan-opengl-es",
    "48-mucha-ram-lento"
  ],
  "featured": false,
  "sources": [
    {
      "label": "Android Developers: dispositivos compatibles con AGI",
      "url": "https://developer.android.com/agi/supported-devices",
      "supports": "Lista de dispositivos con su GPU: Pixel 4 con Qualcomm Adreno 640, Pixel 6 con Arm Mali-G78, Pixel 7 con Mali-G710; Galaxy S10, S20 y S21 y Note 10 y 20 con GPU Adreno y Mali según la versión (por ejemplo, S21 con Adreno 660 y Mali-G78). Leído directamente el 29/11/2026."
    }
  ]
}
---

Dentro de cada teléfono hay una **GPU**, el chip que dibuja los gráficos. En Android, la mayoría pertenece a dos familias: **Adreno**, de Qualcomm, y **Mali**, de Arm. Si quieres entender qué hace una GPU por dentro, lo contamos en [cómo funciona la GPU de un teléfono](/tecnologia/como-funciona-gpu-telefono).

## Lo que muestra la lista de Google

Google mantiene una lista oficial de teléfonos compatibles con su herramienta de análisis de gráficos, Android GPU Inspector, y en ella indica la GPU de cada uno. Ahí se ven las dos familias: el Pixel 4 con **Adreno 640**, el Pixel 6 con **Mali-G78** o el Pixel 7 con **Mali-G710**.

Lo más interesante está en los Samsung: la lista incluye las series Galaxy S10, S20 y S21 con **GPU Adreno y Mali**. Por ejemplo, la serie S21 aparece con **Adreno 660** y con **Mali-G78**. Es decir, un mismo nombre comercial puede esconder dos chips distintos según la versión.

## Por qué importa en los juegos

Las GPU de cada familia tienen controladores distintos, que son el software que traduce las órdenes del juego. Un juego puede funcionar mejor con una que con otra, o mostrar un fallo gráfico solo en una de ellas. Google recuerda que su herramienta depende del sistema, de los controladores del fabricante y del hardware.

Por eso, cuando busques opiniones sobre el rendimiento de un teléfono, comprueba **qué versión** es: no siempre se comportan igual en todos los países.

## Cómo saber cuál tiene tu teléfono

La ficha técnica oficial del fabricante indica el procesador, y la del fabricante del procesador, la GPU que incluye. Busca el modelo exacto de tu país, no solo el nombre comercial. Y recuerda que la GPU es solo una parte: la memoria, la refrigeración y las actualizaciones también cuentan, como explicamos en [por qué un teléfono con mucha RAM puede ir lento](/rendimiento/mucha-ram-telefono-lento).
