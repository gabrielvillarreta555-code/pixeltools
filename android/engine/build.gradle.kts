// Motor de metadatos en Kotlin puro (JVM): se prueba sin emulador y lo usa la app Android.
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("org.jetbrains.kotlin.jvm")
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin { compilerOptions { jvmTarget.set(JvmTarget.JVM_17) } }

dependencies {
    testImplementation("junit:junit:4.13.2")
}

tasks.test {
    // Las salidas se guardan para comprobarlas fuera (c2pa-python y Pillow): ver tools/verify_outputs.py.
    systemProperty("bps.outDir", layout.buildDirectory.dir("test-outputs").get().asFile.absolutePath)
    testLogging { events("failed"); exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL }
}
