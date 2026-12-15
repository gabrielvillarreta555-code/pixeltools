package com.bluelabstudios.bluepixel

import android.net.Uri
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import org.robolectric.Shadows.shadowOf
import java.io.File

/** Copia un recurso de prueba a un archivo y devuelve su Uri file://. */
fun resourceUri(path: String): Uri {
    val context = ApplicationProvider.getApplicationContext<android.app.Application>()
    val bytes = object {}.javaClass.getResource("/$path")!!.readBytes()
    val file = File(context.cacheDir, "entrada-" + path.substringAfterLast('/')).apply { writeBytes(bytes) }
    return Uri.fromFile(file)
}

/** Espera a que termine el trabajo en curso, dejando correr el hilo principal de Robolectric. */
fun awaitJob(vm: AppViewModel): JobState.Finished {
    repeat(600) {
        shadowOf(Looper.getMainLooper()).idle()
        (vm.job.value as? JobState.Finished)?.let { return it }
        Thread.sleep(25)
    }
    error("El trabajo no terminó")
}

fun idleUntil(timeoutMs: Long = 15_000, condition: () -> Boolean) {
    val end = System.currentTimeMillis() + timeoutMs
    while (System.currentTimeMillis() < end) {
        shadowOf(Looper.getMainLooper()).idle()
        if (condition()) return
        Thread.sleep(25)
    }
    error("Tiempo de espera agotado")
}
