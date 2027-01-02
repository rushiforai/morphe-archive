package tw.pamogug.manager.ui

import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import tw.pamogug.manager.Graph
import tw.pamogug.manager.R
import tw.pamogug.manager.health.Status
import tw.pamogug.manager.map.MapScreen
import tw.pamogug.manager.report.ReportScreen

enum class Screen(@param:StringRes val title: Int?) {
    HOME(null),
    FILE(R.string.file_title),
    RUN(R.string.run_title),
    HEALTH(R.string.health_title),
    LOG(R.string.log_title),
    SETTINGS(R.string.settings_title),
    KEYS(R.string.keys_title),
    ABOUT(R.string.about_title),
    LICENCE(R.string.about_licence_title),
    NOTICE(R.string.about_notice_title),
    MAP(R.string.map_title),
    REPORT(R.string.report_title),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManagerUi(graph: Graph, opened: Boolean, onOpened: () -> Unit) {
    val context = LocalContext.current
    val appearance by graph.appearance.appearance.collectAsStateWithLifecycle()
    ManagerTheme(appearance.dynamicColour) {
        var path by rememberSaveable { mutableStateOf(listOf(Screen.HOME)) }
        val kept = rememberSaveableStateHolder()
        val microg by graph.microg.state.collectAsStateWithLifecycle()
        val state by graph.flow.state.collectAsStateWithLifecycle()
        var linksChanged by remember { mutableIntStateOf(0) }
        val checks = rememberChecks(graph.health, state, microg.present, linksChanged)
        MicrogInstall(graph.microg, microg, graph.installer)
        LaunchedEffect(opened) {
            if (opened) {
                path = listOf(Screen.HOME, Screen.FILE)
                onOpened()
            }
        }
        val open = { screen: Screen -> if (path.last() != screen) path = path + screen }
        val back = {
            if (path.size > 1) {
                // Opened again, it starts from the top.
                kept.removeState(path.last().name)
                path = path.dropLast(1)
            }
        }
        BackHandler(path.size > 1, back)
        // The arrow at the top goes the same way, also where a screen has steps of its own.
        val system = LocalOnBackPressedDispatcherOwner.current?.onBackPressedDispatcher
        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top),
            topBar = {
                TopAppBar(
                    title = { (if (path.last() == Screen.REPORT) graph.reports.title else path.last().title)?.let { Text(stringResource(it), Modifier.semantics { heading() }) } },
                    navigationIcon = { if (path.size > 1) BarButton(R.drawable.ic_back, stringResource(R.string.back), onClick = { system?.onBackPressed() }) },
                    actions = {
                        when (path.last()) {
                            Screen.HOME -> {
                                // Without Maps everything is missing, which the main button already says.
                                val attention = state.installed != null && checks.orEmpty().any { it.status == Status.PROBLEM || it.status == Status.WARNING }
                                BarButton(
                                    R.drawable.ic_health, stringResource(if (attention) R.string.health_attention else R.string.health_title), attention,
                                ) { open(Screen.HEALTH) }
                                BarButton(R.drawable.ic_history, stringResource(R.string.log_title)) { open(Screen.LOG) }
                                BarButton(R.drawable.ic_settings, stringResource(R.string.settings_title)) { open(Screen.SETTINGS) }
                            }
                            Screen.LOG -> BarButton(R.drawable.ic_share, stringResource(R.string.log_share)) { context.shareLog(graph.flow.log) }
                            else -> {}
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
                )
            },
        ) { padding ->
            AnimatedContent(
                path, Modifier.padding(padding),
                transitionSpec = {
                    val way = if (targetState.size >= initialState.size) 1 else -1
                    (fadeIn() + slideInHorizontally { way * it / 12 }) togetherWith (fadeOut() + slideOutHorizontally { -way * it / 12 })
                },
                contentKey = { it.last() },
                label = "screen",
            ) { shown ->
                val screen = shown.last()
                kept.SaveableStateProvider(screen.name) {
                    when (screen) {
                        Screen.HOME -> HomeScreen(graph.flow, graph.microg, graph.update, graph.installer, open)
                        Screen.FILE -> FileScreen(graph.flow, onStarted = { path = listOf(Screen.HOME, Screen.RUN) })
                        Screen.RUN -> RunScreen(graph.flow, graph.installer, open)
                        Screen.HEALTH -> HealthScreen(checks, graph, onLinksChanged = { linksChanged++ }, onPatch = { open(Screen.FILE) }, onInstall = { open(Screen.RUN) }, hasOutput = state.output != null)
                        Screen.LOG -> LogScreen(graph.flow)
                        Screen.SETTINGS -> SettingsScreen(graph.settings, graph.appearance, graph.points, graph.reports.open, open)
                        Screen.KEYS -> KeysScreen(graph.keys)
                        Screen.ABOUT -> AboutScreen(open)
                        Screen.LICENCE -> DocumentScreen("LICENSE", reflow = true)
                        Screen.NOTICE -> DocumentScreen("NOTICE", reflow = false)
                        Screen.MAP -> MapScreen(graph, open)
                        Screen.REPORT -> ReportScreen(graph.reports, back)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BarButton(@DrawableRes icon: Int, spoken: String, mark: Boolean = false, onClick: () -> Unit) = TooltipBox(
    // Holding the button shows its name.
    TooltipDefaults.rememberTooltipPositionProvider(TooltipAnchorPosition.Below), { PlainTooltip { Text(spoken) } }, rememberTooltipState(),
) {
    IconButton(onClick) {
        BadgedBox({ if (mark) Badge(containerColor = Status.WARNING.color()) }) { Icon(painterResource(icon), spoken) }
    }
}
