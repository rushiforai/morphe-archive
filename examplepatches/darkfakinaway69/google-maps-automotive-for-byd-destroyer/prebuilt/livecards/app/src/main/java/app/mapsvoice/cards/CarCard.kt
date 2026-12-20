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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import java.util.Locale
import kotlin.math.roundToInt

// "Car info": battery, fuel, fuel use, distance, doors, windows and tyres, read only.
// [values] comes from the extension's CarInfoCard: "status" (loading, ok, missing, old, off, not_allowed, unavailable,
// error), "dark", "compact" (the small card), with ok "car": the reply of BYD Destroyer Services' get_car_info as it is
// (its keys are in that app's CarApi; what the car doesn't report is left out), and only on a BYD Destroyer 05
// "destroyer05", its settings: "order" (of the parts) and "hidden" (the parts turned off, see PARTS), "litres" (the fuel), and "colour" and
// "sunroof" (of its drawing, see Destroyer05). Another car shows every part, without them.

/** What can be turned off. The ids are the extension's (Destroyer05.PARTS). */
private val PARTS = listOf("levels", "range", "tyres", "fuel_use", "distance", "openings")
private const val ALL_OFF = "Everything is turned off in BYD Settings, Live cards, Car info"

@Composable
internal fun CarCard(values: Bundle, fonts: Fonts, action: (String) -> Unit) {
    val status = values.getString("status") ?: "loading"
    val car = values.getBundle("car") ?: Bundle.EMPTY
    val own = values.getBundle("destroyer05")
    val hidden = own?.getStringArray("hidden").orEmpty().toSet()
    CardTheme(values.getBoolean("dark", true), fonts) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surfaceContainer) {
            AnimatedContent(
                targetState = values.getBoolean("compact") to status,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "card",
            ) { (compact, shown) ->
                when {
                    shown != "ok" -> Message(shown, compact, action)
                    compact -> Small(car, own, hidden, action)
                    else -> Large(car, own, values.getBoolean("dark", true), hidden, action)
                }
            }
        }
    }
}

// The small card: the combined range, then battery and fuel side by side.

@Composable
private fun Small(car: Bundle, own: Bundle?, hidden: Set<String>, action: (String) -> Unit) {
    val range = if ("range" in hidden) null else car.combinedRange()
    Column(Modifier.fillMaxSize().padding(start = 20.dp, top = 8.dp, end = 4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Row(Modifier.weight(1f)) {
                if (range != null) Big(range.toString(), "km combined range", MaterialTheme.typography.headlineMedium) else Title("Car info")
            }
            IconButton({ action("close") }) { Icon(Icons.Close, "Close the card") }
        }
        if ("levels" in hidden) {
            if (range == null) Note("Battery, fuel and range are turned off in the settings")
        } else Row(Modifier.padding(top = 4.dp, end = 16.dp), horizontalArrangement = Arrangement.spacedBy(20.dp)) {
            SmallLevel(Icons.Bolt, "Battery", car.int("battery"), null, car.int("range_electric"), Modifier.weight(1f))
            SmallLevel(Icons.Fuel, "Fuel", car.int("fuel"), car.litres(own), car.int("range_fuel"), Modifier.weight(1f))
        }
    }
}

@Composable
private fun SmallLevel(icon: ImageVector, name: String, percent: Int?, litres: Pair<String, String>?, range: Int?, modifier: Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, name, Modifier.size(20.dp), tint = levelColor(percent))
            Spacer(Modifier.width(6.dp))
            Text(litres?.run { "$first $second" } ?: percent(percent), Modifier.weight(1f), style = MaterialTheme.typography.titleMedium, maxLines = 1)
            if (range != null) Note("$range km")
        }
        Bar(percent, 8.dp)
    }
}

// The large card.

@Composable
private fun Large(car: Bundle, own: Bundle?, dark: Boolean, hidden: Set<String>, action: (String) -> Unit) {
    Column(Modifier.fillMaxSize().padding(start = 14.dp, end = 14.dp, top = 10.dp)) {
        Header(action)
        val parts = (own?.getStringArray("order")?.toList() ?: PARTS).filter { it !in hidden }
        if (parts.isEmpty()) Note(ALL_OFF)
        // The car's drawing gives way, so that the other parts fit.
        else Sections(parts, "tyres".takeIf { own != null }, Modifier.weight(1f).padding(top = 4.dp, bottom = 14.dp)) { part ->
            when (part) {
                "levels" -> Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Level(Icons.Bolt, "Battery", car.int("battery"), null, car.int("range_electric"), Modifier.weight(1f))
                    Level(Icons.Fuel, "Fuel", car.int("fuel"), car.litres(own), car.int("range_fuel"), Modifier.weight(1f))
                }
                "range" -> GearAndRange(car.getString("gear"), car.combinedRange())
                "tyres" -> Tyres(car, own, dark)
                "fuel_use" -> FuelUse(car)
                "distance" -> Distance(car)
                "openings" -> Openings(car)
            }
        }
    }
}

