package com.bluelabstudios.bluepixel.data

import com.bluelabstudios.bluepixel.ui.icons.ToolArt

/** Herramientas de la app. El orden prioriza la privacidad (metadatos primero). */
enum class Tool(
    val id: String,
    val title: String,
    val shortTitle: String,
    val description: String,
    val art: ToolArt,
    val multiple: Boolean,
    val outputSuffix: String,
) {
    CLEAN("limpiar", "Eliminar metadatos", "Eliminar\nmetadatos", "Quita ubicación, dispositivo, fechas y otros datos privados sin perder calidad.", ToolArt.ERASER, true, "limpia"),
    VIEW("ver", "Ver metadatos", "Ver\nmetadatos", "Consulta los datos EXIF, XMP, IPTC y la credencial de contenido de una imagen.", ToolArt.INFO, false, ""),
    GPS("gps", "Quitar ubicación", "Quitar\nubicación (GPS)", "Borra solo las coordenadas GPS y deja intacto el resto del archivo.", ToolArt.PIN_OFF, true, "sin-gps"),
    COMPRESS("comprimir", "Comprimir imagen", "Comprimir\nimagen", "Reduce el peso por calidad o hasta un tamaño objetivo.", ToolArt.COMPRESS, true, "comprimida"),
    RESIZE("redimensionar", "Cambiar resolución", "Cambiar\nresolución", "Cambia el tamaño en píxeles por porcentaje, lado mayor o medidas exactas.", ToolArt.RESIZE, true, "redimensionada"),
    CONVERT("convertir", "Convertir formato", "Convertir\nformato", "Convierte entre JPG, PNG y WebP.", ToolArt.CONVERT, true, "convertida"),
    BATCH("lotes", "Procesar por lotes", "Procesar\npor lotes", "Aplica varias operaciones a muchas imágenes a la vez.", ToolArt.LAYERS, true, "lote"),
    PROVENANCE("procedencia", "Procedencia e IA", "Procedencia\ne IA", "Analiza credenciales de contenido (C2PA) y avisos de imagen generada por IA.", ToolArt.SHIELD, false, ""),
    COMPARE("comparar", "Comparar imágenes", "Comparar\nimágenes", "Compara dos imágenes con un deslizador y sus diferencias de metadatos.", ToolArt.COMPARE, false, ""),
    CROP("recortar", "Recortar y rotar", "Recortar\ny rotar", "Recorta con proporciones, gira y voltea.", ToolArt.CROP, false, "recortada"),
    PRIVACY("autoria", "Privacidad y autoría", "Privacidad\ny autoría", "Elige qué datos privados quitar y qué autoría y avisos conservar o añadir.", ToolArt.AUTHOR, true, "privada");

    companion object {
        val home = listOf(CLEAN, VIEW, GPS, COMPRESS, RESIZE, CONVERT, BATCH, PROVENANCE, COMPARE)
        fun byId(id: String) = entries.firstOrNull { it.id == id }
    }
}
