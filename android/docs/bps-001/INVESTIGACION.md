# BPS-001 · Investigación previa

Blue Pixel Studio, aplicación Android de Blue Lab Studios. Investigación hecha el 15/12/2026, antes de implementar, sobre la rama `claude/blue-pixel-studio` (creada a partir de `claude/recuperar-quitar-metadatos`).

Las afirmaciones llevan su origen:
- **Comprobado**: lo ejecuté o lo medí en esta sesión.
- **Fuente**: lo leí en una referencia externa, enlazada.
- **Sin verificar**: lo afirma una fuente secundaria o falta probarlo en un dispositivo real.

## 1. El motor recuperado

Origen: `src/lib/metadata.ts` (519 líneas), `tests/metadata.test.ts` (11 pruebas) y `src/lib/zip.ts`. Se crearon en el commit `4213341` (29/10/2026) y se retiraron en `3129dde` (25/11/2026). Los recuperé en `cece7fb`.

**Qué hace bien** (comprobado):
- Trabaja sobre los bytes de JPEG, PNG y WebP sin recomprimir: los píxeles no cambian.
- Conserva la orientación EXIF en un bloque mínimo y el perfil de color ICC.
- Tolera archivos dañados.

**Limitaciones encontradas** (comprobadas con archivos reales generados en esta sesión):

| # | Limitación | Consecuencia |
|---|---|---|
| L1 | Ignora las credenciales C2PA. En JPEG borra el APP11 (JUMBF) sin avisar; en PNG (`caBX`) y WebP (`C2PA`) las deja dentro del archivo. | Tras limpiar, c2pa-python informa: JPEG `ManifestNotFound`; PNG y WebP `Invalid` con `assertion.dataHash.mismatch`. El resultado es incoherente entre formatos y no avisa a nadie. |
| L2 | No interpreta el XMP: solo dice «Datos XMP». | No ve el GPS del XMP (`exif:GPSLatitude`), ni el aviso IPTC de IA (`Iptc4xmpExt:DigitalSourceType`), ni el autor `dc:creator`. |
| L3 | No interpreta los registros IPTC-IIM (APP13). | Autor, copyright y ciudad aparecen como un genérico «Datos IPTC». |
| L4 | Los parámetros de generación IA en PNG (`parameters`, `prompt`, `workflow`) aparecen con la palabra clave en bruto. | No los reconoce como indicio de IA ni como dato potencialmente privado (el prompt). |
| L5 | Solo tiene un modo: quitarlo todo. | No puede conservar autoría ni avisos de procedencia, que era el objetivo planteado. |
| L6 | Solo añade EXIF a un WebP si este ya tiene cabecera `VP8X`. | En WebP simples se pierde la orientación (raro en la práctica). |
| L7 | No admite HEIC ni AVIF. | En Android hay que recodificarlos con ImageDecoder, y entonces sí hay recompresión. |
| L8 | Descarta lo que haya tras el EOI del JPEG. | En fotos Ultra HDR se pierde el mapa de ganancia, así que la imagen deja de ser HDR. Es el mismo comportamiento que tenía la web; ahora se avisa. |
| L9 | Decodifica los textos EXIF siempre como UTF-8 (`TextDecoder` no estricto). | Un autor guardado en Latin-1 por cámaras o programas antiguos («Ana P\xe9rez») aparece como «Ana P�rez». Se detectó durante las pruebas de la app (ver `PRUEBAS.md`); el port usa UTF-8 estricto y, si falla, Latin-1. |

**¿Es compatible con Android?** El motor es TypeScript, y en Android hay tres caminos:

1. **WebView o Capacitor** ejecutando el TypeScript tal cual. Reutiliza el código al 100 %, pero añade un WebView, el procesamiento por lotes compite con el hilo de la interfaz y exportar a la galería exige un puente nativo.
2. **Motor JavaScript incrustado** (QuickJS o J2V8). Mantiene el código fuente, pero suma una dependencia nativa por cada ABI y su mantenimiento.
3. **Portarlo a Kotlin** y demostrar la equivalencia con los mismos casos de prueba más una comparación byte a byte con la salida del motor web. **Es el elegido.** El motor no depende del navegador (solo de bytes, `DataView` y CRC-32), el port es directo y queda como un módulo JVM puro que se prueba sin emulador.

