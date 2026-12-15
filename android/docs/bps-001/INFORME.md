# BPS-001 · Blue Pixel Studio: informe

15/12/2026. Rama `claude/blue-pixel-studio`, creada a partir de `claude/recuperar-quitar-metadatos`. **No se ha abierto PR, ni fusionado, ni publicado**: queda a la espera de revisión (auditoría de Dark) y de la aprobación del CEO.

**Sobre BLS-DOC-001:** el encargo pide seguir BLS-DOC-001, pero ese documento **no existe en el repositorio**. Lo busqué en todas las ramas y en el historial, sin resultados. Por eso seguí la convención que ya usa el repositorio (`docs/<id>/INFORME.md`, con «Qué cambió», «Pruebas», «Capturas» y «Límites y siguiente paso»). Si BLS-DOC-001 exige otra estructura, este informe se adapta cuando se reciba el original; no lo he reconstruido.

Documentos de esta entrega:
- [`INVESTIGACION.md`](INVESTIGACION.md): investigación previa. Cubre el motor recuperado y sus limitaciones (L1–L9), C2PA, ubicación en Android, arquitectura y bibliotecas.
- [`PRUEBAS.md`](PRUEBAS.md): comandos exactos, resultados, fallos encontrados y lo que **no** se ha probado.
- [`capturas/`](capturas/): nueve pantallas renderizadas con Robolectric. **No son de un teléfono real.**
- [`../../README.md`](../../README.md): cómo compilar y probar.

## Encargo

App Android independiente para procesar imágenes, reutilizando el motor recuperado. Prioridad: **eliminar metadatos**, distinguiendo los datos privados (ubicación, dispositivo) de los avisos de autoría y procedencia (C2PA, IA), que deben poder conservarse.

Condiciones y cómo se han cumplido:

| Condición | Estado |
|---|---|
| Procesamiento local, sin servicios de pago ni servidores | Cumplido. El APK no declara el permiso `INTERNET`; lo comprobé con `aapt dump permissions` sobre el APK de release. Todas las dependencias son de código abierto (AndroidX y Kotlin). |
| Reutilizar el motor | Cumplido. Lo porté a Kotlin y en el modo «Quitar todo» produce **los mismos bytes** que el motor web en los 10 archivos de prueba. |
| Calidad original al quitar solo metadatos | Cumplido. «Eliminar metadatos» y «Quitar ubicación» no recomprimen. Lo verifiqué con Pillow sobre 23 salidas: los píxeles son idénticos. |
| Investigar C2PA y separar privados de procedencia | Hecho; ver `INVESTIGACION.md` §2. |
| No modificar el sitio de Vélix Gaming | Cumplido. Todos los cambios están dentro de `android/`. |
| No usar el nombre excluido | Cumplido. Una búsqueda sin distinguir mayúsculas en `android/` no da resultados. |
| Investigar antes de implementar | Hecho; ver `INVESTIGACION.md`. |

## Qué cambió

Todo está en `android/`, un proyecto Gradle independiente con dos módulos.

**`:engine`**, Kotlin/JVM puro, sin Android:
- **Port de `metadata.ts`**: contenedores JPEG, PNG y WebP; TIFF/EXIF; quitar todo conservando la orientación y el ICC.
- **Lectura ampliada**:
  - XMP, interpretado de verdad (GPS, `dc:creator`, `dc:rights`, `DigitalSourceType`).
  - IPTC-IIM (APP13).
  - Parámetros de generación IA en PNG.
  - Herramientas IA declaradas en `Software` o `CreatorTool`.
- **Lector C2PA propio** (JUMBF + CBOR, sin dependencias):
  - Lee el generador, el título, las acciones, el tipo de origen digital, el firmante y el emisor del certificado (x5chain).
  - Comprueba el hash de datos (`c2pa.hash.data`).
  - **No verifica la firma ni la confianza**, y la app lo dice.
- **Tres modos de limpieza**:
  - **Solo privados** (predeterminado): conserva la autoría y el aviso de IA si se eligen.
  - **Quitar todo**: idéntico al motor web.
  - **Solo GPS**: vacía las coordenadas sin mover ni un byte del resto.
- **Política de credencial C2PA**: *Conservar* (predeterminada; avisa de que dejará de validar), *Retirar* o *No tocar el archivo*.
- **Metadatos mínimos tras recodificar**: al comprimir o convertir se vuelve a escribir solo la orientación, la autoría y el aviso de IA elegidos, nunca la ubicación ni el dispositivo.
- **Corrección L9**: los textos EXIF se decodifican en UTF-8 estricto y, si no lo son, en Latin-1.

**`:app`**, Android con Jetpack Compose:
- **Diseño** inspirado en la referencia:
  - Fondo grafito, tarjetas redondeadas y vidrio esmerilado.
  - Iconos ilustrados dibujados en Canvas, uno por herramienta.
  - Tipografía Inter (licencia OFL, en `LICENSES/`).
  - Acentos azules.
- **Navegación**:
  - Rejilla de 3 columnas en Inicio.
  - Barra inferior flotante: Inicio, Galería, Historial.
  - Menú lateral y Ajustes.
  - Transiciones de deslizamiento, fundido y escala entre pantallas.
