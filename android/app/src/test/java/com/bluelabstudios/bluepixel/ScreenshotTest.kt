package com.bluelabstudios.bluepixel

import androidx.compose.runtime.Composable
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.bluelabstudios.bluepixel.data.Tool
import com.bluelabstudios.bluepixel.engine.CleanOptions
import com.bluelabstudios.bluepixel.processing.Operation
import com.bluelabstudios.bluepixel.ui.screens.AllToolsScreen
import com.bluelabstudios.bluepixel.ui.screens.CompareScreen
import com.bluelabstudios.bluepixel.ui.screens.HistoryScreen
import com.bluelabstudios.bluepixel.ui.screens.HomeScreen
import com.bluelabstudios.bluepixel.ui.screens.MetadataScreen
import com.bluelabstudios.bluepixel.ui.screens.ProvenanceScreen
import com.bluelabstudios.bluepixel.ui.screens.ResultsScreen
import com.bluelabstudios.bluepixel.ui.screens.SettingsScreen
import com.bluelabstudios.bluepixel.ui.screens.ToolScreen
import com.bluelabstudios.bluepixel.ui.theme.BluePixelTheme
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Capturas de las pantallas principales renderizadas con Robolectric (sin emulador).
 * Se generan con: ./gradlew :app:recordRoborazziDebug → docs/bps-001/capturas/.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = RobolectricDeviceQualifiers.Pixel7)
class ScreenshotTest {
    private val app = ApplicationProvider.getApplicationContext<android.app.Application>()

    private fun shot(name: String, content: @Composable () -> Unit) =
        captureRoboImage("../docs/bps-001/capturas/$name.png") { BluePixelTheme { content() } }

    /** Precarga las miniaturas en la caché del ViewModel para que la captura no salga antes que la imagen. */
    private fun warm(vm: AppViewModel, px: Int, uris: List<android.net.Uri>) =
        kotlinx.coroutines.runBlocking { uris.forEach { vm.thumbnail(it, px) } }

    @Test fun inicio() = shot("01-inicio") { HomeScreen({}, {}, {}, {}) }

    @Test fun todasLasHerramientas() = shot("02-todas-las-herramientas") { AllToolsScreen({}, {}) }

    @Test fun eliminarMetadatos() {
        val vm = AppViewModel(app)
        vm.setSelection(listOf(resourceUri("showcase/paisaje.jpg"), resourceUri("showcase/arte-ia.png"), resourceUri("showcase/credencial-ia.jpg")))
        warm(vm, 240, vm.selection.value)
        shot("03-eliminar-metadatos") { ToolScreen(Tool.CLEAN, vm, {}, {}, {}, {}, {}) }
    }

    @Test fun resultados() {
        val vm = AppViewModel(app)
        vm.setSelection(listOf(resourceUri("showcase/paisaje.jpg"), resourceUri("showcase/arte-ia.png"), resourceUri("showcase/credencial-ia.jpg")))
        vm.process(Tool.CLEAN, Operation.Clean(CleanOptions()))
        awaitJob(vm)
        shot("04-resultados") { ResultsScreen(vm, {}, {}) }
    }

    @Test fun verMetadatos() {
        val vm = AppViewModel(app)
        vm.inspect(listOf(resourceUri("showcase/paisaje.jpg")))
        idleUntil { vm.inspection.value.isNotEmpty() }
        warm(vm, 300, vm.inspection.value.map { it.uri })
        shot("05-ver-metadatos") { MetadataScreen(vm, {}, {}) }
    }

    @Test fun procedencia() {
        val vm = AppViewModel(app)
        vm.inspect(listOf(resourceUri("showcase/credencial-ia.jpg"), resourceUri("showcase/arte-ia.png")))
        idleUntil { vm.inspection.value.size == 2 }
        warm(vm, 240, vm.inspection.value.map { it.uri })
        shot("06-procedencia-e-ia") { ProvenanceScreen(vm, {}, {}) }
    }

    @Test fun comparar() {
        val vm = AppViewModel(app)
        vm.setSelection(listOf(resourceUri("showcase/paisaje.jpg")))
        vm.process(Tool.COMPRESS, Operation.Compress(35, null, com.bluelabstudios.bluepixel.data.OutFormat.ORIGINAL))
        val done = awaitJob(vm)
        val item = done.results.first()
        vm.setCompare(item.sourceUri, android.net.Uri.fromFile(item.file))
        shot("07-comparar") { CompareScreen(vm, {}) }
    }

    @Test fun ajustes() = shot("08-ajustes") { SettingsScreen(AppViewModel(app), {}, {}) }

    @Test fun historial() {
        val vm = AppViewModel(app)
        vm.setSelection(listOf(resourceUri("showcase/paisaje.jpg"), resourceUri("showcase/arte-ia.png")))
        vm.process(Tool.CLEAN, Operation.Clean(CleanOptions()))
        awaitJob(vm)
        idleUntil { vm.history.value.isNotEmpty() }
        shot("09-historial") { HistoryScreen(vm, {}) }
    }
}
