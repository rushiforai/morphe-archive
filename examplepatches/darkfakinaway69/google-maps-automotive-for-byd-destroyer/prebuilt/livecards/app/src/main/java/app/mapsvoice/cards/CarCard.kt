package app.mapsvoice.cards

import android.os.Bundle
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import java.util.Locale
import kotlin.math.roundToInt

// "Car info": battery, fuel, fuel use, distance, doors, windows and tyres, read only.
// [values] comes from the extension's CarInfoCard: "status" (loading, ok, missing, old, off, not_allowed, unavailable,
// error), "dark", "compact" (the small card), with ok "car": the reply of BYD Destroyer Services' get_car_info as it is
// (its keys are in that app's CarApi; what the car doesn't report is left out), and only on a BYD Destroyer 05
// "destroyer05", its settings: "order" (of the parts) and "hidden" (the parts turned off, see PARTS), "litres" (the fuel), and "colour" and
// "sunroof" (of its drawing, see Destroyer05). Another car shows every part, without them. "can_split": the music card can
// show too, above or below this one (its button "split"; owner, 2026-12-20: two cards at a time).


@Composable
internal fun CarCard(values: Bundle, fonts: Fonts, action: (String) -> Unit) {
    val status = values.getString("status") ?: "loading"
    val car = values.getBundle("car") ?: Bundle.EMPTY
    val own = values.getBundle("destroyer05")
    CardTheme(values.getBoolean("dark", true), fonts, car.getString("theme")) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surfaceContainer) {
            // Its size (owner, 2026-12-21): a third, two thirds or the full height, as every card has.
            val size = values.getString("size") ?: if (values.getBoolean("compact")) "third" else "full"
            AnimatedContent(
                targetState = status,
                transitionSpec = {
                    (fadeIn(tween(240)) + scaleIn(initialScale = 0.96f, animationSpec = tween(260))) togetherWith
                        (fadeOut(tween(160)) + scaleOut(targetScale = 0.97f, animationSpec = tween(160)))
                },
                label = "status",
            ) { shown ->
                if (shown != "ok") Message(shown, size == "third", values.appIcon(), action)
                else OneLayout(car, own, values.getBoolean("dark", true), values.appIcon(), size)
            }
        }
    }
}

// The new look (owner, 2026-12-21, from the mockup he chose): ONE layout at every size, only the middle changes. Top:
// the app's icon (the pill and the page dots are the card's own, drawn over it by the extension; no buttons). Then the
// battery and the fuel, side by side. The middle: nothing at a third, the four tyres as tiles at two thirds, the tyres
// around the car's drawing at the full height. At the bottom, always in the same place: the gear and the range.

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun OneLayout(car: Bundle, own: Bundle?, dark: Boolean, icon: ImageBitmap?, size: String) =
    Column(Modifier.fillMaxSize()) {
        // Keep header, Battery/Fuel, and Gear/Range mounted so they glide smoothly instead of vanishing on resize.
        AnimatedContent(
            targetState = size != "third",
            transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(120)) },
            label = "header",
        ) { showHeader ->
            if (showHeader) Header(icon, car.getString("theme"), dark) else Spacer(Modifier.height((14.dp - TILES_TOP).coerceAtLeast(0.dp)))
        }
        val sides = Modifier.padding(horizontal = 14.dp)
        Row(sides.padding(top = TILES_TOP), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Level(Icons.Bolt, "Battery", car.int("battery"), null, car.int("range_electric"), Modifier.weight(1f))
            Level(Icons.Fuel, "Fuel", car.int("fuel"), null, car.int("range_fuel"), Modifier.weight(1f))
        }
        AnimatedContent(
            targetState = size,
            modifier = sides.padding(top = if (size == "third") 0.dp else 8.dp).fillMaxWidth().weight(1f),
            transitionSpec = {
                ((fadeIn(tween(240, delayMillis = 50)) + scaleIn(initialScale = 0.94f, animationSpec = tween(260))) togetherWith
                    (fadeOut(tween(140)) + scaleOut(targetScale = 0.96f, animationSpec = tween(140))))
                    .using(SizeTransform(clip = false))
            },
            label = "middle",
        ) { shownSize ->
            when (shownSize) {
                "third" -> Spacer(Modifier.fillMaxSize())
                "two_thirds" -> TyreTiles(car, Modifier.fillMaxSize())
                else -> Tyres(car, own, dark, Modifier.fillMaxSize())
            }
        }
        GearAndRangeRow(car.getString("gear"), car.combinedRange())
    }

