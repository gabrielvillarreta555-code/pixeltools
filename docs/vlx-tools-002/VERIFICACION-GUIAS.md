# VLX-TOOLS-002 · Verificación independiente de las seis guías

Fecha: 15/12/2026. Política aplicada: VX-VERIFY-002, aprobada por el CEO el 29/11/2026.

## Método

- La verificación la hizo un agente distinto del que redactó las guías. Ese agente no tenía el contexto de redacción ni leyó `docs/`: solo los seis `.md` de `content/juegos/h0*.md`.
- Clasificó cada afirmación como CONFIRMADO-DIRECTO, CONFIRMADO-ASISTIDO, NO CONFIRMADO o CONTRADICHO, y dio un veredicto por guía (PUBLICABLE, PUBLICABLE CON CORRECCIONES o RETENER).
- **Ninguna fuente pudo abrirse directamente.** Los dominios support.apple.com, support.google.com, exiftool.org, iptc.org, metawatch.iptc.org y c2pa.org devolvieron `ENOTFOUND`, porque no están permitidos en la red del entorno. Por eso no hay ninguna afirmación CONFIRMADO-DIRECTO: toda la evidencia procede de fragmentos devueltos por una búsqueda web asistida.
- No se marca `humanReview`: ninguna persona ha revisado las guías.

## Resultado y correcciones aplicadas

| Guía | Veredicto | Correcciones aplicadas |
|---|---|---|
| h01 · Quitar la ubicación de una foto | Publicable con correcciones | «Google recuerda… un edificio, un cartel o una matrícula» atribuía a Google más de lo que dice (solo habla de puntos de referencia). Se ha cambiado. También se sustituyó «no hemos encontrado un ajuste que lo deje desactivado siempre» por el ajuste que indica Apple: Localización > Cámara > Nunca. |
| h02 · Qué revela el EXIF | Publicable | Ninguna. |
| h03 · ¿Imagen creada con IA? | Publicable con correcciones | La paráfrasis «los editores suelen eliminarlos» exageraba lo que dice la guía C2PA 2.2; se ha cambiado por «en el sector es habitual eliminar o separar los metadatos». La etiqueta de la fuente pasa a ser «IPTC Metawatch: uso de los valores…». |
| h04 · Medidas de YouTube | Publicable con correcciones | El límite de 2 MB procede del blog de 2011. Guías recientes indican que hoy solo rige al subir desde el móvil, así que ya no se presenta como absoluto. La medida de 2560 × 1440 se atribuye ahora a la ayuda de YouTube (answer 12950272). Se añade que la foto de perfil se muestra a 98 × 98 px (answer 10456525). |
| h05 · Medidas de Twitch y Discord | Publicable con correcciones | Streamlabs no da 256 × 256 (da 800 × 800), así que la foto de perfil queda como «sin acuerdo: 256, 512 u 800 px». La medida de 1200 × 480 se atribuye a Twitch Creator Camp. Los 10 MB pasan a la foto de perfil; para el banner, se indica que por encima de 10 MB Twitch lo comprime, según guías de terceros. Se precisa «nivel 2 de mejoras o servidor Partner» y se retira la frase sin confirmar «se ve detrás del tráiler». |
| h06 · WebP a JPG | Publicable | Se retira una frase sin fuente de la metainformación («la referencia JPEG no es un codificador moderno»). |

Las mismas cifras de YouTube y Twitch se corrigieron también en el catálogo de herramientas (`scripts/editorial/tools.mjs`): las notas de las fuentes y los consejos de cada formato.

## Estado de publicación

Cada guía lleva `assistedReview: {status: "done", date: "2026-12-15", method, evidence}`. El método indica que fue un agente separado y que las páginas no se abrieron. Con eso, el build de producción las publica: pasa de 128 a 134 rutas. `tests/tools.test.ts` exige que toda guía publicada en producción tenga la verificación documentada.

Pendiente recomendado: cuando la red permita abrir support.google.com, comprobar directamente la tabla de peso de miniaturas de YouTube.
