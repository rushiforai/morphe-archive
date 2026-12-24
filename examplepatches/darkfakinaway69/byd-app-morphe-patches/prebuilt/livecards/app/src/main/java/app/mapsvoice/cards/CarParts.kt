package app.mapsvoice.cards

import android.os.Bundle
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import java.util.Locale
import kotlin.math.roundToInt

// The car card's parts (owner, 2026-12-20: what the Maps live card shows, BYD Destroyer Services shows too, from the same
// values and the same code). SHARED: BYD Destroyer Services has an exact copy (only the package line differs), checked
// by its release; change it here, then copy it there, as Destroyer05.kt, Openings.kt and Icons.kt. Each part takes the
// reply of BYD Destroyer Services' get_car_info as it is ([car]), and on a Destroyer 05 its look ([own]: "litres",
// "colour", "sunroof"); what the car doesn't report is left out.

/** Battery and fuel, side by side: the first part of the card. */
@Composable
internal fun Levels(car: Bundle, own: Bundle?) = Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
    Level(Icons.Bolt, "Battery", car.int("battery"), null, car.int("range_electric"), Modifier.weight(1f))
    // The percent only (owner, 2026-12-21: no litres beside it).
    Level(Icons.Fuel, "Fuel", car.int("fuel"), null, car.int("range_fuel"), Modifier.weight(1f))
}

@Composable
internal fun Level(icon: ImageVector, name: String, percent: Int?, litres: Pair<String, String>?, range: Int?, modifier: Modifier) {
    Tile(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, Modifier.size(22.dp), tint = levelColor(percent))
            Spacer(Modifier.width(6.dp))
            Title(name)
        }
        // The percent, as the car's gauge counts; beside it, small, the litres it stands for (owner, 2026-12-20).
        Largest(percent(percent), litres?.let { "${it.first} ${it.second}" })
        Bar(percent, 12.dp, Modifier.padding(vertical = 6.dp))
        Range(range)
    }
}

/**
 * The gear and the combined range as two tiles, like Battery and Fuel above them (owner, 2026-12-19); with BYD Destroyer
 * Services older than 1.4.10 (no gear), the combined range alone across the card as before.
 */
@Composable
internal fun GearAndRange(gear: String?, km: Int?) {
    if (gear == null) { km?.let { CombinedRange(it) }; return }
    Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Gear(gear, Modifier.weight(1f).fillMaxHeight())
        if (km != null) Tile(Modifier.weight(1f).fillMaxHeight()) {
            Title("Combined range")
            Largest(km.toString(), "km")
        } else Spacer(Modifier.weight(1f))
    }
}