## 2. Credenciales de contenido C2PA

Pruebas hechas en esta sesión con la biblioteca oficial `c2pa-python` 0.39.1 y un certificado de prueba ES256 (comprobado):

- Una imagen firmada se lee como `Valid`. Sin un ancla de confianza, el estado incluye `signingCredential.untrusted`.
- **Cualquier cambio en los bytes invalida la credencial**:
  - Quitar el EXIF y el XMP de un JPEG firmado da `assertion.dataHash.mismatch`.
  - Cambiar 7 bytes del modelo de cámara sin alterar el tamaño también da `assertion.dataHash.mismatch`.
  - El hash de datos (`c2pa.hash.data`) cubre todo el archivo menos la propia credencial.
- Contenedores: en JPEG va en APP11 (JUMBF repartido en paquetes «JP»), en PNG en el bloque `caBX` y en WebP en el bloque `C2PA`.

**Conclusión de diseño:**
- Con la tecnología disponible no se puede «quitar lo privado y conservar una credencial válida». Hay dos salidas:
  - (a) Conservarla, sabiendo que un verificador la mostrará como modificada.
  - (b) Volver a firmar con un certificado propio, poniendo el original como ingrediente.
- La opción (b) necesita un certificado de firma de Blue Lab Studios, y para que los verificadores lo consideren de confianza debe figurar en la lista de confianza de C2PA. Queda fuera de esta fase.
- La app ofrece tres políticas, configurables y explicadas en pantalla:
  - **Conservar** (por defecto): la credencial se mantiene y se avisa de que dejará de validar.
  - **Retirar**: la credencial desaparece y se mantiene el aviso IPTC de IA.
  - **No tocar**: los archivos con credencial no se modifican.
- La credencial también puede contener datos privados: aserciones EXIF con GPS, aserciones de identidad (CAWG) y miniaturas de los ingredientes. La app los detecta y lo indica.

