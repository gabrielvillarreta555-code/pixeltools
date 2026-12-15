# BPS-001 · Registro de pruebas

15/12/2026. Entorno: contenedor Linux en la nube, sin KVM; JDK 21, Gradle 9.6.0, AGP 9.5.3, Kotlin 2.5.0, Android SDK con las plataformas 36 y 37.2 y build-tools 36.0.0.

Todas las pruebas se lanzan desde `android/` con:

```bash
export LC_ALL=C.UTF-8 ANDROID_HOME=/opt/android-sdk   # o la ruta de tu SDK
```

`LC_ALL=C.UTF-8` hace falta porque los nombres de las pruebas llevan tildes. Sin él, Gradle no puede escribir el informe HTML (ver §4).

## 1. Motor (`:engine`)

```bash
./gradlew :engine:test
```

| Clase | Pruebas | Resultado |
|---|---|---|
| `WebEngineParityTest`: las 11 pruebas de `tests/metadata.test.ts`, portadas | 11 | 11/11 |
| `RealFilesTest`: archivos reales generados con Pillow y c2pa-python | 11 | 11/11 |
| `TextEncodingTest`: textos EXIF en Latin-1 y UTF-8 | 1 | 1/1 |

Qué comprueba `RealFilesTest`:
- **Paridad byte a byte con el motor web.** Ejecuté el `metadata.ts` recuperado, empaquetado con esbuild, sobre los 10 archivos de `fixtures/` y guardé su salida en `fixtures/golden/*.ts-strip`. «Quitar todo» en Kotlin produce los mismos bytes. La única diferencia buscada está en PNG y WebP con C2PA: el port retira también `caBX` y `C2PA`, que el motor web dejaba (L1).
- La orientación y el GPS leídos coinciden con el informe del motor web (`*.ts-report.json`).
- Lee la credencial C2PA de JPEG, PNG y WebP; el hash de datos es válido en el original e inválido tras modificar.
- Aviso IPTC de IA, autoría (EXIF, XMP e IPTC) y parámetros de generación en PNG.
- «Solo privados» conserva «Ana Pérez», «© 2026 Blue Lab Studios», el aviso «Generada por IA» y la orientación 6; la credencial queda *conservada, ya no válida*.
- «Solo privados» sin autoría ni aviso equivale a «Quitar todo».
- Políticas de credencial *Retirar* y *No tocar el archivo*.
- «Solo GPS» no cambia el tamaño del archivo y los CRC del PNG siguen siendo válidos.
- Al aplicar metadatos mínimos a un WebP simple se crea la cabecera VP8X (corrige L6).
- Limpiar dos veces da el mismo resultado (idempotencia).
- Fuzz: 300 mutaciones aleatorias por archivo. El motor nunca falla con una excepción no controlada.

## 2. Verificación externa de las salidas del motor

Las pruebas del motor dejan sus salidas en `engine/build/test-outputs/`. Las comprobé con bibliotecas independientes: Pillow y la biblioteca oficial `c2pa-python` 0.39.1.

```bash
python -m venv venv && venv/bin/pip install pillow c2pa-python
venv/bin/python tools/verify_outputs.py engine/src/test/resources/fixtures engine/build/test-outputs
```

Resultado: **las 23 salidas se decodifican y sus píxeles son idénticos a los del original** (ninguna recompresión). C2PA:

| Salida | Estado según c2pa-python | Estado según la app |
|---|---|---|
| `private-c2pa-photo.{jpg,png,webp}` (Conservar) | `Invalid`: `assertion.dataHash.mismatch` | «Conservada, ya no válida» |
| `gps-c2pa-photo.jpg` | `Invalid`: `assertion.dataHash.mismatch` | «Conservada, ya no válida» |
| `strip-*`, `private-nocred-*` | Sin credencial | Retirada |

`signingCredential.untrusted` es lo esperado, porque el certificado es de prueba. La comprobación de hash de la app coincide con la oficial en todos los casos. **RESULTADO: correcto.**

## 3. App (`:app`) con Robolectric

```bash
./gradlew :app:testDebugUnitTest            # procesador y capturas
./gradlew :app:recordRoborazziDebug         # regenera docs/bps-001/capturas/
./gradlew :app:assembleDebug :app:assembleRelease
```

| Prueba (`ProcessorTest`, gráficos nativos, API 36) | Resultado |
|---|---|
| Limpieza sin pérdida con el motor | correcto |
| Comprimir recodifica sin copiar ubicación ni dispositivo | correcto |
| Comprimir hasta un tamaño objetivo | correcto |
| Convertir PNG con IA a WebP conserva el aviso de IA | correcto |
| Redimensionar por lado mayor y por porcentaje | correcto |
| Recortar y girar | correcto |
| Un lote limpia y redimensiona | correcto |
| La app procesa, guarda el historial y exporta a la galería (MediaStore de Robolectric) | correcto |

