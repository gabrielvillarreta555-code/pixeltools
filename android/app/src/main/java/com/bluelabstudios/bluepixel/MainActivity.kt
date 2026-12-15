package com.bluelabstudios.bluepixel

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.core.content.IntentCompat
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.bluelabstudios.bluepixel.data.Tool
import com.bluelabstudios.bluepixel.ui.components.pressable
import com.bluelabstudios.bluepixel.ui.icons.Line
import com.bluelabstudios.bluepixel.ui.icons.LineIcon
import com.bluelabstudios.bluepixel.ui.icons.ToolIcon
import com.bluelabstudios.bluepixel.ui.screens.AboutScreen
import com.bluelabstudios.bluepixel.ui.screens.AllToolsScreen
import com.bluelabstudios.bluepixel.ui.screens.CompareScreen
import com.bluelabstudios.bluepixel.ui.screens.CropScreen
import com.bluelabstudios.bluepixel.ui.screens.GalleryScreen
import com.bluelabstudios.bluepixel.ui.screens.HistoryScreen
import com.bluelabstudios.bluepixel.ui.screens.HomeScreen
import com.bluelabstudios.bluepixel.ui.screens.MetadataScreen
import com.bluelabstudios.bluepixel.ui.screens.ProvenanceScreen
import com.bluelabstudios.bluepixel.ui.screens.ResultsScreen
import com.bluelabstudios.bluepixel.ui.screens.SettingsScreen
import com.bluelabstudios.bluepixel.ui.screens.ToolScreen
import com.bluelabstudios.bluepixel.ui.theme.BluePixelTheme
import com.bluelabstudios.bluepixel.ui.theme.Palette
import kotlinx.coroutines.launch

object BuildConfigInfo { const val VERSION = BuildConfig.VERSION_NAME }

class MainActivity : ComponentActivity() {
    private val vm: AppViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT), navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT))
        super.onCreate(savedInstanceState)
        val shared = sharedUris(intent)
        setContent { BluePixelTheme { App(vm, shared) } }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        sharedUris(intent).takeIf { it.isNotEmpty() }?.let { vm.setSelection(it) }
    }

    /** Imágenes compartidas desde otra app («Compartir › Blue Pixel Studio»). */
    private fun sharedUris(intent: Intent?): List<Uri> = when (intent?.action) {
        Intent.ACTION_SEND -> listOfNotNull(IntentCompat.getParcelableExtra(intent, Intent.EXTRA_STREAM, Uri::class.java))
        Intent.ACTION_SEND_MULTIPLE -> IntentCompat.getParcelableArrayListExtra(intent, Intent.EXTRA_STREAM, Uri::class.java).orEmpty()
        else -> emptyList()
    }
}

private object Routes {
    const val HOME = "inicio"; const val GALLERY = "galeria"; const val HISTORY = "historial"; const val TOOLS = "herramientas"
    const val SETTINGS = "ajustes"; const val ABOUT = "acerca"; const val RESULTS = "resultados"; const val METADATA = "metadatos"
    const val PROVENANCE = "procedencia"; const val COMPARE = "comparar"; const val CROP = "recortar"
    fun tool(t: Tool) = "herramienta/${t.id}"
    val tabs = listOf(HOME, GALLERY, HISTORY)
}

@Composable
fun App(vm: AppViewModel, shared: List<Uri>) {
    val nav = rememberNavController()
    val drawer = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }
    val message by vm.message.collectAsState()
    val entry by nav.currentBackStackEntryAsState()
    val route = entry?.destination?.route

    LaunchedEffect(message) { message?.let { snackbar.showSnackbar(it); vm.consumeMessage() } }
    LaunchedEffect(shared) { if (shared.isNotEmpty()) { vm.setSelection(shared); nav.navigate(Routes.tool(Tool.CLEAN)) } }

    fun openTool(tool: Tool) { vm.resetJob(); nav.navigate(Routes.tool(tool)) { launchSingleTop = true } }
    fun openTab(r: String) { nav.navigate(r) { popUpTo(Routes.HOME) { saveState = true }; launchSingleTop = true; restoreState = true } }
    val openMenu: () -> Unit = { scope.launch { drawer.open() } }

    ModalNavigationDrawer(drawerState = drawer, drawerContent = {
        ModalDrawerSheet(drawerContainerColor = Palette.Card, drawerShape = RoundedCornerShape(topEnd = 28.dp, bottomEnd = 28.dp)) {
            Column(Modifier.statusBarsPadding().padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ToolIcon(com.bluelabstudios.bluepixel.ui.icons.ToolArt.SHIELD, size = 40.dp)
                    Spacer(Modifier.width(12.dp))
                    Column { Text("Blue Pixel Studio", style = MaterialTheme.typography.titleMedium); Text("Blue Lab Studios", style = MaterialTheme.typography.bodySmall) }
                }
                Spacer(Modifier.height(20.dp))
                listOf(
                    Triple(Line.HOME, "Inicio") { openTab(Routes.HOME) },
                    Triple(Line.PLUS, "Todas las herramientas") { nav.navigate(Routes.TOOLS) },
                    Triple(Line.GALLERY, "Galería") { openTab(Routes.GALLERY) },
                    Triple(Line.HISTORY, "Historial") { openTab(Routes.HISTORY) },
                    Triple(Line.GEAR, "Ajustes") { nav.navigate(Routes.SETTINGS) },
                    Triple(Line.INFO, "Acerca de y privacidad") { nav.navigate(Routes.ABOUT) },
                ).forEach { (icon, label, action) ->
                    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).pressable { scope.launch { drawer.close() }; action() }.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        LineIcon(icon, Palette.TextSecondary, size = 22.dp)
                        Spacer(Modifier.width(14.dp))
                        Text(label, style = MaterialTheme.typography.titleSmall)
                    }
                }
            }
        }
    }) {
        Box(Modifier.fillMaxSize().background(Palette.Background)) {
            AppNavHost(nav, vm, openMenu, ::openTool)
            AnimatedVisibility(route in Routes.tabs, Modifier.align(Alignment.BottomCenter), enter = slideInVertically { it } + fadeIn(), exit = slideOutVertically { it } + fadeOut()) {
                BottomBar(route) { openTab(it) }
            }
            SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 96.dp))
        }
    }
}

