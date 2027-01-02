package tw.pamogug.manager.map

import android.view.HapticFeedbackConstants
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedFilterChip
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.maplibre.android.MapLibre
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapLibreMapOptions
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
import tw.pamogug.manager.Graph
import tw.pamogug.manager.R
import tw.pamogug.manager.health.Status
import tw.pamogug.manager.points.MapPoint
import tw.pamogug.manager.report.Fix
import tw.pamogug.manager.report.ReportStart
import tw.pamogug.manager.ui.Grid
import tw.pamogug.manager.ui.Link
import tw.pamogug.manager.ui.Note
import tw.pamogug.manager.ui.ROW
import tw.pamogug.manager.ui.Screen
import tw.pamogug.manager.ui.StatusLine
import tw.pamogug.manager.ui.bottomInset
import tw.pamogug.manager.ui.openPage
import tw.pamogug.manager.ui.toast

private val KINDS = listOf(
    Triple("speed", R.string.map_speed, PointsMap.SPEED),
    Triple("enforcement", R.string.map_enforcement, PointsMap.ENFORCEMENT),
    Triple("zone", R.string.map_zone, PointsMap.ZONE),
)

/** Where the phone is and the enforcement points around it. */
@Composable
fun MapScreen(graph: Graph, open: (Screen) -> Unit) {
    val context = LocalContext.current
    val dark = isSystemInDarkTheme()
    val theme by rememberUpdatedState(MaterialTheme.colorScheme)
    val density = LocalDensity.current.density
    val chinese = context.resources.configuration.locales[0].language == "zh"
    var kinds by rememberSaveable { mutableStateOf(KINDS.map { it.first }) }
    var chosen by rememberSaveable { mutableStateOf<String?>(null) }
    // Where a finger was held on the map, to add a point there.
    var spot by rememberSaveable { mutableStateOf<LatLng?>(null) }
    // Where it was looked at last, to be there again after the phone was turned.
    var camera by rememberSaveable { mutableStateOf<CameraPosition?>(null) }
    var follow by rememberSaveable { mutableStateOf(true) }
    var failed by remember { mutableStateOf(false) }
    val points by produceState(emptyList<MapPoint>()) {
        value = withContext(Dispatchers.IO) { graph.points.held()?.points().orEmpty() + graph.points.community?.points().orEmpty() }
    }
    val point = points.find { it.id == chosen && it.kind in kinds }

    val (where, ask) = rememberWhereabouts()

    var map by remember { mutableStateOf<MapLibreMap?>(null) }
    var drawn by remember { mutableStateOf<PointsMap?>(null) }
    val view = rememberMapView(camera) { map = it }
    LaunchedEffect(map, dark) {
        val ready = map ?: return@LaunchedEffect
        drawn = null
        ready.setStyle(Style.Builder().fromUri(PointsMap.base(dark))) {
            failed = false
            drawn = PointsMap(ready, it, density, dark, chinese, theme)
        }
    }
    val tapped by rememberUpdatedState { at: LatLng ->
        spot = null
        chosen = drawn?.tapped(at)
    }
    val held by rememberUpdatedState { at: LatLng ->
        val ready = map
        if (graph.reports.open && ready != null) {
            view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
            chosen = null
            spot = at
            follow = false
        }
    }
    BackHandler(spot != null) { spot = null }
    val add = { at: LatLng, placed: Boolean ->
        spot = null
        graph.reports.start = ReportStart(null, at.latitude, at.longitude, graph.points.held()?.made, placed)
        open(Screen.REPORT)
    }
    DisposableEffect(map) {
        val ready = map ?: return@DisposableEffect onDispose {}
        val click = MapLibreMap.OnMapClickListener { tapped(it); true }
        val hold = MapLibreMap.OnMapLongClickListener { held(it); true }
        val moved = MapLibreMap.OnCameraMoveStartedListener { if (it == MapLibreMap.OnCameraMoveStartedListener.REASON_API_GESTURE) follow = false }
        val still = MapLibreMap.OnCameraIdleListener { camera = ready.cameraPosition }
        val lost = MapView.OnDidFailLoadingMapListener { failed = true }
        ready.addOnMapClickListener(click)
        ready.addOnMapLongClickListener(hold)
        ready.addOnCameraMoveStartedListener(moved)
        ready.addOnCameraIdleListener(still)
        view.addOnDidFailLoadingMapListener(lost)
        onDispose {
            ready.removeOnMapClickListener(click)
            ready.removeOnMapLongClickListener(hold)
            ready.removeOnCameraMoveStartedListener(moved)
            ready.removeOnCameraIdleListener(still)
            view.removeOnDidFailLoadingMapListener(lost)
        }
    }
    LaunchedEffect(drawn, points, kinds) { drawn?.show(points.filter { it.kind in kinds }) }
    LaunchedEffect(drawn, point) { drawn?.choose(point) }
    LaunchedEffect(drawn, spot) { drawn?.mark(spot) }
    LaunchedEffect(map, point?.id, spot) {
        val ready = map ?: return@LaunchedEffect
        val at = point?.let { LatLng(it.lat, it.lng) } ?: spot ?: return@LaunchedEffect
        // Further down, the panel would cover it.
        fun clear() {
            val y = ready.projection.toScreenLocation(at).y
            if (y > view.height * .4f) {
                follow = false
                ready.scrollBy(0f, view.height * .3f - y, 300)
            }
        }
        // From far away a finger covers whole streets.
        if (spot != null && ready.cameraPosition.zoom < CLOSE) ready.animateCamera(CameraUpdateFactory.newLatLngZoom(at, 16.0), object : MapLibreMap.CancelableCallback {
            override fun onCancel() {}
            override fun onFinish() = clear()
        }) else clear()
    }
    LaunchedEffect(drawn, where.fix) {
        val fix = where.fix
        drawn?.locate(fix)
        val ready = map
        if (drawn != null && ready != null && fix != null && follow)
            ready.animateCamera(CameraUpdateFactory.newLatLngZoom(LatLng(fix.lat, fix.lng), maxOf(ready.cameraPosition.zoom, 15.0)))
    }

    Box(Modifier.fillMaxSize()) {
        AndroidView({ view }, Modifier.fillMaxSize())
        // With large text they go on below instead of out of sight.
        FlowRow(Modifier.padding(horizontal = 8.dp), Arrangement.spacedBy(6.dp)) {
            for ((kind, name, colour) in KINDS) ElevatedFilterChip(
                kind in kinds, { kinds = if (kind in kinds) kinds - kind else kinds + kind }, { Text(stringResource(name), maxLines = 1) },
                // The colour that these have on the map, and only a ring while they are not on it.
                leadingIcon = { Box(Modifier.size(12.dp).border(2.dp, Color(colour), CircleShape).background(if (kind in kinds) Color(colour) else Color.Transparent, CircleShape)) },
            )
        }
        val panel = point ?: spot
        Column(Modifier.align(Alignment.BottomCenter).fillMaxWidth()) {
            Row(Modifier.fillMaxWidth().padding(start = 4.dp, end = 16.dp), Arrangement.spacedBy(8.dp), Alignment.Bottom) {
                Box(Modifier.weight(1f)) { if (panel != null) Credit() }
                Column(horizontalAlignment = Alignment.End) {
                    SmallFloatingActionButton(
                        {
                            when {
                                !where.allowed -> ask()
                                !where.on -> context.toast(R.string.map_location_off)
                                else -> {
                                    follow = true
                                    val fix = where.fix
                                    if (fix == null) context.toast(R.string.map_locating)
                                    else map?.animateCamera(CameraUpdateFactory.newLatLngZoom(LatLng(fix.lat, fix.lng), 16.0))
                                }
                            }
                        },
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        // Marked while the map goes along with the phone.
                        contentColor = if (follow && where.fix != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    ) { Icon(painterResource(R.drawable.ic_locate), stringResource(R.string.map_locate)) }
                    AnimatedVisibility(graph.reports.open && point == null && spot == null, enter = fadeIn(tween(200)), exit = fadeOut(tween(120))) {
                        val name = stringResource(R.string.report_missing)
                        // Read aloud is only what the icon says.
                        ExtendedFloatingActionButton({ Text(name) }, { Icon(painterResource(R.drawable.ic_add), name) }, {
                            val middle = map?.cameraPosition
                            val target = middle?.target
                            // From further away nobody can say where a pole stands.
                            if (target == null || middle.zoom < CLOSE) context.toast(R.string.report_zoom_in) else add(target, false)
                        }, Modifier.padding(top = 12.dp))
                    }
                    if (panel != null) Spacer(Modifier.height(8.dp))
                }
            }
            if (panel == null) Credit(Modifier.padding(start = 4.dp))
            AnimatedVisibility(panel != null, enter = fadeIn(tween(200)), exit = fadeOut(tween(120))) {
                // Still there while it goes away.
                val last = remember { mutableStateOf<Any?>(panel) }
                if (panel != null) last.value = panel
                // From one to the next the panel stays and what it says changes.
                AnimatedContent(
                    last.value, transitionSpec = { fadeIn(tween(200, 60)) togetherWith fadeOut(tween(90)) using SizeTransform { _, _ -> snap() } },
                    contentKey = { (it as? MapPoint)?.id ?: it }, label = "panel",
                ) { shown ->
                    when (shown) {
                        is MapPoint -> {
                            val report = {
                                val made = (if (shown.layer == "community") graph.points.community else graph.points.held())?.made
                                graph.reports.start = ReportStart(shown, shown.lat, shown.lng, made)
                                open(Screen.REPORT)
                            }
                            PointCard(shown, where.fix, report.takeIf { graph.reports.open }) { chosen = null }
                        }
                        is LatLng -> SpotCard(near(shown.latitude, shown.longitude, points), { add(shown, true) }, { spot = null }) {
                            spot = null
                            // It may be of a kind that is not on the map right now.
                            if (it.kind !in kinds) kinds = kinds + it.kind
                            chosen = it.id
                        }
                    }
                }
            }
            if (panel == null) Box(Modifier.padding(bottom = bottomInset()))
        }
        Loading(drawn != null, failed)
    }
}

/** From this zoom on, one can point at a pole. */
private const val CLOSE = 14.0

/** Metres. What stands nearer than this to a new point may be the same one. */
private const val NEAR = 50

/** Over a map that is not there yet, or cannot be. */
@Composable
internal fun BoxScope.Loading(done: Boolean, failed: Boolean) {
    if (failed) Surface(Modifier.align(Alignment.Center).padding(24.dp), ROW, MaterialTheme.colorScheme.surfaceContainer) {
        Text(stringResource(R.string.map_failed), Modifier.padding(16.dp))
    } else if (!done) CircularProgressIndicator(Modifier.align(Alignment.Center))
}

/** Those of [points] that may be the same as a new one there, with how far away they are, the nearest first. */
internal fun near(lat: Double, lng: Double, points: List<MapPoint>) =
    points.map { it to metres(lat, lng, it.lat, it.lng) }.filter { it.second <= NEAR }.sortedBy { it.second }

/** What is said of a place, at the bottom of the map. */
@Composable
private fun Panel(content: @Composable ColumnScope.() -> Unit) = Box(Modifier.fillMaxWidth(), Alignment.Center) {
    Surface(Modifier.widthIn(max = 560.dp).fillMaxWidth(), RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp), MaterialTheme.colorScheme.surfaceContainer, shadowElevation = 6.dp) {
        Column(Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp + bottomInset()), Arrangement.spacedBy(12.dp), content = content)
    }
}

