---
{
  "id": "h06-webp-a-jpg",
  "slug": "que-es-webp-y-cuando-convertirlo-a-jpg",
  "tools": [
    "/convertir-webp-a-jpg",
    "/convertir-webp-a-png",
    "/comprimir-imagen"
  ],
  "title": "Qué es WebP y cuándo conviene convertirlo a JPG o PNG",
  "description": "WebP pesa menos que JPG y PNG según Google, pero algunas apps y formularios no lo aceptan. Cuándo convertirlo, a qué formato y qué se pierde al hacerlo.",
  "answer": "WebP es un formato de imagen de Google que, según sus propias pruebas, ocupa menos que JPG y PNG con una calidad parecida. Conviene convertirlo cuando una app, un formulario o un programa no lo acepta: a JPG si es una foto, y a PNG si tiene transparencia o vas a seguir editándolo. La conversión no mejora la calidad.",
  "kind": "guia",
  "scope": "Guía explicativa. Las cifras de compresión son las que publica Google con su metodología y se citan como tales; dependen del codificador y de los ajustes. Fuentes consultadas mediante consulta asistida.",
  "sources": [
    {
      "label": "Google Developers: WebP, un formato de imagen para la web",
      "url": "https://developers.google.com/speed/webp",
      "supports": "Según Google, WebP sin pérdida ocupa un 26 % menos que PNG y WebP con pérdida entre un 25 % y un 34 % menos que JPEG con un índice SSIM equivalente. Consulta asistida (búsqueda web de Claude, 15/12/2026): se leyeron fragmentos devueltos por el buscador, no la página completa."
    },
    {
      "label": "Google Developers: estudio de compresión de WebP",
      "url": "https://developers.google.com/speed/webp/docs/webp_study",
      "supports": "Metodología de la comparación con JPEG a igual SSIM. Consulta asistida (búsqueda web de Claude, 15/12/2026): se leyeron fragmentos devueltos por el buscador, no la página completa."
    }
  ],
  "related": [
    "h04-medidas-youtube"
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
    "evidence": "Estudio de WebP de Google (25-34 % menor que JPEG a igual SSIM; 26 % menor que PNG sin pérdida). Retirada una frase sin fuente."
  }
}
---
## Qué es WebP

WebP es un formato de imagen creado por Google para la web. Admite compresión con pérdida (como JPG), sin pérdida (como PNG), transparencia y animación. Según las pruebas de Google, un WebP con pérdida ocupa entre un 25 % y un 34 % menos que un JPG de calidad equivalente, y uno sin pérdida, un 26 % menos que un PNG. Son cifras de Google con su metodología: el ahorro real depende de la imagen y del programa que la guarde.

## Cuándo convertirlo

- **Una web o un formulario no acepta WebP.** Pasa a [JPG](/convertir-webp-a-jpg) si es una foto.
- **Un programa antiguo no lo abre.** JPG o PNG funcionan prácticamente en cualquier sitio.
- **Tiene fondo transparente** (un logotipo, un sticker). Pasa a [PNG](/convertir-webp-a-png): JPG no admite transparencia.
- **Vas a seguir editándolo.** PNG no pierde calidad al guardar varias veces.

## Qué se pierde

Convertir no recupera detalle: si el WebP ya perdió calidad al comprimirse, el JPG o el PNG la tendrán igual. El archivo convertido suele pesar más, y un WebP animado queda como una imagen fija. Si necesitas un peso concreto, comprime después con el [compresor](/comprimir-imagen).

## Y al revés

Si publicas imágenes en tu propia web, WebP suele ser buena opción por su peso. Puedes obtenerlo desde el [compresor](/comprimir-imagen) eligiendo WebP como formato de salida.
