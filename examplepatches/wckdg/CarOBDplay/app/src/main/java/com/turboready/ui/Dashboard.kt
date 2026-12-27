package com.turboready.ui

import com.turboready.core.Labels
import android.provider.Settings
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.turboready.R
import com.turboready.core.ConnStatus
import com.turboready.core.CooldownState
import com.turboready.core.LiveState
import com.turboready.core.TempLevel
import com.turboready.core.TempSource
import com.turboready.core.tempLevel
import com.turboready.data.AppSettings
import com.turboready.data.Prefs
import com.turboready.engine.TurboEngine
import com.turboready.service.MonitorService
import kotlin.math.roundToInt

private fun stateColor(st: LiveState, s: AppSettings): Color {
    val th = s.theme
    return when {
        st.cooldown is CooldownState.Running -> Color(th.cooldown)
        st.cooldown is CooldownState.Done -> Color(th.ready)
        st.level == TempLevel.COLD -> Color(th.cold)
        st.level == TempLevel.WARM -> Color(th.warm)
        st.level == TempLevel.READY -> Color(th.ready)
        else -> TR.Text3
    }
}

/** On dark app chrome a near-black theme colour (Alpine "ready") would vanish – lift it to white. */
private fun visible(c: Color): Color = if (c.red + c.green + c.blue < 0.45f) TR.White else c

@Composable
fun Dashboard(onSettings: () -> Unit) {
    val ctx = LocalContext.current
    val s by Prefs.flow.collectAsStateWithLifecycle()
    val st by TurboEngine.state.collectAsStateWithLifecycle()
    val running by MonitorService.running.collectAsStateWithLifecycle()

    BoxWithConstraints(Modifier.fillMaxSize().safeDrawingPadding().padding(horizontal = 14.dp, vertical = 10.dp)) {
        // Fits any window: full screen, split-screen half (side-by-side or stacked), phone or head unit.
        val wide = maxWidth > maxHeight * 1.05f
        val compact = maxWidth < 380.dp
        val dense = maxHeight < 460.dp
        val chrome = (if (dense) 48.dp else 64.dp) + (if (running) 0.dp else 76.dp) + 30.dp
        val tallCols = if (compact) 2 else 3
        val tileH = if (dense) 58.dp else 70.dp
        val tilesTall = tileH * ((6 + tallCols - 1) / tallCols) + 10.dp * ((6 + tallCols - 1) / tallCols)
        val heroWide = min(min(maxHeight - chrome, maxWidth * 0.44f), 300.dp).coerceAtLeast(110.dp)
        val heroTall = min(min(maxWidth * 0.62f, maxHeight - chrome - tilesTall - 12.dp), 280.dp).coerceAtLeast(110.dp)
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(if (dense) 6.dp else 12.dp)) {
            // top bar
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("TURBO", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Medium,
                    fontSize = if (compact) 16.sp else 20.sp)
                Text("READY", style = MaterialTheme.typography.headlineSmall, color = TR.Red,
                    fontSize = if (compact) 16.sp else 20.sp)
                Spacer(Modifier.weight(1f))
                Box(Modifier.size(8.dp).background(if (st.status == ConnStatus.CONNECTED || st.status == ConnStatus.DEMO) TR.White else TR.Red, CircleShape))
                IconButton(onClick = onSettings) {
                    Icon(painterResource(R.drawable.ic_m_settings), contentDescription = "Settings", tint = TR.Text2)
                }
            }
            if (!running) {
                Row(
                    Modifier.fillMaxWidth().border(1.dp, TR.Line, RoundedCornerShape(14.dp)).padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("Service is stopped", fontWeight = FontWeight.Medium)
                        Hint("Start it to read the car and share the data with Android Auto.")
                    }
                    PrimaryButton("Start") {
                        if (Prefs.current.overlayEnabled && !Settings.canDrawOverlays(ctx)) {
                            Toast.makeText(ctx, "Open settings and allow 'Display over other apps'", Toast.LENGTH_LONG).show()
                            onSettings()
                        } else {
                            Prefs.update { it.copy(serviceEnabled = true) }
                            MonitorService.start(ctx)
                        }
                    }
                }
            }
            if (wide) {
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Hero(st, s, heroWide, Modifier.weight(0.9f))
                    Tiles(st, s, columns = 2, dense = dense, modifier = Modifier.weight(1.1f))
                }
            } else {
                Hero(st, s, heroTall, Modifier.fillMaxWidth())
                Tiles(st, s, columns = tallCols, dense = dense, modifier = Modifier.fillMaxWidth())
            }
            Text(st.statusText, style = MaterialTheme.typography.bodySmall, color = TR.Text3,
                modifier = Modifier.align(Alignment.CenterHorizontally))
            if (!dense && st.oilInfo.isNotBlank()) Text(st.oilInfo, style = MaterialTheme.typography.bodySmall, color = TR.Text3,
                modifier = Modifier.align(Alignment.CenterHorizontally))
        }
    }
}

