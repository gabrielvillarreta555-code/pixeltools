# VLX-TOOLS-002 — Evaluación: eliminar fondo, HEIC a JPG y marca de agua

Fecha: 15/12/2026. Lo que no se ha verificado se marca como **sin verificar**.

## Eliminar fondo (`/eliminar-fondo`)

**Decisión propuesta: no publicar todavía. Mantener el 410.**

| Criterio | Evaluación |
|---|---|
| Calidad | El motor de `fa39de5` usa U²-Netp (4,57 MB, Apache-2.0). Es un modelo pequeño: en pelo, bordes finos y fondos complejos queda claramente por debajo de los servicios dominantes (VLX-TOOLS-001 §2). |
| Competencia | Extrema: remove.bg, Canva, Fotor, Pixelcut y otros, con modelos más potentes (VLX-TOOLS-001 §2). Una herramienta peor en la misma URL perjudica la reputación del resto. |
| Peso y rendimiento | ONNX Runtime Web (≈ 12 MB de WASM) + modelo. Sin `crossOriginIsolated` funciona con un solo hilo, que es el escenario cuando haya anuncios (ver `CABECERAS.md`). |
| Alternativas | Hay modelos de mayor calidad, pero su licencia o su tamaño deben comprobarse antes de usarlos en un sitio con publicidad. Por ejemplo, algunas versiones de RMBG de BRIA se publican con licencias no comerciales (**sin verificar en esta sesión**). |
| Diferenciación posible | «Sin subir la imagen» es real, pero no compensa una calidad inferior en una tarea donde el resultado se ve a simple vista. |

**Para reconsiderarlo:**
- un modelo con licencia comercial compatible y una calidad comparable en un conjunto de prueba documentado (pelo, objetos, texto y transparencias);
- tiempo de proceso aceptable en un móvil de gama media, probado en un dispositivo real;
- tamaño de descarga razonable.

## HEIC a JPG

**Decisión propuesta: investigar más antes de implementarlo.**

- **Demanda y competencia:** alta y muy alta (Adobe, Canva, FreeConvert, Ezgif, Zamzar, Cloudinary; VLX-TOOLS-001 §2). La intención es clara: fotos de iPhone que otras apps no abren.
- **Técnica:** Chrome y Firefox no decodifican HEIC de forma nativa, así que haría falta un decodificador en WebAssembly. La opción habitual es libheif con libde265, ambas LGPL (**sin verificar**: comprobar la licencia exacta, las obligaciones de distribución y el tamaño del WASM). Puede que Safari decodifique HEIC de forma nativa (**sin verificar**).
- **Riesgo:** HEVC está sujeto a patentes; hay que valorarlo antes de distribuir un decodificador.
- **Siguiente paso:** prototipo con libheif-js, medida del tamaño, prueba con fotos reales de iPhone y revisión de licencias y patentes.

## Marca de agua

**Decisión propuesta: siguiente herramienta a implementar.**

- **Técnica:** sencilla con Canvas: texto o logotipo PNG, posición, opacidad, tamaño y mosaico opcional. Sin dependencias nuevas, con el mismo motor de lotes y la misma salida que `imagen.ts`.
- **Riesgo legal:** ninguno específico. Se debe advertir que una marca de agua no impide la copia ni sustituye a un registro de derechos.
- **Encaje con Vélix:** creadores de contenido, streamers y miniaturas.
- **Estimación:** sin coste de terceros. Requiere su página, sus pruebas y una captura.