@Composable
private fun Header(action: (String) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(start = 10.dp, top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Car, null, tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.width(12.dp))
        Text("Car info", Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
        IconButton({ action("open") }) { Icon(Icons.Open, "Open BYD Destroyer Services") }
        IconButton({ action("close") }) { Icon(Icons.Close, "Close the card") }
    }
}

@Composable
private fun Level(icon: ImageVector, name: String, percent: Int?, litres: Pair<String, String>?, range: Int?, modifier: Modifier) {
    Tile(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, Modifier.size(20.dp), tint = levelColor(percent))
            Spacer(Modifier.width(6.dp))
            Title(name)
        }
        Largest(litres?.first ?: percent(percent), litres?.second)
        Bar(percent, 12.dp, Modifier.padding(vertical = 6.dp))
        Range(range)
    }
}

/**
 * The gear and the combined range as two tiles, like Battery and Fuel above them (owner, 2026-12-19); with BYD Destroyer
 * Services older than 1.4.10 (no gear), the combined range alone across the card as before.
 */
@Composable
private fun GearAndRange(gear: String?, km: Int?) {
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
private fun Gear(gear: String, modifier: Modifier) = Tile(modifier) {
    Title("Gear")
    val letters = listOf("P", "R", "N", "D").let { if (gear in it) it else it + gear }
    Row(Modifier.padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
        for (g in letters) {
            val on = g == gear
            Box(
                Modifier.size(36.dp).then(if (on) Modifier.background(MaterialTheme.colorScheme.primary, CircleShape) else Modifier),
                contentAlignment = Alignment.Center,
            ) {
                Text(g, style = MaterialTheme.typography.titleLarge, maxLines = 1,
                    color = if (on) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun CombinedRange(km: Int) = Tile {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Title("Combined range", Modifier.weight(1f))
        Largest(km.toString(), "km")
    }
}

/** The numbers that matter most: battery, fuel and combined range. */
@Composable
private fun Largest(value: String, unit: String?) = Row {
    Text(value, Modifier.alignByBaseline(), style = MaterialTheme.typography.displaySmall, maxLines = 1)
    if (unit != null) Text(
        unit, Modifier.alignByBaseline().padding(start = 6.dp), style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1,
    )
}

/** How full: a plain, thick bar. */
@Composable
private fun Bar(percent: Int?, height: Dp, modifier: Modifier = Modifier) = LinearProgressIndicator(
    progress = animated(percent), modifier = modifier.fillMaxWidth().height(height), color = levelColor(percent),
    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest, drawStopIndicator = {},
)

@Composable
private fun Range(km: Int?) = Text(
    km?.let { "$it km range" } ?: "Range not reported", style = MaterialTheme.typography.bodyLarge,
    color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis,
)

@Composable
private fun FuelUse(car: Bundle) {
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
private fun kmPerLitre(litresPer100: Double) = if (litresPer100 < NO_FUEL) "no fuel used" else "${one(100 / litresPer100)} km/L"
private const val NO_FUEL = 0.1

@Composable
private fun Distance(car: Bundle) {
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
private fun Openings(car: Bundle) {
    val doors = car.list("doors")?.let(::doorsText)
    val windows = car.list("windows")?.let(::windowsText)
    if (doors == null && windows == null) return
    Tile {
        Title(if (doors == null) "Windows" else if (windows == null) "Doors" else "Doors and windows")
        if (doors != null) Line(doors)
        if (windows != null) Line(windows)
    }
}

private const val KPA_PER_PSI = 6.894757f

@Composable
private fun Tyres(car: Bundle, own: Bundle?, dark: Boolean) {
    val tyres = car.list("tyres") ?: return
    // The car reports kPa (Destroyer 05, 2026-12-16: 230-242). In the unit chosen in BYD Destroyer Services (API 8, owner
    // 2026-12-18): psi with two decimals, so a change of 1 kPa (about 0.15 psi) still shows, or kPa.
    val kpa = car.getString("pressure_unit") == "kpa"
    val label = if (kpa) "kPa" else "psi"
    fun psi(i: Int) = tyres.getOrNull(i)?.takeIf { it >= 0 }?.let { if (kpa) "$it" else String.format(Locale.US, "%.2f", it / KPA_PER_PSI) }
    // °C, only there when the car reports it (BYD Destroyer Services API 6). Below zero is a real value, so not list().
    val temps = car.getIntArray("tyre_temps")
    fun temp(i: Int) = temps?.getOrNull(i)?.takeIf { it != Int.MIN_VALUE }?.let { "$it°C" }
    Tile(ground = if (own == null) null else destroyer05Ground(dark)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Title(if (temps == null) "Tyre pressure" else "Tyre pressure and temperature", Modifier.weight(1f))
            // With the high beam on the low one usually is too: one sign, the one that matters.
            val lights = car.list("lights")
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
            Destroyer05Drawing(own.getString("colour"), own.getBoolean("sunroof"), dark, car.list("lights"), car.list("doors"), Modifier.fillMaxSize())
        }
    }
}

/**
 * The tyres' texts at the sides and the car's drawing in the middle, as large as it can be without reaching them: its width
 * includes its open doors, so they never touch a text, whatever the card's height, the font or the numbers.
 */
@Composable
private fun AroundCar(modifier: Modifier, left: @Composable () -> Unit, right: @Composable () -> Unit, car: @Composable () -> Unit) =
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
private fun TyrePair(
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
private fun Tyre(name: String, psi: String?, temp: String?, unit: String, side: Alignment.Horizontal, modifier: Modifier) =
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.Center, horizontalAlignment = side) {
        Note(name)
        Big(psi ?: "–", unit, MaterialTheme.typography.titleLarge, 4.dp)      // fits beside the drawing on one line
        if (temp != null) Line(temp)
    }

// No data: why, and what to do.

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun Message(status: String, compact: Boolean, action: (String) -> Unit) {
    val (text, button, act) = when (status) {
        "loading" -> Triple("Reading the car", null, "")
        "missing" -> Triple("Install BYD Destroyer Services to see your car's information", null, "")
        "old" -> Triple("Update BYD Destroyer Services to see your car's information", "Open", "open")
        "off" -> Triple("App access is switched off in BYD Destroyer Services", "Open", "open")
        "not_allowed" -> Triple("Allow Maps in BYD Destroyer Services once", "Allow", "allow")
        "unavailable" -> Triple("The car doesn't report its information right now", null, "")
        else -> Triple("Could not read the car's information", "Open", "open")
    }
    Column(Modifier.fillMaxSize().padding(start = 14.dp, end = 14.dp, top = if (compact) 0.dp else 10.dp, bottom = 10.dp)) {
        if (!compact) Header(action)
        Row(Modifier.weight(1f).padding(start = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            if (status == "loading") {
                LoadingIndicator()
                Spacer(Modifier.width(12.dp))
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(text, style = if (compact) MaterialTheme.typography.bodyLarge else MaterialTheme.typography.titleMedium)
                if (button != null && !compact) Button({ action(act) }) { Text(button) }
            }
            if (compact) {
                if (button != null) Button({ action(act) }) { Text(button) }
                IconButton({ action("close") }) { Icon(Icons.Close, "Close the card") }
            }
        }
    }
}

// Parts.

@Composable
private fun Tile(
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
private fun Title(text: String, modifier: Modifier = Modifier) =
    Text(text, modifier, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)

@Composable
private fun Big(value: String, unit: String, style: TextStyle = MaterialTheme.typography.headlineSmall, gap: Dp = 6.dp) = Row {
    Text(value, Modifier.alignByBaseline(), style = style, maxLines = 1)
    Spacer(Modifier.width(gap))
    Text(unit, Modifier.alignByBaseline(), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1, softWrap = false, overflow = TextOverflow.Visible)      // a hair too wide: past its box, not cut off
}

@Composable
private fun Line(text: String, modifier: Modifier = Modifier) = Text(text, modifier, style = MaterialTheme.typography.bodyLarge)

@Composable
private fun Note(text: String) =
    Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

@Composable
private fun levelColor(percent: Int?) =
    if (percent != null && percent <= 15) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun animated(percent: Int?): () -> Float {
    val v by animateFloatAsState((percent ?: 0) / 100f, MaterialTheme.motionScheme.slowEffectsSpec(), label = "level")
    return { v }
}

/** The fuel in litres and the tank's size: on a Destroyer 05, unless its settings say percent. */
private fun Bundle.litres(own: Bundle?) = if (own?.getBoolean("litres") == true) int("fuel")?.let(::destroyer05Litres) else null

/** Electric and fuel range together, as a hybrid uses both. Only with both reported: one alone isn't the total. */
private fun Bundle.combinedRange(): Int? = int("range_electric")?.let { e -> int("range_fuel")?.let { e + it } }

private fun percent(v: Int?) = v?.let { "$it%" } ?: "–"
private fun one(v: Double) = String.format(Locale.US, "%.1f", v)
private fun Bundle.int(key: String): Int? = if (containsKey(key)) getInt(key) else null
private fun Bundle.double(key: String): Double? = if (containsKey(key)) getDouble(key) else null

/** An int array with at least one reported value (-1 = not reported), or null. */
private fun Bundle.list(key: String): List<Int>? = getIntArray(key)?.toList()?.takeIf { l -> l.any { it >= 0 } }
