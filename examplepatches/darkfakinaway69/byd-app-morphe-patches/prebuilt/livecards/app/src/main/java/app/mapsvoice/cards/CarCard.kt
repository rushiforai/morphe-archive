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
                "two_thirds" -> if (own != null) TyresHorizontal(car, own, dark, Modifier.fillMaxSize()) else TyreTiles(car, Modifier.fillMaxSize())
                else -> FullCarContent(car, own, dark, Modifier.fillMaxSize())
            }
        }
        GearAndRangeRow(car.getString("gear"), car.getString("drive_mode"), car.combinedRange(), dark)
    }

/** The 3/3 middle area: Vehicle status (tyres, doors, lights) and Fuel use together, all fitting without scrolling. */
@Composable
private fun FullCarContent(car: Bundle, own: Bundle?, dark: Boolean, modifier: Modifier) {
    val hasFuelUse = car.double("fuel_use_car") != null || car.double("fuel_use_car_50") != null ||
        car.double("fuel_use").takeIf { car.getString("fuel_use_state") == "ok" } != null ||
        car.getString("fuel_use_state") in setOf("too_early", "refuel_missing", "no_data")
    if (!hasFuelUse) {
        Tyres(car, own, dark, modifier)
        return
    }
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Tyres(car, own, dark, Modifier.fillMaxWidth().weight(1f))
        FuelUseTile(car)
    }
}

/** Fuel use card for the 3/3 live card: Last 50 km first, then Average, with larger readable numbers. */
@Composable
private fun FuelUseTile(car: Bundle) {
    val last50 = car.double("fuel_use_car_50")
    val average = car.double("fuel_use_car")
    val measured = car.double("fuel_use").takeIf { car.getString("fuel_use_state") == "ok" }
    val state = car.getString("fuel_use_state")
    val note = when (state) {
        "too_early" -> "Measuring real fuel use — too early to tell"
        "refuel_missing" -> "Enter your last refuel in BYD Destroyer Services"
        "no_data" -> "Measuring real fuel use — no readings yet"
        else -> null
    }
    Surface(Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainerHigh) {
        Column(Modifier.padding(horizontal = 14.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Fuel, null, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(6.dp))
                Title("Fuel use", Modifier.weight(1f))
                if (measured != null) {
                    val label = if (measured < NO_FUEL) "Measured: EV" else "Measured: ${one(100 / measured)} km/L"
                    Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                }
            }
            if (last50 != null || average != null) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (last50 != null) FuelStat("Last 50 km", last50, Modifier.weight(1f))
                    if (average != null) FuelStat("Average", average, Modifier.weight(1f))
                }
            } else if (measured != null) {
                FuelStat("Measured", measured, Modifier)
            }
            if (note != null) {
                Text(note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun FuelStat(label: String, litresPer100: Double, modifier: Modifier) =
    Column(modifier) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        if (litresPer100 < NO_FUEL) {
            Text("EV only", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), maxLines = 1)
        } else {
            Row {
                Text(one(100 / litresPer100), Modifier.alignByBaseline(), style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), maxLines = 1)
                Text(" km/L", Modifier.alignByBaseline(), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            }
        }
    }

/**
 * The four tyres around the car drawn horizontally (two thirds, Destroyer 05): front points right so the driver's
 * (left) side is on top. All live animations (doors, hood, trunk, headlights, tail lights, turn signals, rear fog)
 * work in the rotated drawing without overlapping the corner readouts.
 */
