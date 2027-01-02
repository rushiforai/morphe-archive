package tw.pamogug.manager.map

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import kotlin.math.acos
import kotlin.math.atan2
import kotlin.math.roundToInt
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
import tw.pamogug.manager.points.MapPoint
import tw.pamogug.manager.report.Fix

/**
 * A map with a pin in the middle on the place meant: moving the map moves it. Shows [point] where the data has it and the phone at [fix],
 * and goes to [jump] when that is set. [onMoved] is told the new place and whether the user moved it by hand.
 *
 * With [onDrawn] the map stands still and a finger draws on it which way the traffic goes instead. [to] are the ways to show.
 */
@Composable
fun PositionPicker(
    lat: Double, lng: Double, point: MapPoint?, fix: Fix?, jump: Fix?, modifier: Modifier = Modifier,
    to: List<Int> = emptyList(), onDrawn: ((Int) -> Unit)? = null, onMoved: (lat: Double, lng: Double, byHand: Boolean) -> Unit,
) {
    val dark = isSystemInDarkTheme()
    val theme by rememberUpdatedState(MaterialTheme.colorScheme)
    val density = LocalDensity.current.density
    val chinese = LocalContext.current.resources.configuration.locales[0].language == "zh"
    var map by remember { mutableStateOf<MapLibreMap?>(null) }
    var drawn by remember { mutableStateOf<PointsMap?>(null) }
    var failed by remember { mutableStateOf(false) }
    val view = rememberMapView(CameraPosition.Builder().target(LatLng(lat, lng)).zoom(17.5).build()) { map = it }
    val moved by rememberUpdatedState(onMoved)
    LaunchedEffect(map, dark) {
        val ready = map ?: return@LaunchedEffect
        drawn = null
        ready.setStyle(Style.Builder().fromUri(PointsMap.base(dark))) {
            failed = false
            drawn = PointsMap(ready, it, density, dark, chinese, theme)
        }
    }
    DisposableEffect(map) {
        val ready = map ?: return@DisposableEffect onDispose {}
        var byHand = false
        val begun = MapLibreMap.OnCameraMoveStartedListener { byHand = it == MapLibreMap.OnCameraMoveStartedListener.REASON_API_GESTURE }
        val still = MapLibreMap.OnCameraIdleListener { ready.cameraPosition.target?.let { moved(it.latitude, it.longitude, byHand) } }
        ready.addOnCameraMoveStartedListener(begun)
        val lost = MapView.OnDidFailLoadingMapListener { failed = true }
        ready.addOnCameraIdleListener(still)
        view.addOnDidFailLoadingMapListener(lost)
        onDispose {
            ready.removeOnCameraMoveStartedListener(begun)
            ready.removeOnCameraIdleListener(still)
            view.removeOnDidFailLoadingMapListener(lost)
        }
    }
    LaunchedEffect(drawn, point) { drawn?.show(listOfNotNull(point)) }
    LaunchedEffect(drawn, fix) { drawn?.locate(fix) }
    LaunchedEffect(jump) { jump?.let { map?.animateCamera(CameraUpdateFactory.newLatLngZoom(LatLng(it.lat, it.lng), 18.0)) } }

    Box(modifier.clipToBounds(), Alignment.Center) {
        AndroidView({ view }, Modifier.fillMaxSize())
        if (onDrawn != null) Drawing(to, point == null, onDrawn) else Pin()
        Credit(Modifier.align(Alignment.BottomStart))
        Loading(drawn != null, failed)
    }
}

/** Its tip is in the middle. */
@Composable
private fun Pin() {
    val ink = MaterialTheme.colorScheme.primary
    val edge = MaterialTheme.colorScheme.surface
    Canvas(Modifier.size(PIN_WIDTH.dp, (2 * PIN_HEIGHT).dp)) { pin(center, ink, edge) }
}

internal const val PIN_WIDTH = 34
internal const val PIN_HEIGHT = 46

/** The place meant, with its tip at [tip]. Unlike the round blue dot where the phone is, and the round points of the data. */
internal fun DrawScope.pin(tip: Offset, ink: Color, edge: Color) {
    val radius = 13.dp.toPx()
    val head = Offset(tip.x, tip.y - 29.dp.toPx())
    // The sides touch the round head where they leave it.
    val side = Math.toDegrees(acos(radius / (tip.y - head.y)).toDouble()).toFloat()
    val path = Path().apply {
        arcTo(Rect(head, radius), 90 + side, 360 - 2 * side, true)
        lineTo(tip.x, tip.y)
        close()
    }
    drawPath(path, edge, style = Stroke(5.dp.toPx(), join = StrokeJoin.Round))
    drawPath(path, ink)
    drawCircle(edge, 5.dp.toPx(), head)
}

/** [mark]: there is no point in the middle yet, so one is drawn there. */
@Composable
private fun Drawing(to: List<Int>, mark: Boolean, onDrawn: (Int) -> Unit) {
    val ink = MaterialTheme.colorScheme.primary
    val edge = MaterialTheme.colorScheme.surface
    var stroke by remember { mutableStateOf<Pair<Offset, Offset>?>(null) }
    val drawn by rememberUpdatedState(onDrawn)
    Canvas(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.08f)).pointerInput(Unit) {
            detectDragGestures(
                onDragStart = { stroke = it to it },
                onDragCancel = { stroke = null },
                onDragEnd = {
                    val line = stroke?.let { it.second - it.first }
                    stroke = null
                    // Shorter it was a tap.
                    if (line != null && line.getDistance() > 28.dp.toPx()) drawn(bearing(line.x, line.y))
                },
            ) { change, _ ->
                change.consume()
                stroke = stroke?.copy(second = change.position)
            }
        },
    ) {
        if (mark) {
            drawCircle(edge, 11.dp.toPx())
            drawCircle(ink, 8.dp.toPx())
        }
        val line = stroke
        if (line != null) arrow(line.first, bearing((line.second - line.first).x, (line.second - line.first).y), 0f, maxOf(20.dp.toPx(), (line.second - line.first).getDistance()), ink, edge)
        else for (way in to) arrow(center, way, 26.dp.toPx(), 104.dp.toPx(), ink, edge)
    }
}

private fun DrawScope.arrow(at: Offset, degrees: Int, from: Float, length: Float, ink: Color, edge: Color) = translate(at.x, at.y) {
    rotate(degrees.toFloat(), Offset.Zero) {
        val head = 15.dp.toPx()
        val path = Path().apply {
            moveTo(0f, -from)
            lineTo(0f, -length)
            moveTo(-head, head - length)
            lineTo(0f, -length)
            lineTo(head, head - length)
        }
        for ((colour, width) in listOf(edge to 12.dp, ink to 7.dp)) drawPath(path, colour, style = Stroke(width.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

/** Which way a line goes on a map with north above, 0 is north. */
internal fun bearing(right: Float, down: Float) = Math.floorMod(Math.toDegrees(atan2(right, -down).toDouble()).roundToInt(), 360)