/** P R N D, the current gear in a filled circle (another letter the car reports, such as S, added after them). */
@Composable
internal fun Gear(gear: String, modifier: Modifier) = Tile(modifier) {
    Title("Gear")
    val letters = listOf("P", "R", "N", "D").let { if (gear in it) it else it + gear }
    // Each letter gets an equal share of the tile, and its circle stays round: as wide as tall, at most 36 dp, smaller in
    // a narrow tile (owner's photo, 2026-12-20: four fixed 36 dp circles didn't fit, and D's was squeezed out of shape).
    Row(Modifier.fillMaxWidth().padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        for (g in letters) {
            val on = g == gear
            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                Box(
                    Modifier.widthIn(max = 36.dp).fillMaxWidth().aspectRatio(1f)
                        .then(if (on) Modifier.background(MaterialTheme.colorScheme.primary, CircleShape) else Modifier),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(g, style = MaterialTheme.typography.titleLarge, maxLines = 1, softWrap = false,
                        color = if (on) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
internal fun CombinedRange(km: Int) = Tile {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Title("Combined range", Modifier.weight(1f))
        Largest(km.toString(), "km")
    }
}

/** The numbers that matter most: battery, fuel and combined range. */
@Composable
internal fun Largest(value: String, unit: String?) = Row {
    Text(value, Modifier.alignByBaseline(), style = MaterialTheme.typography.displaySmall, maxLines = 1)
    if (unit != null) Text(
        unit, Modifier.alignByBaseline().padding(start = 6.dp), style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1,
    )
}

/** How full: a plain, thick bar. */
@Composable
internal fun Bar(percent: Int?, height: Dp, modifier: Modifier = Modifier) = LinearProgressIndicator(
    progress = animated(percent), modifier = modifier.fillMaxWidth().height(height), color = levelColor(percent),
    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest, drawStopIndicator = {},
)

@Composable
internal fun Range(km: Int?) = Text(
    km?.let { "$it km range" } ?: "Range not reported", style = MaterialTheme.typography.bodyLarge,
    color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis,
)

@Composable
internal fun FuelUse(car: Bundle) {
    val average = car.double("fuel_use_car")
    val last50 = car.double("fuel_use_car_50")
    val measured = car.double("fuel_use").takeIf { car.getString("fuel_use_state") == "ok" }
    val note = when (car.getString("fuel_use_state")) {
        "ok" -> null
        "too_early" -> "Measuring the real fuel use: too early to tell"
        "refuel_missing" -> "Enter the last refuel in BYD Destroyer Services"
        "no_data" -> "Measuring the real fuel use: no readings yet"
        else -> null   // off: only the car's own numbers
    }
    if (measured == null && average == null && last50 == null && note == null) return
    // Every number with its unit (owner's wish), each on its own line: together they are too long for one.
    Tile {
        if (measured != null) {
            Title(car.int("fuel_use_km")?.let { "Fuel use, measured over $it km" } ?: "Fuel use, measured")
            // The margin in km/L follows from the one in L/100 km: as many percent of the value.
            val margin = car.double("fuel_use_margin")?.let { "± ${one(100 * it / (measured * measured))} " }.orEmpty()
            if (measured < NO_FUEL) Line("No fuel used") else Big(one(100 / measured), "${margin}km/L")
            if (average != null) Note("Car's own average: ${kmPerLitre(average)}")
            if (last50 != null) Note("Car's last 50 km: ${kmPerLitre(last50)}")
        } else {
            Title(if (average == null && last50 == null) "Fuel use" else "Fuel use, by the car")
            if (average != null) Line("Average: ${kmPerLitre(average)}")
            if (last50 != null) Line("Last 50 km: ${kmPerLitre(last50)}")
        }
        if (note != null) Note(note)
    }
}

/** BYD Destroyer Services gives litres per 100 km; shown in km per litre (owner's wish). Below NO_FUEL it was driven on electricity. */
internal fun kmPerLitre(litresPer100: Double) = if (litresPer100 < NO_FUEL) "no fuel used" else "${one(100 / litresPer100)} km/L"
internal const val NO_FUEL = 0.1

@Composable
internal fun Distance(car: Bundle) {
    val total = car.int("distance") ?: return
    val electric = car.int("distance_electric")
    val hybrid = car.int("distance_hybrid")
    Tile {
        Title("Distance")
        Big(String.format(Locale.US, "%,d", total), "km")
        if (electric != null && hybrid != null) {
            Note(String.format(Locale.US, "%,d km electric · %,d km hybrid", electric, hybrid))
        }
    }
}

/** The doors are listed even when the car's drawing shows them open (owner, 2026-12-17). */
@Composable
internal fun Openings(car: Bundle) {
    val doors = car.list("doors")?.let(::doorsText)
    val windows = car.list("windows")?.let(::windowsText)
    if (doors == null && windows == null) return
    Tile {
        Title(if (doors == null) "Windows" else if (windows == null) "Doors" else "Doors and windows")
        if (doors != null) Line(doors)
        if (windows != null) Line(windows)
    }
}

internal const val KPA_PER_PSI = 6.894757f

@Composable
internal fun Tyres(car: Bundle, own: Bundle?, dark: Boolean, modifier: Modifier = Modifier) {
    val tyres = car.list("tyres") ?: return
    // The car reports kPa (Destroyer 05, 2026-12-16: 230-242). In the unit chosen in BYD Destroyer Services (API 8, owner
    // 2026-12-18): psi with two decimals, so a change of 1 kPa (about 0.15 psi) still shows, or kPa.
    val kpa = car.getString("pressure_unit") == "kpa"
    val label = if (kpa) "kPa" else "psi"
    fun psi(i: Int) = tyres.getOrNull(i)?.takeIf { it >= 0 }?.let { if (kpa) "$it" else String.format(Locale.US, "%.2f", it / KPA_PER_PSI) }
    // °C, only there when the car reports it (BYD Destroyer Services API 6). Below zero is a real value, so not list().
    val temps = car.getIntArray("tyre_temps")
    fun temp(i: Int) = temps?.getOrNull(i)?.takeIf { it != Int.MIN_VALUE }?.let { "$it°C" }
    Tile(modifier, ground = if (own == null) null else destroyer05Ground(dark)) {
        // Always as tall as the signs, so that the car doesn't move when one comes on (owner, 2026-12-20).
        Row(Modifier.height(24.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Title("Vehicle status", Modifier.weight(1f))
            val lights = car.list("lights")
            if (own != null && lights.rearFog()) FogSign(dark, Modifier.size(24.dp))
            // With the high beam on the low one usually is too: one sign, the one that matters.
            if (own != null && (lights.highBeam() || lights.lowBeam())) BeamSign(lights.highBeam(), dark, Modifier.size(24.dp))
        }
        val left = @Composable { m: Modifier -> TyrePair("Front left", psi(0), temp(0), "Rear left", psi(2), temp(2), label, Alignment.Start, m) }
        val right = @Composable { m: Modifier -> TyrePair("Front right", psi(1), temp(1), "Rear right", psi(3), temp(3), label, Alignment.End, m) }
        if (own == null) Row(Modifier.fillMaxWidth().height(if (temps == null) 120.dp else 190.dp)) {
            left(Modifier.weight(1f))
            right(Modifier.weight(1f))
        } else AroundCar(
            Modifier.fillMaxWidth().weight(1f).heightIn(min = if (temps == null) 170.dp else 200.dp),   // low, so that another section fits below (owner)
            left = { left(Modifier) }, right = { right(Modifier) },
        ) {
            Destroyer05Drawing(own.getString("colour"), own.getBoolean("sunroof"), dark, car.list("lights"), car.list("doors"), Modifier.fillMaxSize(), wheelColor = MaterialTheme.colorScheme.primary)
        }
    }
}

/**
 * The tyres on a small card (owner, 2026-12-21: Car info at two thirds of the height, two cards at a time): the car
 * across the card, its front to the right, each tyre's numbers at its corner. No doors opening and no lights on the car;
 * the lights' signs stay in the title row.
 */
@Composable
internal fun TyresSmall(car: Bundle, own: Bundle, dark: Boolean, modifier: Modifier = Modifier) {
    val tyres = car.list("tyres") ?: return
    val kpa = car.getString("pressure_unit") == "kpa"
    val label = if (kpa) "kPa" else "psi"
    fun psi(i: Int) = tyres.getOrNull(i)?.takeIf { it >= 0 }?.let { if (kpa) "$it" else String.format(Locale.US, "%.2f", it / KPA_PER_PSI) }
    val temps = car.getIntArray("tyre_temps")
    fun temp(i: Int) = temps?.getOrNull(i)?.takeIf { it != Int.MIN_VALUE }?.let { "$it°C" }
    // No title row, to fit at two thirds on the car's screen: the light signs sit above the car instead.
    Tile(modifier, ground = destroyer05GroundHorizontal(dark)) {
        val lights = car.list("lights")
        // Front to the right, so the car's left side (the driver's, left-hand drive) is on top.
        val corner = @Composable { name: String, i: Int, side: Alignment.Horizontal ->
            SmallTyre(name, psi(i), temp(i), label, side)
        }
        AcrossCar(
            Modifier.fillMaxWidth(),
            left = { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) { corner("Rear left", 2, Alignment.Start); corner("Rear right", 3, Alignment.Start) } },
            right = { Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                corner("Front left", 0, Alignment.End); corner("Front right", 1, Alignment.End) } },
        ) {
            Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
                // Two fixed places, fog lamp then beams (as on the full card): a sign coming on never moves the other.
                Row(Modifier.height(20.dp), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(20.dp)) { if (lights.rearFog()) FogSign(dark, Modifier.size(20.dp)) }
                    Box(Modifier.size(20.dp)) { if (lights.highBeam() || lights.lowBeam()) BeamSign(lights.highBeam(), dark, Modifier.size(20.dp)) }
                }
                // The drawing stands upright; turned a quarter clockwise its front points right. As large as fits.
                Layout({ Destroyer05Drawing(own.getString("colour"), own.getBoolean("sunroof"), dark, null, null, Modifier.fillMaxSize(), wheelColor = MaterialTheme.colorScheme.primary) },
                    Modifier.fillMaxWidth().weight(1f)) { m, c ->
                    val h = minOf(c.maxHeight, (c.maxWidth * DESTROYER_05_ASPECT).roundToInt())
                    val w = (h / DESTROYER_05_ASPECT).roundToInt().coerceAtMost(c.maxWidth)
                    val upright = m.first().measure(Constraints.fixed(h, w))
                    layout(c.maxWidth, c.maxHeight) {
                        // Placed upright around the middle, then turned about its own middle.
                        upright.placeWithLayer((c.maxWidth - h) / 2, (c.maxHeight - w) / 2) { rotationZ = 90f }
                    }
                }
            }
        }
    }
}

@Composable
private fun SmallTyre(name: String, psi: String?, temp: String?, unit: String, side: Alignment.Horizontal) =
    Column(horizontalAlignment = side) {
        Text(name, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        Row {
            Text(psi ?: "–", Modifier.alignByBaseline(), style = MaterialTheme.typography.titleMedium, maxLines = 1)
            Text(" $unit" + (temp?.let { " · $it" } ?: ""), Modifier.alignByBaseline(), style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, softWrap = false)
        }
    }

/** The texts at the sides and, between them, the room for the car lying across, as tall as the texts. */
@Composable
internal fun AcrossCar(modifier: Modifier, left: @Composable () -> Unit, right: @Composable () -> Unit, car: @Composable () -> Unit) =
    Layout(contents = listOf(left, right, car), modifier) { (lefts, rights, cars), constraints ->
        val width = constraints.maxWidth
        val l = lefts.first().measure(Constraints(maxWidth = width / 2))
        val r = rights.first().measure(Constraints(maxWidth = width / 2))
        val gap = 8.dp.roundToPx()
        val height = maxOf(l.height, r.height)
        val room = (width - l.width - r.width - 2 * gap).coerceAtLeast(0)
        val c = cars.first().measure(Constraints.fixed(room, height))
        layout(width, height) {
            l.place(0, (height - l.height) / 2)
            r.place(width - r.width, (height - r.height) / 2)
            c.place(l.width + gap, 0)
        }
    }

/**
 * The tyres' texts at the sides and the car's drawing in the middle, as large as it can be without reaching them: its width
 * includes its open doors, so they never touch a text, whatever the card's height, the font or the numbers.
 */
@Composable
internal fun AroundCar(modifier: Modifier, left: @Composable () -> Unit, right: @Composable () -> Unit, car: @Composable () -> Unit) =
    Layout(contents = listOf(left, right, car), modifier) { (lefts, rights, cars), constraints ->
        val width = constraints.maxWidth
        val height = if (constraints.hasBoundedHeight) constraints.maxHeight else constraints.minHeight
        val text = maxOf(lefts.first().maxIntrinsicWidth(height), rights.first().maxIntrinsicWidth(height)).coerceAtMost(width / 2)
        val carWidth = minOf((height * DESTROYER_05_ASPECT).roundToInt(), width - 2 * (text + 4.dp.roundToPx())).coerceAtLeast(0)
        // The texts beside the wheels, also when the drawing is less tall than its place.
        val carHeight = (carWidth / DESTROYER_05_ASPECT).roundToInt().coerceAtMost(height)
        val sides = Constraints.fixed(text, carHeight)
        val l = lefts.first().measure(sides)
        val r = rights.first().measure(sides)
        val c = cars.first().measure(Constraints.fixed(carWidth, carHeight))
        layout(width, height) {
            val y = (height - carHeight) / 2
            l.place(0, y)
            c.place((width - carWidth) / 2, y)
            r.place(width - text, y)
        }
    }

/** One side's tyres, each beside its wheel in the Destroyer 05's drawing. */
@Composable
internal fun TyrePair(
    front: String, frontPsi: String?, frontTemp: String?, rear: String, rearPsi: String?, rearTemp: String?, unit: String,
    side: Alignment.Horizontal, modifier: Modifier,
) {
    // Two boxes with the axles in their middles, as tall as fits. A weight of 0 crashes Compose (1.1.9-dev.1), so no empty spacers.
    val top = (1 - 2 * (REAR_AXLE - FRONT_AXLE)).coerceAtLeast(0f)
    val split = 2 * FRONT_AXLE - top
    val rest = 1 - (2 * REAR_AXLE - split)
    Column(modifier.fillMaxHeight()) {
        if (top > 0.001f) Spacer(Modifier.weight(top))
        Tyre(front, frontPsi, frontTemp, unit, side, Modifier.weight(split - top))
        Tyre(rear, rearPsi, rearTemp, unit, side, Modifier.weight(2 * (REAR_AXLE - split)))
        if (rest > 0.001f) Spacer(Modifier.weight(rest))
    }
}

@Composable
internal fun Tyre(name: String, psi: String?, temp: String?, unit: String, side: Alignment.Horizontal, modifier: Modifier) =
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.Center, horizontalAlignment = side) {
        Note(name)
        Big(psi ?: "–", unit, MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), 4.dp)      // fits beside the drawing on one line
        if (temp != null) Line(temp)
    }

