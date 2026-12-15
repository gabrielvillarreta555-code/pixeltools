---
{
  "id": "h02-que-revela-exif",
  "slug": "que-revela-el-exif-de-una-foto",
  "tools": [
    "/quitar-metadatos"
  ],
  "title": "Qué revela el EXIF de una foto y qué conviene borrar",
  "description": "Modelo de cámara, fecha exacta, ubicación, autor o programa de edición: qué datos guarda una foto en sus metadatos y cuáles conviene quitar antes de compartirla.",
  "answer": "Además de la imagen, una foto puede guardar metadatos EXIF, XMP e IPTC: el modelo de cámara o teléfono, la fecha y hora de la toma, la ubicación GPS, el autor, el programa de edición y una miniatura. Los más sensibles son la ubicación, el autor y el número de serie; la fecha puede revelar rutinas. Para compartir, basta con quitarlos; para archivar tus fotos, conviene conservarlos en el original.",
  "kind": "guia",
  "scope": "Guía explicativa basada en el estándar Exif y en documentación de referencia, consultados mediante consulta asistida. Los ejemplos de datos corresponden a lo que lee la herramienta de Vélix, cubierto por sus pruebas automatizadas.",
  "sources": [
    {
      "label": "CIPA DC-008: Exif 2.31 (traducción de 2016)",
      "url": "https://people.cs.umass.edu/~liberato/courses/2017-spring-compsci365/files/DC-008-Translation-2016-E.pdf",
      "supports": "El estándar Exif define los bloques de datos de la cámara, entre ellos el bloque GPS (etiqueta 0x8825) y la fecha original (0x9003, DateTimeOriginal). Consulta asistida (búsqueda web de Claude, 15/12/2026): se leyeron fragmentos devueltos por el buscador, no la página completa."
    },
    {
      "label": "ExifTool: etiquetas GPS",
      "url": "https://exiftool.org/TagNames/GPS.html",
      "supports": "Nombres de las etiquetas de latitud, longitud y altitud del bloque GPS. Consulta asistida (búsqueda web de Claude, 15/12/2026): se leyeron fragmentos devueltos por el buscador, no la página completa."
    },
    {
      "label": "IPTC: guía de metadatos para medios sintéticos",
      "url": "https://iptc.org/news/iptc-publishes-metadata-guidance-for-ai-generated-synthetic-media/",
      "supports": "IPTC recomienda que los generadores de IA escriban «trainedAlgorithmicMedia» en XMP o en un manifiesto C2PA. Consulta asistida (búsqueda web de Claude, 15/12/2026): se leyeron fragmentos devueltos por el buscador, no la página completa."
    }
  ],
  "related": [
    "h01-quitar-ubicacion-foto",
    "h03-imagen-creada-con-ia"
  ],
  "reviewedAt": "2026-12-15",
  "publishedAt": "2026-12-15",
  "status": "published",
  "section": "herramientas",
  "cover": "sin-portada",
  "coverAlt": "Sin imagen: portada de texto",
  "featured": false,
  "byline": "Blue Lab Studios",
  "assistedReview": {
    "status": "done",
    "date": "2026-12-15",
    "method": "Verificación independiente por un agente separado, sin el contexto de redacción ni los documentos de trabajo: contraste de cada afirmación con búsqueda web asistida (fragmentos del buscador). Las páginas no pudieron abrirse directamente porque sus dominios no están permitidos en la red del entorno.",
    "evidence": "CIPA DC-008 (puntero GPS 0x8825, DateTimeOriginal 0x9003), tablas de ExifTool e IPTC (trainedAlgorithmicMedia en XMP). Sin correcciones."
  }
}
---
## Tres tipos de metadatos

- **EXIF**: lo escribe la cámara o el teléfono. Incluye fabricante y modelo, ajustes de exposición, la fecha y hora originales y, si había permiso, las coordenadas GPS.
- **XMP**: lo escriben sobre todo los programas de edición. Puede guardar el historial de edición, el autor y, en imágenes generadas con IA, una etiqueta que lo indica.
- **IPTC**: datos descriptivos pensados para prensa y agencias, como autor, copyright, ciudad o palabras clave.

En PNG también hay bloques de texto. Algunos generadores de imágenes guardan ahí el *prompt* y los parámetros de generación.

## Qué conviene borrar antes de compartir

| Dato | Por qué importa |
| --- | --- |
| Ubicación GPS | Puede señalar tu casa, tu trabajo o tu colegio. |
| Autor y copyright | Tu nombre real, si tu cámara o programa lo añade. |
| Número de serie de la cámara | Permite relacionar fotos tuyas publicadas en sitios distintos. |
| Fecha y hora exactas | Junto con otras fotos, revelan rutinas. |
| Prompt de IA | Puede incluir textos privados que escribiste al generarla. |

## Qué conviene conservar

En tu archivo personal, los metadatos ayudan a ordenar las fotos por fecha y lugar. La recomendación es limpiar **la copia que compartes**, no el original.

La herramienta [Quitar metadatos](/quitar-metadatos) conserva siempre el perfil de color y la orientación, para que la foto no cambie de aspecto ni aparezca girada.

## Cómo verlos

Elige la foto en [Quitar metadatos](/quitar-metadatos): antes de limpiar, la herramienta muestra lo que encuentra y marca los datos sensibles. No se sube nada a ningún servidor.