- **Herramientas**:
  - Eliminar metadatos.
  - Ver metadatos (resumen por categorías y todos los datos).
  - Quitar ubicación (GPS).
  - Comprimir (por calidad o por tamaño objetivo).
  - Cambiar resolución.
  - Convertir JPG/PNG/WebP.
  - Procesar por lotes (cadena de operaciones).
  - Procedencia e IA.
  - Privacidad y autoría (añadir autor y derechos).
  - Comparar (deslizador antes/después y diferencias de metadatos).
  - Recortar y rotar.
- **Resultados**: guardar en la galería (`Imágenes/Blue Pixel Studio`, sin permisos de almacenamiento), compartir, e historial local con borrado.
- **Entrada**:
  - Selector de fotos del sistema.
  - Selector de documentos («Archivos»), que conserva el GPS original.
  - «Compartir con» desde otras apps (una o varias imágenes).
  - Se pide «Ubicación de fotos» para leer el GPS real.
- **Seguridad**:
  - Sin `INTERNET`.
  - FileProvider limitado a la carpeta de resultados de la caché.
  - Límite de 150 MB por archivo y de 48 MP al recodificar.
  - Cancelación cooperativa de los lotes.

**Decisiones de diseño respecto a la referencia:**
- La tarjeta «IA y autoría» se dividió en «Procedencia e IA» (análisis) y «Privacidad y autoría» (acción).
- La herramienta principal es la primera y el banner de Inicio lleva directamente a ella.
- Cada informe marca con un punto qué datos son privados y diferencia por colores ubicación, dispositivo, fechas, autoría y datos técnicos.

**Herramientas auxiliares** (fuera de la app; solo para generar y verificar pruebas):
- `tools/fixtures/make_fixtures.py` y `make_showcase.py`: generan imágenes con EXIF, XMP, IPTC y credenciales C2PA reales firmadas con un certificado de prueba. **El certificado no se ha subido.**
- `tools/verify_outputs.py`: comprueba las salidas con Pillow y con la biblioteca oficial `c2pa-python`.

## Pruebas (resumen)

Detalle y comandos en [`PRUEBAS.md`](PRUEBAS.md).

| Conjunto | Resultado |
|---|---|
| Motor: paridad con las 11 pruebas web | 11/11 |
| Motor: archivos reales, C2PA, modos, fuzz (300 mutaciones por archivo) | 11/11 |
| Motor: codificación de textos | 1/1 |
| App: procesador en Robolectric | 8/8 |
| App: capturas de pantalla (Roborazzi) | 9/9 |
| Verificación externa (Pillow + c2pa-python) de 23 salidas | correcto |
| `assembleDebug` y `assembleRelease` (R8) | correctos; release de 3,6 MB |

## Capturas

Renderizadas con Robolectric (gráficos nativos, perfil Pixel 7, API 36). **No proceden de un emulador ni de un teléfono.**

| | | |
|---|---|---|
| ![Inicio](capturas/01-inicio.png) | ![Herramientas](capturas/02-todas-las-herramientas.png) | ![Eliminar metadatos](capturas/03-eliminar-metadatos.png) |
| ![Resultados](capturas/04-resultados.png) | ![Ver metadatos](capturas/05-ver-metadatos.png) | ![Procedencia e IA](capturas/06-procedencia-e-ia.png) |
| ![Comparar](capturas/07-comparar.png) | ![Ajustes](capturas/08-ajustes.png) | ![Historial](capturas/09-historial.png) |

## Límites y riesgos

- **No se ha probado en un dispositivo ni en un emulador**: el entorno no tiene KVM. Faltan por comprobar en un teléfono:
  - el selector de fotos y la redacción de la ubicación;
  - el permiso «Ubicación de fotos»;
  - el guardado en la galería real;
  - el rendimiento con fotos de 50 MP;
  - las animaciones a 60/120 Hz.
- **Al conservar la credencial C2PA, deja de validar.** Cualquier cambio de bytes rompe el hash de datos; lo confirmé con c2pa-python. La app lo avisa. Mantenerla válida exigiría volver a firmar con un certificado de Blue Lab Studios (c2pa-android), lo que queda fuera de esta fase.
- **La firma C2PA no se verifica en el teléfono**: se muestran el firmante y el emisor *declarados*.
- **HEIC, AVIF y Ultra HDR**: la limpieza sin pérdida solo admite JPEG, PNG y WebP. En Ultra HDR se pierde el mapa de ganancia (L8).
- **Selector de fotos**: según fuentes secundarias quita la ubicación por defecto. «Ver metadatos» podría decir que no hay GPS; se avisa y se ofrece «Archivos».
- **Firma del APK de release**: usa la clave de depuración, solo para poder instalarlo en pruebas. Para distribuirlo hace falta una clave de Blue Lab Studios, que no debe subirse al repositorio.

## Siguiente paso

1. Instalar `app-release.apk` en un teléfono Android 10+ y repetir la lista de `PRUEBAS.md` §5.
2. Decidir si se integra c2pa-android para verificar firmas y, con un certificado propio, volver a firmar tras limpiar.
3. Que Dark audite la rama y que el CEO apruebe antes de cualquier fusión o distribución.