// Parts.

@Composable
internal fun Tile(
    modifier: Modifier = Modifier,
    ground: Brush? = null,      // instead of the tiles' colour
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainerHigh) {
        val filled = if (ground == null) Modifier else Modifier.background(ground)
        Column(filled.padding(horizontal = 16.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) { content() }
    }
}

@Composable
internal fun Title(text: String, modifier: Modifier = Modifier) =
    Text(text, modifier, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)

@Composable
internal fun Big(value: String, unit: String, style: TextStyle = MaterialTheme.typography.headlineSmall, gap: Dp = 6.dp) = Row {
    Text(value, Modifier.alignByBaseline(), style = style, maxLines = 1)
    Spacer(Modifier.width(gap))
    Text(unit, Modifier.alignByBaseline(), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1, softWrap = false, overflow = TextOverflow.Visible)      // a hair too wide: past its box, not cut off
}

@Composable
internal fun Line(text: String, modifier: Modifier = Modifier) = Text(text, modifier, style = MaterialTheme.typography.bodyLarge)

@Composable
internal fun Note(text: String) =
    Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

@Composable
internal fun levelColor(percent: Int?) =
    if (percent != null && percent <= 15) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun animated(percent: Int?): () -> Float {
    val v by animateFloatAsState((percent ?: 0) / 100f, MaterialTheme.motionScheme.slowEffectsSpec(), label = "level")
    return { v }
}

/** The fuel in litres and the tank's size, beside the percent: on a Destroyer 05, unless its settings turn it off. */
internal fun Bundle.litres(own: Bundle?) = if (own?.getBoolean("litres") == true) int("fuel")?.let(::destroyer05Litres) else null

/** Electric and fuel range together, as a hybrid uses both. Only with both reported: one alone isn't the total. */
internal fun Bundle.combinedRange(): Int? = int("range_electric")?.let { e -> int("range_fuel")?.let { e + it } }

internal fun percent(v: Int?) = v?.let { "$it%" } ?: "–"
internal fun one(v: Double) = String.format(Locale.US, "%.1f", v)
internal fun Bundle.int(key: String): Int? = if (containsKey(key)) getInt(key) else null
internal fun Bundle.double(key: String): Double? = if (containsKey(key)) getDouble(key) else null

/** An int array with at least one reported value (-1 = not reported), or null. */
internal fun Bundle.list(key: String): List<Int>? = getIntArray(key)?.toList()?.takeIf { l -> l.any { it >= 0 } }
