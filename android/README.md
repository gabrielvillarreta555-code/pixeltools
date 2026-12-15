# Blue Pixel Studio (Android)

App Android de Blue Lab Studios para procesar imágenes **en el propio teléfono**. Su función principal es eliminar metadatos privados (ubicación, dispositivo, fechas) conservando, si se quiere, la autoría y los avisos de procedencia e IA.

Es un proyecto Gradle independiente: no forma parte del sitio web del repositorio ni lo modifica.

- `engine/`: motor de metadatos en Kotlin/JVM puro. Es un port del `src/lib/metadata.ts` recuperado, ampliado con XMP, IPTC y C2PA.
- `app/`: la app en Jetpack Compose.
- `tools/`: scripts para generar y verificar imágenes de prueba. No forman parte de la app.
- `docs/bps-001/`: investigación, informe, registro de pruebas y capturas.

## Requisitos

- JDK 17 o posterior.
- Android SDK con `platforms;android-37.2` y `build-tools;36.0.0`.
- Un archivo `local.properties` con `sdk.dir=/ruta/al/sdk`, o la variable `ANDROID_HOME`.

## Compilar y probar

```bash
export LC_ALL=C.UTF-8          # los nombres de las pruebas llevan tildes
./gradlew :engine:test         # motor: paridad con la web, C2PA, fuzz
./gradlew :app:testDebugUnitTest   # procesador y capturas (Robolectric)
./gradlew :app:recordRoborazziDebug   # regenera docs/bps-001/capturas/
./gradlew :app:assembleRelease  # app/build/outputs/apk/release/
```

- El APK de release se firma con la clave de depuración **solo para pruebas internas**. Para distribuirlo hace falta una clave propia, que no debe subirse al repositorio.
- `settings.gradle.kts` incluye el espejo de Google para Maven Central, porque Maven Central limita las descargas (HTTP 429) en entornos compartidos.

## Privacidad

- La app no declara el permiso `INTERNET`: no puede enviar nada fuera del teléfono.
- Los ajustes y el historial se guardan en el almacenamiento privado de la app.