private val BUTTON = RoundedCornerShape(14.dp)

@Composable
private fun PointCard(point: MapPoint, fix: Fix?, report: (() -> Unit)?, close: () -> Unit) = Panel {
    Row {
        PointName(point, Modifier.weight(1f).padding(top = 14.dp))
        IconButton(close, Modifier.padding(top = 4.dp).offset(x = 12.dp)) { Icon(painterResource(R.drawable.ic_close), stringResource(R.string.close)) }
    }
    PointFacts(point, fix)
    if (point.status == "maybe_removed") StatusLine(Status.WARNING, stringResource(R.string.point_maybe_removed))
    Row(Modifier.heightIn(min = 48.dp), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
        Text(point.sources(), Modifier.weight(1f), MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
        if (report != null) FilledTonalButton(report, Modifier.heightIn(min = 48.dp), shape = BUTTON) { Text(stringResource(R.string.report_this)) }
    }
}

/** For a place that was held: a point can be added there, unless it is one of those [near] it, which can be looked at with [look]. */
@Composable
private fun SpotCard(near: List<Pair<MapPoint, Double>>, add: () -> Unit, cancel: () -> Unit, look: (MapPoint) -> Unit) = Panel {
    Column(Modifier.padding(top = 16.dp), Arrangement.spacedBy(2.dp)) {
        Text(stringResource(if (near.isEmpty()) R.string.spot_title else R.string.spot_near), Modifier.semantics { heading() }, style = MaterialTheme.typography.titleLarge)
        Note(stringResource(if (near.isEmpty()) R.string.spot_how else R.string.spot_near_how))
    }
    // At a large junction there may be many.
    if (near.isNotEmpty()) Column(Modifier.heightIn(max = 176.dp).verticalScroll(rememberScrollState())) {
        for ((point, metres) in near) Link(R.drawable.ic_place, point.title(), away(metres) + " · " + point.address) { look(point) }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(cancel, Modifier.weight(1f).heightIn(min = 48.dp), shape = BUTTON) { Text(stringResource(R.string.cancel)) }
        Button(add, Modifier.weight(1f).heightIn(min = 48.dp), shape = BUTTON) { Text(stringResource(R.string.report_missing), textAlign = TextAlign.Center) }
    }
}

/** What it is and where. */
@Composable
internal fun PointName(point: MapPoint, modifier: Modifier = Modifier) = Column(modifier, Arrangement.spacedBy(2.dp)) {
    Text(point.title(), Modifier.semantics { heading() }, style = MaterialTheme.typography.titleLarge)
    Note(point.address)
}

/** What is known of it, side by side under its names. */
@Composable
internal fun PointFacts(point: MapPoint, fix: Fix? = null) {
    val facts = listOfNotNull(
        R.string.fact_limit to (point.limit?.let { stringResource(R.string.point_kmh, it) } ?: stringResource(R.string.point_unknown)),
        point.limitSlow?.let { R.string.fact_limit_slow to stringResource(R.string.point_kmh, it) },
        when (point.lane) {
            "fast" -> R.string.fact_lane to stringResource(R.string.point_lane_fast)
            "slow" -> R.string.fact_lane to stringResource(R.string.point_lane_slow)
            else -> null
        },
        R.string.fact_to to point.heading(),
        fix?.let { R.string.fact_away to away(metres(it.lat, it.lng, point.lat, point.lng)) },
    )
    Grid(if (facts.size == 4) 2 else 3, facts, Arrangement.spacedBy(12.dp)) { (name, value), modifier ->
        // The values stay in line where one of the names needs two lines.
        Column(modifier.semantics(mergeDescendants = true) {}, Arrangement.SpaceBetween) {
            Text(stringResource(name), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelMedium)
            Text(value, style = MaterialTheme.typography.titleMedium)
        }
    }
}

internal val ITEMS = mapOf(
    "speed" to R.string.item_speed, "average" to R.string.item_average, "red" to R.string.item_red, "pedestrian" to R.string.item_pedestrian,
    "wrongway" to R.string.item_wrongway, "lane" to R.string.item_lane, "turn" to R.string.item_turn, "ban" to R.string.item_ban,
    "box" to R.string.item_box, "sidewalk" to R.string.item_sidewalk, "belt" to R.string.item_belt, "junction" to R.string.item_junction,
)

private val OF = mapOf(
    "speed" to R.string.of_speed, "average" to R.string.of_average, "red" to R.string.of_red, "pedestrian" to R.string.of_pedestrian,
    "wrongway" to R.string.of_wrongway, "lane" to R.string.of_lane, "turn" to R.string.of_turn, "ban" to R.string.of_ban,
    "box" to R.string.of_box, "sidewalk" to R.string.of_sidewalk, "belt" to R.string.of_belt, "junction" to R.string.of_junction,
)

@Composable
private fun MapPoint.title(): String {
    val what = items.mapNotNull { OF[it] }.map { stringResource(it) }
    return when {
        kind == "speed" -> stringResource(R.string.point_speed)
        kind == "zone" -> stringResource(R.string.point_zone)
        what.isEmpty() -> stringResource(R.string.point_enforcement)
        else -> stringResource(R.string.point_enforcement_of, what.joinToString(stringResource(R.string.point_join))).replaceFirstChar { it.uppercase() }
    }
}

@Composable
private fun MapPoint.heading() = when {
    bothWays || to.size > 1 -> stringResource(R.string.point_both)
    to.isEmpty() -> stringResource(R.string.point_unknown)
    else -> way(to[0])
}

/** The way that traffic goes at [degrees], in a word. */
@Composable
internal fun way(degrees: Int) = stringResource(R.string.point_to, stringArrayResource(R.array.headings)[wind(degrees)])

@Composable
private fun MapPoint.sources(): String {
    val from = listOfNotNull(
        R.string.point_npa.takeIf { national }, R.string.point_county.takeIf { county }, R.string.point_community.takeIf { layer == "community" },
        R.string.point_corrected.takeIf { reported && layer != "community" },
    )
    return stringResource(R.string.point_source, from.map { stringResource(it) }.joinToString(stringResource(R.string.point_join)))
}

@Composable
internal fun away(metres: Double) =
    if (metres < 1000) stringResource(R.string.point_away_m, metres.toInt()) else stringResource(R.string.point_away_km, metres / 1000)

/** A map that lives as long as the screen. */
@Composable
internal fun rememberMapView(camera: CameraPosition?, ready: (MapLibreMap) -> Unit): MapView {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val view = remember {
        MapLibre.getInstance(context)
        val options = MapLibreMapOptions.createFromAttributes(context)
            .camera(camera ?: CameraPosition.Builder().target(LatLng(23.7, 120.9)).zoom(6.4).build())
            // Moves with the screen it is on when that slides in.
            .textureMode(true)
            .logoEnabled(false).attributionEnabled(false).rotateGesturesEnabled(false).tiltGesturesEnabled(false).compassEnabled(false)
            .minZoomPreference(5.5).maxZoomPreference(19.0)
        MapView(context, options).apply {
            onCreate(null)
            getMapAsync(ready)
        }
    }
    DisposableEffect(lifecycle) {
        var state = Lifecycle.State.CREATED
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> view.onStart()
                Lifecycle.Event.ON_RESUME -> view.onResume()
                Lifecycle.Event.ON_PAUSE -> view.onPause()
                Lifecycle.Event.ON_STOP -> view.onStop()
                else -> return@LifecycleEventObserver
            }
            state = event.targetState
        }
        lifecycle.addObserver(observer)
        onDispose {
            lifecycle.removeObserver(observer)
            if (state == Lifecycle.State.RESUMED) view.onPause()
            if (state >= Lifecycle.State.STARTED) view.onStop()
            view.onDestroy()
        }
    }
    return view
}

/** Whom the base map comes from, which has to be on every map. Where one line is too long, the names go on below. */
@Composable
internal fun Credit(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    FlowRow(
        modifier.padding(8.dp).clip(RoundedCornerShape(6.dp)).background(MaterialTheme.colorScheme.surface.copy(alpha = 0.8f))
            .clickable { context.openPage("https://www.openstreetmap.org/copyright") }.padding(horizontal = 6.dp, vertical = 3.dp),
        Arrangement.spacedBy(3.dp),
    ) {
        val names = stringResource(R.string.map_credit).split(" · ")
        names.forEachIndexed { i, name ->
            Text(if (i < names.lastIndex) "$name ·" else name, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