**Bibliotecas para Android** (fuente):
- [c2pa-android](https://opensource.contentauthenticity.org/docs/c2pa-android/) ([referencia](https://contentauth.github.io/c2pa-android)) es la biblioteca oficial de la CAI. Envuelve el núcleo en Rust mediante JNI y permite leer, validar y firmar. Pide minSdk 28 y se distribuye por GitHub Packages (`org.contentauth:c2pa`) o JitPack.
- No la incluí en esta fase, por tres motivos:
  1. Añade bibliotecas nativas por ABI y varios MB.
  2. Sin un certificado propio solo aportaría validación criptográfica.
  3. GitHub Packages exige credenciales para compilar.
- La app lee la credencial con un lector JUMBF/CBOR propio, sin dependencias. Además, **comprueba el hash de datos**: es la misma comprobación que da `dataHash.mismatch` en la biblioteca oficial, y en las pruebas los resultados coinciden en todos los casos. **No verifica la firma ni la cadena de confianza**, y la interfaz lo dice siempre.
- Contexto (fuente, [Google Security Blog, 09/2025](https://security.googleblog.com/2025/09/pixel-android-trusted-images-c2pa-content-credentials.html)): Google anunció credenciales C2PA en la cámara de los Pixel. Las fotos de esos teléfonos pueden llegar ya con credencial, y la política «Conservar» o «No tocar» es relevante desde el primer día.

**Aviso IPTC de origen digital:** es independiente de C2PA y no está firmado. Va en el XMP como `Iptc4xmpExt:DigitalSourceType`, con valores como `trainedAlgorithmicMedia`. Sobrevive a la limpieza porque la app lo vuelve a escribir en un XMP mínimo. Es la forma de **mantener la transparencia sobre la IA** cuando la credencial se retira o deja de ser válida.

## 3. Ubicación en Android

- Desde Android 10, las apps sin `ACCESS_MEDIA_LOCATION` reciben las fotos **con el GPS redactado**.
  - Fuente: [Android Developers, Access media files from shared storage](https://developer.android.com/training/data-storage/shared/media).
  - Fuente: [CommonsWare, EXIF Metadata Redaction](https://commonsware.com/Q/pages/chap-location-002).
  - Para leer el original hay que pedir el permiso y llamar a `MediaStore.setRequireOriginal()`. La app lo hace en las URI de MediaStore.
- Según fuentes secundarias (sin verificar en un dispositivo), el selector de fotos del sistema también quita la ubicación por defecto. En 2025 se añadió una opción para compartirla ([Android Authority](https://www.androidauthority.com/android-photo-picker-location-3683074/)).
- **Riesgo para la herramienta de lectura:** «Ver metadatos» podría decir «sin GPS» cuando la foto original sí lo tiene. Mitigaciones aplicadas:
  - Se pide el permiso «Ubicación de fotos».
  - Se ofrece la entrada «Archivos» (selector de documentos), además de «Galería».
  - Cuando no hay GPS y no se pudo pedir el original, se muestra un aviso explícito.
- **Pendiente:** comprobarlo en un teléfono real (ver PRUEBAS.md).

## 4. Arquitectura elegida

| Decisión | Elección | Motivo |
|---|---|---|
| Interfaz | Kotlin + Jetpack Compose (BOM 2026.12.00), Material 3 como base con tema propio | Estética tipo iOS a medida, animaciones nativas y sin WebView |
| Versiones mínima y objetivo | minSdk 29 (Android 10), targetSdk 36, compileSdk 37.2 | MediaStore con `RELATIVE_PATH` sin permisos de almacenamiento, ImageDecoder y `loadThumbnail`. compileSdk 37 lo exige `androidx.core` 1.19. |
| Motor | Módulo `:engine` en Kotlin/JVM puro | Se prueba sin Android y es idéntico al motor web en el modo «Quitar todo» |
| Recodificación | `ImageDecoder` (aplica la orientación) + `Bitmap.compress` (JPEG, PNG, WebP con y sin pérdida en API 30+) | Sin bibliotecas de terceros ni servicios de pago |
| Entrada | Photo Picker + selector de documentos + «Compartir con» desde otras apps | No hace falta `READ_MEDIA_IMAGES` |
| Salida | MediaStore → `Imágenes/Blue Pixel Studio` | Exportación directa a la galería sin permisos |
| Persistencia | SharedPreferences (ajustes) y JSON privado (historial) | Sin bases de datos ni cuentas; todo local |
| Red | **Sin permiso `INTERNET`** en el manifiesto | Garantiza el procesamiento local |
| Pruebas | JUnit (motor), Robolectric con gráficos nativos (procesador) y Roborazzi (capturas) | No hay KVM en este entorno, así que no se puede usar un emulador |

**Bibliotecas descartadas:**
- Coil y Glide, para cargar imágenes: basta con `loadThumbnail` e ImageDecoder.
- Room, para el historial: un JSON es suficiente.
- `androidx.exifinterface`: el motor propio cubre más (XMP, IPTC, C2PA) y escribe sin recomprimir.
- uCrop, para recortar: el recorte es propio y no arrastra vistas XML.

## 5. Nombre y marca

- La app se llama **Blue Pixel Studio** en todas partes.
- El nombre que el encargo pidió no usar no aparece en la app, en el código ni en esta documentación. Lo comprobé con una búsqueda sin distinguir mayúsculas sobre todo `android/`: no hay coincidencias.
- La tarjeta de la referencia que combinaba IA y autoría se convirtió en dos herramientas:
  - «Procedencia e IA» (análisis).
  - «Privacidad y autoría» (limpieza conservando autoría y avisos).
