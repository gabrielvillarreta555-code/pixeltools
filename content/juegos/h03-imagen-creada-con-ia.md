---
{
  "id": "h03-imagen-creada-con-ia",
  "slug": "como-saber-si-una-imagen-fue-creada-con-ia",
  "tools": [
    "/quitar-metadatos"
  ],
  "title": "¿Se puede saber si una imagen fue creada con IA? Lo que dicen sus metadatos",
  "description": "Credenciales de contenido C2PA, la etiqueta IPTC de IA y los parámetros de generación: qué señales pueden aparecer en una imagen y por qué su ausencia no prueba nada.",
  "answer": "A veces. Algunos generadores y cámaras añaden credenciales de contenido C2PA o la etiqueta IPTC «trainedAlgorithmicMedia», y algunas herramientas guardan el prompt en el PNG. Si aparecen, son una señal útil. Pero estos datos se borran con facilidad, a propósito o al subir la imagen a una red social, así que su ausencia no demuestra que una imagen sea real.",
  "kind": "guia",
  "scope": "Guía explicativa basada en documentación de IPTC y C2PA consultada mediante consulta asistida. La detección de la herramienta de Vélix busca estas señales en los metadatos; no analiza los píxeles ni es un detector de IA.",
  "sources": [
    {
      "label": "IPTC: guía de metadatos para medios sintéticos",
      "url": "https://iptc.org/news/iptc-publishes-metadata-guidance-for-ai-generated-synthetic-media/",
      "supports": "Recomienda a los generadores escribir el tipo de origen digital «trainedAlgorithmicMedia» en XMP o en un manifiesto C2PA. Consulta asistida (búsqueda web de Claude, 15/12/2026): se leyeron fragmentos devueltos por el buscador, no la página completa."
    },
    {
      "label": "IPTC Metawatch: uso de los valores de Digital Source Type",
      "url": "https://metawatch.iptc.org/dst/",
      "supports": "Vocabulario de tipos de origen digital, incluidos los valores para contenido generado o compuesto con IA. Consulta asistida (búsqueda web de Claude, 15/12/2026): se leyeron fragmentos devueltos por el buscador, no la página completa."
    },
    {
      "label": "C2PA: guía de implementación 2.2",
      "url": "https://c2pa.org/specifications/specifications/2.2/guidance/Guidance.html",
      "supports": "La implementación debe evaluarse teniendo en cuenta las prácticas actuales del sector de eliminar o separar los metadatos. Consulta asistida (búsqueda web de Claude, 15/12/2026): se leyeron fragmentos devueltos por el buscador, no la página completa."
    }
  ],
  "related": [
    "h02-que-revela-exif",
    "h01-quitar-ubicacion-foto"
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
    "evidence": "IPTC (trainedAlgorithmicMedia y compositeWithTrainedAlgorithmicMedia) y la guía de implementación de C2PA 2.2. Corregidas la paráfrasis de C2PA y la etiqueta de Metawatch."
  }
}
---
## Tres señales que pueden aparecer

**Credenciales de contenido (C2PA).** Un manifiesto firmado dentro del archivo que describe su origen y sus ediciones. Lo añaden algunas cámaras, editores y generadores de imágenes.

**Etiqueta IPTC de origen digital.** IPTC recomienda que los generadores de IA marquen sus imágenes con el valor «trainedAlgorithmicMedia» (o su variante para composiciones), en XMP o dentro del manifiesto C2PA.

**Parámetros de generación.** Algunas herramientas de generación local guardan el *prompt* y los ajustes en bloques de texto del PNG.

## Por qué la ausencia no prueba nada

Estos datos viven en los metadatos, y los metadatos se pierden con facilidad: al hacer una captura de pantalla, al convertir el archivo o al subirlo a muchas redes sociales. La guía de implementación de C2PA pide tener en cuenta que en el sector es habitual eliminar o separar los metadatos. Además, quien quiera engañar puede borrarlos a propósito.

Por eso, una imagen **sin** señales puede ser real o generada. Una imagen **con** señales tiene un indicio útil, pero conviene contrastarlo con su contexto: quién la publica, dónde apareció primero y si hay otras fuentes.

## Cómo revisarlo

Elige la imagen en [Quitar metadatos](/quitar-metadatos). Si tiene credenciales C2PA o etiquetas de IA, la herramienta te lo dice antes de limpiarla. No es un detector: solo lee lo que el archivo declara, y no examina los píxeles.

Si eliminas esas señales de una imagen generada con IA, sigue declarándolo donde la publiques.