- `ScreenshotTest`: 9/9 pantallas capturadas en `docs/bps-001/capturas/`.
- `assembleDebug` y `assembleRelease` (R8): correctos. El APK de release pesa 3,6 MB.
- `aapt dump permissions app-release.apk`: solo `ACCESS_MEDIA_LOCATION` y el permiso interno que AndroidX genera para sus receptores. **No hay `INTERNET`.**
- Búsqueda del nombre excluido, sin distinguir mayúsculas, en `android/`: sin coincidencias.
- `git status`: no hay cambios fuera de `android/`, así que el sitio de Vélix no se ha tocado.

## 4. Fallos encontrados y cómo se resolvieron

| Fallo | Causa | Solución |
|---|---|---|
| Gradle no encontraba la toolchain de Java 17 | El entorno solo tiene JDK 21 | Se compila con destino JVM 17 sin fijar toolchain |
| AGP 9.5.3 rechaza Gradle 9.4.1 | Exige Gradle ≥ 9.6.0 | Wrapper actualizado a 9.6.0 |
| `androidx.core` 1.19.1 exige compileSdk 37 | Requisito de la biblioteca | Instalada la plataforma 37.2; `compileSdk = release(37) { minorApiLevel = 2 }` |
| La credencial C2PA v2 no mostraba el generador | En el claim v2, `claim_generator_info` es un mapa y no una lista | El lector acepta los dos formatos |
| Maven Central devolvía HTTP 429 al descargar el runtime nativo de Robolectric | Límite de peticiones | Se añadió el espejo oficial de Google para Maven Central en `settings.gradle.kts` |
| Gradle no podía escribir el informe de pruebas | Nombres con tildes y `LANG=C` | Ejecutar con `LC_ALL=C.UTF-8` |
| Una prueba no compilaba | `:` no está permitido en nombres de función de Kotlin | Prueba renombrada |
| 2 pruebas fallaban con «Ana P?rez» y «? 2026» | **El generador de imágenes de muestra.** Pillow escribió un `?` literal al guardar el EXIF con tildes; lo comprobé leyendo los bytes del archivo. No era un fallo de la app. | `make_showcase.py` escribe los textos como bytes Latin-1, como hacen muchas cámaras. |
| (consecuencia del anterior) | Investigando el fallo vi que el motor web decodifica el EXIF siempre como UTF-8, y un autor en Latin-1 sale como «Ana P�rez» (L9) | El motor decodifica en UTF-8 estricto y, si falla, en Latin-1. `TextEncodingTest` lo cubre. |
| En las capturas, las miniaturas salían vacías | La captura se tomaba antes de que terminara la decodificación asíncrona | Caché de miniaturas en el ViewModel (también evita volver a decodificar en la app real); la prueba la precarga |

Avisos de compilación pendientes, que no bloquean: una sobrecarga obsoleta de `Slider` en Compose.

## 5. Lo que **no** se ha probado

No se ha ejecutado nada de lo siguiente, y no debe darse por aprobado:
- **Teléfono real o emulador**: el entorno no tiene KVM. Las capturas son de Robolectric.
- El selector de fotos del sistema y si quita la ubicación (`INVESTIGACION.md` §3).
- El diálogo del permiso «Ubicación de fotos» y `setRequireOriginal` con fotos reales de MediaStore.
- Guardar en la galería de un teléfono y que la imagen aparezca en Google Fotos.
- «Compartir con» desde otras apps.
- Rendimiento y memoria con fotos de 50 MP o con lotes de 100 imágenes.
- Fotos HEIC, AVIF y Ultra HDR de cámaras reales.
- Fotos de un Pixel con credencial C2PA de fábrica.
- Verificación criptográfica de firmas C2PA: no está implementada.
- Accesibilidad con TalkBack y tamaños de letra grandes.

**Lista para la prueba en un teléfono**, por hacer:
1. Instalar `app/build/outputs/apk/release/app-release.apk` en Android 10 o posterior.
2. Abrir con «Archivos» una foto con GPS, comprobar que «Ver metadatos» muestra la ubicación, y luego aplicar «Eliminar metadatos» → «Guardar».
3. Abrir el resultado en «Ver metadatos»: no debe aparecer ubicación ni dispositivo, y sí la autoría si se eligió conservarla.
4. Repetir con «Galería» y anotar si el selector entrega el GPS.
5. Procesar un lote de 20 fotos de la cámara y anotar el tiempo y si hay errores.