@Composable
private fun TyresHorizontal(car: Bundle, own: Bundle, dark: Boolean, modifier: Modifier) {
    val tyres = car.list("tyres")
    val kpa = car.getString("pressure_unit") == "kpa"
    fun psi(i: Int) = tyres?.getOrNull(i)?.takeIf { it >= 0 }
        ?.let { if (kpa) "$it kPa" else String.format(Locale.US, "%.1f psi", it / KPA_PER_PSI) } ?: "–"
    val temps = car.getIntArray("tyre_temps")
    fun temp(i: Int) = temps?.getOrNull(i)?.takeIf { it != Int.MIN_VALUE }?.let { " · $it°" } ?: ""
    val lights = car.list("lights")
    Surface(modifier, shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainerHigh) {
        Column(Modifier.fillMaxSize().background(destroyer05GroundHorizontal(dark)).padding(horizontal = 14.dp, vertical = 10.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                CornerTyre("Rear left", psi(2) + temp(2), Alignment.Start)
                Row(Modifier.weight(1f).padding(top = 2.dp), horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(20.dp)) { if (lights.rearFog()) FogSign(dark, Modifier.size(20.dp)) }
                    Box(Modifier.size(20.dp)) { if (lights.highBeam() || lights.lowBeam()) BeamSign(lights.highBeam(), dark, Modifier.size(20.dp)) }
                }
                CornerTyre("Front left", psi(0) + temp(0), Alignment.End)
            }
            Layout(
                { Destroyer05Drawing(own.getString("colour"), own.getBoolean("sunroof"), dark, lights, car.list("doors"), Modifier.fillMaxSize(), wheelColor = MaterialTheme.colorScheme.primary) },
                Modifier.fillMaxWidth().weight(1f).padding(vertical = 2.dp),
            ) { m, c ->
                val carHeight = minOf(c.maxHeight, (c.maxWidth * DESTROYER_05_ASPECT).roundToInt())
                val carWidth = (carHeight / DESTROYER_05_ASPECT).roundToInt().coerceAtMost(c.maxWidth)
                val upright = m.first().measure(Constraints.fixed(carHeight, carWidth))
                layout(c.maxWidth, c.maxHeight) {
                    upright.placeWithLayer((c.maxWidth - carHeight) / 2, (c.maxHeight - carWidth) / 2) { rotationZ = 90f }
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                CornerTyre("Rear right", psi(3) + temp(3), Alignment.Start)
                CornerTyre("Front right", psi(1) + temp(1), Alignment.End)
            }
        }
    }
}

@Composable
private fun CornerTyre(name: String, value: String, side: Alignment.Horizontal) =
    Column(horizontalAlignment = side) {
        Text(name, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        Text(value, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), maxLines = 1)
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

/** The bottom row at every size: P R N D, EV / HEV mode pill in the middle, and the combined range. */
@Composable
private fun GearAndRangeRow(gear: String?, driveMode: String?, range: Int?, dark: Boolean) =
    Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        if (gear != null) {
            val letters = listOf("P", "R", "N", "D").let { if (gear in it) it else it + gear }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                for (g in letters) {
                    val on = g == gear
                    Box(Modifier.size(30.dp).then(if (on) Modifier.background(MaterialTheme.colorScheme.primary, CircleShape) else Modifier),
                        contentAlignment = Alignment.Center) {
                        Text(g, style = MaterialTheme.typography.titleSmall.copy(fontWeight = if (on) FontWeight.Bold else FontWeight.Medium), maxLines = 1,
                            color = if (on) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
        Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
            DriveModePill(driveMode, dark)
        }
        if (range != null) Row {
            Text("Range ", Modifier.alignByBaseline(), style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            Text("$range", Modifier.alignByBaseline(), style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), maxLines = 1)
            Text(" km", Modifier.alignByBaseline(), style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        }
    }

/** Compact EV / HEV mode pill centered between the gear selector and combined range. */
@Composable
private fun DriveModePill(mode: String?, dark: Boolean) {
    val label = when (mode) {
        "ev", "force_ev" -> "EV"
        "hev" -> "HEV"
        "fuel" -> "FUEL"
        "keep" -> "SAVE"
        else -> return
    }
    val isEv = mode == "ev" || mode == "force_ev"
    val bg = when {
        isEv && dark -> androidx.compose.ui.graphics.Color(0xFF173B26)
        isEv -> androidx.compose.ui.graphics.Color(0xFFD8F3E1)
        else -> MaterialTheme.colorScheme.primaryContainer
    }
    val fg = when {
        isEv && dark -> androidx.compose.ui.graphics.Color(0xFF5EE896)
        isEv -> androidx.compose.ui.graphics.Color(0xFF0E6E35)
        else -> MaterialTheme.colorScheme.onPrimaryContainer
    }
    Row(
        Modifier.background(bg, CircleShape).padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        if (isEv) Icon(Icons.Bolt, null, Modifier.size(13.dp), tint = fg)
        Text(label, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = fg, maxLines = 1)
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