@Composable
private fun Hero(st: LiveState, s: AppSettings, size: Dp, modifier: Modifier) {
    val cd = st.cooldown
    val temp = st.displayTemp
    val ready = if (st.source == TempSource.COOLANT) s.coolReadyFrom else s.oilReadyFrom
    val progress = when {
        cd is CooldownState.Running -> cd.remainingSec / cd.totalSec.toFloat().coerceAtLeast(1f)
        cd is CooldownState.Done -> 1f
        temp != null -> ((temp - 20) / (ready - 20).coerceAtLeast(1)).toFloat().coerceIn(0.03f, 1f)
        else -> 0f
    }
    val accent = visible(stateColor(st, s))
    val gradient = st.level == TempLevel.WARM && cd !is CooldownState.Running && !s.theme.solid
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(size), contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize()) {
                val sw = size.toPx() * 0.045f
                val inset = sw / 2 + 2.dp.toPx()
                val arcSize = Size(this.size.width - inset * 2, this.size.height - inset * 2)
                val tl = Offset(inset, inset)
                drawArc(TR.Line, 0f, 360f, false, tl, arcSize, style = Stroke(sw))
                if (progress > 0f) {
                    val brush = if (gradient) Brush.sweepGradient(listOf(visible(Color(s.theme.cold)), visible(Color(s.theme.ready))))
                    else Brush.linearGradient(listOf(accent, accent))
                    drawArc(brush, -90f, 360f * progress, false, tl, arcSize, style = Stroke(sw, cap = StrokeCap.Round))
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    when {
                        cd is CooldownState.Running -> "${cd.remainingSec}"
                        temp != null -> "${temp.roundToInt()}°"
                        else -> "--"
                    },
                    fontSize = (size.value * 0.26f).sp, fontWeight = FontWeight.Light, color = TR.White,
                )
                Text(
                    when {
                        cd is CooldownState.Running -> Labels.cooling(s.lang)
                        cd is CooldownState.Done -> Labels.done(s.lang)
                        st.level == TempLevel.UNKNOWN -> "NO DATA"
                        else -> "${Labels.level(st.level, s.lang)} · ${st.source?.short ?: ""}"
                    },
                    fontSize = (size.value * 0.06f).coerceAtLeast(10f).sp, letterSpacing = 2.sp, color = accent,
                    fontWeight = FontWeight.Medium,
                )
            }
        }
    }
}

private data class Tile(val icon: Int, val label: String, val value: String, val unit: String, val tint: Color)

@Composable
private fun Tiles(st: LiveState, s: AppSettings, columns: Int, dense: Boolean, modifier: Modifier) {
    val sn = st.snapshot
    val th = s.theme
    fun lvl(t: Double?, c: Int, r: Int) = when (tempLevel(t, c, r)) {
        TempLevel.COLD -> visible(Color(th.cold))
        TempLevel.WARM -> visible(Color(th.warm))
        TempLevel.READY -> visible(Color(th.ready))
        TempLevel.UNKNOWN -> TR.Text3
    }
    val cd = st.cooldown
    val tiles = listOf(
        Tile(R.drawable.ic_m_oil, "OIL", sn.oilTemp?.roundToInt()?.toString() ?: "–", "°C", lvl(sn.oilTemp, s.oilColdBelow, s.oilReadyFrom)),
        Tile(R.drawable.ic_m_coolant, "WATER", sn.coolantTemp?.roundToInt()?.toString() ?: "–", "°C", lvl(sn.coolantTemp, s.coolColdBelow, s.coolReadyFrom)),
        Tile(R.drawable.ic_m_rpm, "RPM", sn.rpm?.toString() ?: "–", "", TR.Text2),
        Tile(R.drawable.ic_m_turbo, "TURBO",
            if (cd is CooldownState.Running) "${cd.remainingSec}" else "${(st.loadScore * 100).roundToInt()}",
            if (cd is CooldownState.Running) "s" else "%",
            if (cd is CooldownState.Running) visible(Color(th.cooldown)) else TR.Text2),
        Tile(R.drawable.ic_m_load, "LOAD", sn.load?.toString() ?: "–", "%", TR.Text2),
        Tile(R.drawable.ic_m_speed, "SPEED", sn.speed?.toString() ?: "–", "km/h", TR.Text2),
    )
    val gap = if (dense) 6.dp else 10.dp
    Column(modifier, verticalArrangement = Arrangement.spacedBy(gap)) {
        tiles.chunked(columns).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                row.forEach { t -> TileView(t, dense, Modifier.weight(1f)) }
                repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun TileView(t: Tile, dense: Boolean, modifier: Modifier) {
    Column(
        modifier.background(TR.Card, RoundedCornerShape(14.dp)).border(BorderStroke(1.dp, TR.Line), RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = if (dense) 6.dp else 10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(painterResource(t.icon), contentDescription = null, tint = t.tint, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text(t.label, fontSize = 10.sp, letterSpacing = 1.6.sp, color = TR.Text3, maxLines = 1)
        }
        Row {
            Text(t.value, fontSize = if (dense) 21.sp else 26.sp, fontWeight = FontWeight.Light, color = TR.White, maxLines = 1,
                modifier = Modifier.alignByBaseline())
            if (t.unit.isNotEmpty()) Text(" ${t.unit}", fontSize = 12.sp, color = TR.Text2, maxLines = 1, modifier = Modifier.alignByBaseline())
        }
    }
}
