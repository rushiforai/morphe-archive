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
            val size = values.getString("size") ?: "full"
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
            targetState = size == "full",
            transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(120)) },
            label = "header",
        ) { showHeader ->
            if (showHeader) Header(icon) else Spacer(Modifier.height((14.dp - TILES_TOP).coerceAtLeast(0.dp)))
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
    Column(modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        for (row in 0..1) Row(Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for (col in 0..1) {
                val i = row * 2 + col
                Surface(Modifier.weight(1f).fillMaxHeight(), shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh) {
                    Column(Modifier.padding(horizontal = 14.dp, vertical = 6.dp), verticalArrangement = Arrangement.Center) {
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
    Row(Modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, top = 4.dp, bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        if (gear != null) {
            val letters = listOf("P", "R", "N", "D").let { if (gear in it) it else it + gear }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                for (g in letters) {
                    val on = g == gear
                    Box(Modifier.size(32.dp).then(if (on) Modifier.background(MaterialTheme.colorScheme.primary, CircleShape) else Modifier),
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

/** Between the top row and the tiles, at every size. */
private val TILES_TOP = 8.dp

/** BYD Destroyer Services' icon (the extension's "app_icon"), null without it. */
@Suppress("DEPRECATION")
private fun Bundle.appIcon(): ImageBitmap? = (get("app_icon") as? Bitmap)?.asImageBitmap()

/** The top row, as on the music card: the app's icon only (the pill and dots are the card's, drawn over it). */
// In the music card's place: its 32 dp icon 24 dp from the left and the top.
@Composable
private fun Header(icon: ImageBitmap?) {
    Row(Modifier.fillMaxWidth().padding(start = 24.dp, top = 24.dp, end = 24.dp), verticalAlignment = Alignment.Top) {
        val at = Modifier.size(32.dp)
        if (icon != null) Image(icon, "Car info", at.clip(RoundedCornerShape(8.dp)))
        else Box(at.background(MaterialTheme.colorScheme.primary, RoundedCornerShape(8.dp)), contentAlignment = Alignment.Center) {
            Icon(Icons.Car, "Car info", Modifier.size(20.dp), tint = MaterialTheme.colorScheme.onPrimary)
        }
    }
}

// No data: why, and what to do.

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun Message(status: String, third: Boolean, icon: ImageBitmap?, action: (String) -> Unit) {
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
        if (!third) Header(icon)
        Row(Modifier.weight(1f).padding(start = 24.dp, end = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            if (status == "loading") {
                LoadingIndicator()
                Spacer(Modifier.width(12.dp))
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(text, style = if (third) MaterialTheme.typography.bodyLarge else MaterialTheme.typography.titleMedium)
                if (button != null && !third) Button({ action(act) }) { Text(button) }
            }
            if (third && button != null) Button({ action(act) }) { Text(button) }
        }
    }
}
