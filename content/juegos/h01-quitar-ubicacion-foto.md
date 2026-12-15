---
{
  "id": "h01-quitar-ubicacion-foto",
  "slug": "quitar-ubicacion-de-una-foto",
  "tools": [
    "/quitar-metadatos"
  ],
  "title": "Cómo quitar la ubicación de una foto antes de compartirla",
  "description": "Tu móvil puede guardar en cada foto las coordenadas GPS del lugar. Así se quita en iPhone, en Google Fotos y con una herramienta que no sube la imagen.",
  "answer": "Si la cámara tenía acceso a la ubicación, la foto guarda las coordenadas en sus metadatos EXIF. En iPhone puedes desactivar «Ubicación» en Opciones al compartir; Google Fotos solo la quita en lo que compartes por enlace. Para un archivo que vas a enviar o subir, lo más seguro es limpiar una copia antes, por ejemplo con la herramienta Quitar metadatos de Vélix, que lo hace sin subir la foto.",
  "kind": "guia",
  "scope": "Guía práctica. Los pasos de Apple y Google se tomaron de sus páginas de ayuda mediante consulta asistida; no se han comprobado en un iPhone ni en un Android para este artículo. El comportamiento de la herramienta de Vélix está cubierto por sus pruebas automatizadas.",
  "sources": [
    {
      "label": "Apple: Guía de seguridad personal, gestionar los metadatos de ubicación en Fotos",
      "url": "https://support.apple.com/guide/personal-safety/ips0d7a5df82",
      "supports": "Al compartir desde Fotos, Opciones permite desactivar la ubicación; quien recibe una foto con metadatos de ubicación puede saber dónde se tomó. Consulta asistida (búsqueda web de Claude, 15/12/2026): se leyeron fragmentos devueltos por el buscador, no la página completa."
    },
    {
      "label": "Google Fotos: entender, buscar y editar la ubicación de tus fotos",
      "url": "https://support.google.com/photos/answer/6153599",
      "supports": "El ajuste que elimina la geolocalización solo afecta a lo que se comparte por enlace; si descargas la foto y la envías de otra forma, puede conservar la ubicación. Consulta asistida (búsqueda web de Claude, 15/12/2026): se leyeron fragmentos devueltos por el buscador, no la página completa."
    },
    {
      "label": "ExifTool: etiquetas GPS",
      "url": "https://exiftool.org/TagNames/GPS.html",
      "supports": "Las coordenadas se guardan en el bloque GPS de EXIF (GPSLatitude, GPSLongitude, GPSAltitude y sus referencias). Consulta asistida (búsqueda web de Claude, 15/12/2026): se leyeron fragmentos devueltos por el buscador, no la página completa."
    }
  ],
  "related": [
    "h02-que-revela-exif",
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
    "evidence": "Apple (guía de seguridad personal: Opciones > Ubicación, Localización > Cámara > Nunca), ExifTool (etiquetas GPS) y Google Fotos (ubicación al compartir y puntos de referencia). Corregidas una atribución a Google y la frase sobre el ajuste permanente."
  }
}
---
## Dónde se guarda la ubicación

Cuando la cámara del teléfono tiene permiso para usar la ubicación, escribe las coordenadas dentro del propio archivo, en el bloque GPS de los metadatos EXIF: latitud, longitud y, a veces, altitud. No se ven en la imagen, pero cualquiera que reciba el archivo original puede leerlas con un visor de metadatos.

Que una app borre esos datos al publicar depende de la app y de cómo envíes la foto. Por eso conviene revisar el archivo antes de mandarlo, sobre todo si es una foto tomada en casa.

## En iPhone

Apple explica que, al compartir desde Fotos, puedes tocar **Opciones** y desactivar **Ubicación** antes de enviar. Según su guía de seguridad personal, quien recibe una foto con ubicación puede saber dónde se tomó. Ese interruptor actúa en cada envío. Si no quieres que la cámara guarde la ubicación, Apple indica en la misma guía que puedes elegir **Nunca** en Ajustes > Privacidad y seguridad > Localización > Cámara.

## En Google Fotos

Google Fotos tiene un ajuste para quitar la geolocalización de lo que compartes **por enlace**. Su ayuda aclara el límite: si descargas la foto y la envías de otra forma, puede seguir llevando la ubicación.

## Con la herramienta de Vélix

1. Abre [Quitar metadatos](/quitar-metadatos) y elige tus fotos.
2. Mira el informe: si la foto tiene coordenadas, aparecen marcadas.
3. Pulsa «Limpiar metadatos» y descarga la copia.

La foto no se sube a ningún servidor: se procesa en tu navegador. Los píxeles no cambian, así que la calidad es la misma.

## Lo que la limpieza no oculta

Quitar las coordenadas no borra lo que se ve en la imagen. Google recuerda en su ayuda que alguien puede adivinar el lugar por los puntos de referencia que se ven en la foto. Fíjate también en carteles o matrículas. Revisa también el fondo antes de publicar.

Si quieres saber qué más datos guarda una foto, lee [qué revela el EXIF de una foto](/herramientas/que-revela-el-exif-de-una-foto).