/** The four tyres as tiles, two by two (two thirds): pressure and temperature, each where its wheel is. */
@Composable
private fun TyreTiles(car: Bundle, modifier: Modifier) {
    val tyres = car.list("tyres")
    val kpa = car.getString("pressure_unit") == "kpa"
    fun psi(i: Int) = tyres?.getOrNull(i)?.takeIf { it >= 0 }
        ?.let { if (kpa) "$it kPa" else String.format(Locale.US, "%.1f psi", it / KPA_PER_PSI) } ?: "–"
    val temps = car.getIntArray("tyre_temps")
    fun temp(i: Int) = temps?.getOrNull(i)?.takeIf { it != Int.MIN_VALUE }?.let { " · $it°" } ?: ""
    val names = listOf("Front left", "Front right", "Rear left", "Rear right")
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        for (row in 0..1) Row(Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for (col in 0..1) {
                val i = row * 2 + col
                Surface(Modifier.weight(1f).fillMaxHeight(), shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh) {
                    Column(Modifier.padding(horizontal = 14.dp, vertical = 8.dp), verticalArrangement = Arrangement.Center) {
                        Title(names[i])
                        Text(psi(i) + temp(i), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), maxLines = 1)
                    }
                }
            }
        }
    }
}

/** The bottom row at every size: P R N D with the current gear filled, and the combined range. */
@Composable
private fun GearAndRangeRow(gear: String?, range: Int?) =
    Row(Modifier.fillMaxWidth().height(BOTTOM_ROW).padding(horizontal = 24.dp), verticalAlignment = Alignment.CenterVertically) {
        if (gear != null) {
            val letters = listOf("P", "R", "N", "D").let { if (gear in it) it else it + gear }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                for (g in letters) {
                    val on = g == gear
                    Box(Modifier.size(34.dp).then(if (on) Modifier.background(MaterialTheme.colorScheme.primary, CircleShape) else Modifier),
                        contentAlignment = Alignment.Center) {
                        Text(g, style = MaterialTheme.typography.titleMedium.copy(fontWeight = if (on) FontWeight.Bold else FontWeight.Medium), maxLines = 1,
                            color = if (on) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
        Spacer(Modifier.weight(1f))
        if (range != null) Row {
            Text("Range ", Modifier.alignByBaseline(), style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            Text("$range", Modifier.alignByBaseline(), style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), maxLines = 1)
            Text(" km", Modifier.alignByBaseline(), style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        }
    }

private val BOTTOM_ROW = 52.dp

/** Between the top row and the tiles, at every size. */
private val TILES_TOP = 12.dp

/** BYD Destroyer Services' icon (the extension's "app_icon"), null without it. */
@Suppress("DEPRECATION")
private fun Bundle.appIcon(): ImageBitmap? = (get("app_icon") as? Bitmap)?.asImageBitmap()

/** The top row, as on the music card: the app's icon only (the pill and dots are the card's, drawn over it). */
// In the music card's place: its 32 dp icon 24 dp from the left and the top.
@Composable
private fun Header(icon: ImageBitmap?, themeId: String? = null, dark: Boolean = false) {
    Row(Modifier.fillMaxWidth().padding(start = 24.dp, top = 24.dp, end = 24.dp), verticalAlignment = Alignment.Top) {
        val at = Modifier.size(32.dp)
        if (themeId != null) {
            // Dynamic Destroyer 05 steering wheel tinted with the active colorway's Logo gradient (like Assistant's in-app logo).
            val colors = logoGradient(themeId, dark)
            val badgeBg = if (dark) androidx.compose.ui.graphics.Color(0xFF0E0D15) else androidx.compose.ui.graphics.Color.White
            Box(at.background(badgeBg, CircleShape), contentAlignment = Alignment.Center) {
                androidx.compose.foundation.Canvas(Modifier.fillMaxSize()) {
                    val s = size.minDimension / 108f
                    val brush = Brush.linearGradient(
                        colors = colors,
                        start = androidx.compose.ui.geometry.Offset(30f * s, 76f * s),
                        end = androidx.compose.ui.geometry.Offset(78f * s, 32f * s),
                    )
                    val rim = androidx.compose.ui.graphics.vector.PathParser()
                        .parsePathString("M36.64,54.50 C36.64,44.82 44.39,38.06 54.00,38.06 C63.61,38.06 71.36,44.82 71.36,54.50 C71.36,62.90 66.61,70.94 60.76,70.94 L47.24,70.94 C41.39,70.94 36.64,62.90 36.64,54.50 Z")
                        .toPath()
                    val spokeB = androidx.compose.ui.graphics.vector.PathParser()
                        .parsePathString("M47.31,57.61 L51.19,69.92 L56.81,69.92 L60.69,57.61")
                        .toPath()
                    val spokeLR = androidx.compose.ui.graphics.vector.PathParser()
                        .parsePathString("M37.38,52.8 L47.24,51.6 L47.24,58.2 L37.38,57.2 Z M70.62,52.8 L60.76,51.6 L60.76,58.2 L70.62,57.2 Z")
                        .toPath()
                    val hub = androidx.compose.ui.graphics.vector.PathParser()
                        .parsePathString("M48.2,49.4 Q54.00,48.3 59.8,49.4 Q62.3,49.9 62.3,53.0 L60.8,60.8 Q60.3,63.0 58.2,63.0 L49.8,63.0 Q47.7,63.0 47.2,60.8 L45.7,53.0 Q45.7,49.9 48.2,49.4 Z")
                        .toPath()
                    val k = 1.65f * s
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val m = androidx.compose.ui.graphics.Matrix().apply {
                        translate(cx, cy); scale(k, k); translate(-54f, -54.5f)
                    }
                    rim.transform(m); spokeB.transform(m); spokeLR.transform(m); hub.transform(m)
                    drawPath(rim, brush, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 4.4f * k, cap = androidx.compose.ui.graphics.StrokeCap.Butt, join = androidx.compose.ui.graphics.StrokeJoin.Round))
                    drawPath(spokeB, brush, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3.2f * k, cap = androidx.compose.ui.graphics.StrokeCap.Round, join = androidx.compose.ui.graphics.StrokeJoin.Round))
                    drawPath(spokeLR, brush)
                    drawPath(hub, brush)
                }
            }
        } else if (icon != null) Image(icon, "Car info", at.clip(RoundedCornerShape(8.dp)))
        else Box(at.background(MaterialTheme.colorScheme.primary, RoundedCornerShape(8.dp)), contentAlignment = Alignment.Center) {
            Icon(Icons.Car, "Car info", Modifier.size(20.dp), tint = MaterialTheme.colorScheme.onPrimary)
        }
    }
}

// No data: why, and what to do.

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun Message(status: String, compact: Boolean, icon: ImageBitmap?, action: (String) -> Unit) {
    val (text, button, act) = when (status) {
        "loading" -> Triple("Reading the car", null, "")
        "missing" -> Triple("Install BYD Destroyer Services to see your car's information", null, "")
        "old" -> Triple("Update BYD Destroyer Services to see your car's information", "Open", "open")
        "off" -> Triple("App access is switched off in BYD Destroyer Services", "Open", "open")
        "not_allowed" -> Triple("Allow Maps in BYD Destroyer Services once", "Allow", "allow")
        "unavailable" -> Triple("The car doesn't report its information right now", null, "")
        else -> Triple("Could not read the car's information", "Open", "open")
    }
    Column(Modifier.fillMaxSize().padding(bottom = 10.dp)) {
        if (!compact) Header(icon)
        Row(Modifier.weight(1f).padding(start = 24.dp, end = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            if (status == "loading") {
                LoadingIndicator()
                Spacer(Modifier.width(12.dp))
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(text, style = if (compact) MaterialTheme.typography.bodyLarge else MaterialTheme.typography.titleMedium)
                if (button != null && !compact) Button({ action(act) }) { Text(button) }
            }
            if (compact && button != null) Button({ action(act) }) { Text(button) }
        }
    }
}