@Composable
private fun AppNavHost(nav: NavHostController, vm: AppViewModel, openMenu: () -> Unit, openTool: (Tool) -> Unit) {
    val back: () -> Unit = { nav.popBackStack() }
    NavHost(
        nav, Routes.HOME,
        enterTransition = { slideInHorizontally(tween(320)) { it / 3 } + fadeIn(tween(320)) },
        exitTransition = { fadeOut(tween(200)) + scaleOut(tween(320), targetScale = 0.96f) },
        popEnterTransition = { fadeIn(tween(260)) + scaleIn(tween(320), initialScale = 0.96f) },
        popExitTransition = { slideOutHorizontally(tween(300)) { it / 3 } + fadeOut(tween(260)) },
    ) {
        composable(Routes.HOME, enterTransition = { fadeIn(tween(250)) }, exitTransition = { fadeOut(tween(200)) }) {
            HomeScreen(openMenu, { nav.navigate(Routes.SETTINGS) }, { vm.clearSelection(); openTool(it) }, { nav.navigate(Routes.TOOLS) })
        }
        composable(Routes.GALLERY, enterTransition = { fadeIn(tween(250)) }, exitTransition = { fadeOut(tween(200)) }) { GalleryScreen(vm, openMenu) { t -> nav.navigate(if (t == Tool.VIEW) Routes.METADATA else Routes.tool(t)) } }
        composable(Routes.HISTORY, enterTransition = { fadeIn(tween(250)) }, exitTransition = { fadeOut(tween(200)) }) { HistoryScreen(vm, openMenu) }
        composable(Routes.TOOLS) { AllToolsScreen(back) { vm.clearSelection(); openTool(it) } }
        composable(Routes.SETTINGS) { SettingsScreen(vm, back) { nav.navigate(Routes.ABOUT) } }
        composable(Routes.ABOUT) { AboutScreen(back) }
        composable("herramienta/{id}") { e ->
            val tool = Tool.byId(e.arguments?.getString("id") ?: "") ?: Tool.CLEAN
            ToolScreen(
                tool, vm, onBack = back,
                onFinished = { nav.navigate(Routes.RESULTS) { launchSingleTop = true } },
                onInspect = { t -> nav.navigate(if (t == Tool.PROVENANCE) Routes.PROVENANCE else Routes.METADATA) },
                onCompare = { nav.navigate(Routes.COMPARE) },
                onCrop = { nav.navigate(Routes.CROP) },
            )
        }
        composable(Routes.RESULTS) {
            ResultsScreen(vm, onDone = { vm.resetJob(); vm.clearSelection(); nav.popBackStack(Routes.HOME, inclusive = false) }, onCompare = { nav.navigate(Routes.COMPARE) })
        }
        composable(Routes.METADATA) { MetadataScreen(vm, back) { t -> openTool(t) } }
        composable(Routes.PROVENANCE) { ProvenanceScreen(vm, back) { t -> openTool(t) } }
        composable(Routes.COMPARE) { CompareScreen(vm, back) }
        composable(Routes.CROP) { CropScreen(vm, back) { nav.navigate(Routes.RESULTS) { popUpTo(Routes.CROP) { inclusive = true } } } }
    }
}

@Composable
private fun BottomBar(route: String?, onSelect: (String) -> Unit) {
    val shape = RoundedCornerShape(30.dp)
    Row(
        Modifier.navigationBarsPadding().padding(horizontal = 18.dp, vertical = 10.dp).fillMaxWidth().height(70.dp).clip(shape)
            .background(Color(0xE62A2C31)).border(1.dp, Palette.CardBorder, shape),
        horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically,
    ) {
        listOf(Triple(Routes.HOME, Line.HOME, "Inicio"), Triple(Routes.GALLERY, Line.GALLERY, "Galería"), Triple(Routes.HISTORY, Line.HISTORY, "Historial")).forEach { (r, icon, label) ->
            val active = route == r
            val color = if (active) Palette.Blue else Palette.TextSecondary
            Column(Modifier.weight(1f).pressable { onSelect(r) }, horizontalAlignment = Alignment.CenterHorizontally) {
                LineIcon(icon, color, size = 26.dp, filled = active)
                Spacer(Modifier.height(4.dp))
                Text(label, style = MaterialTheme.typography.labelSmall.copy(color = color))
            }
        }
    }
}
