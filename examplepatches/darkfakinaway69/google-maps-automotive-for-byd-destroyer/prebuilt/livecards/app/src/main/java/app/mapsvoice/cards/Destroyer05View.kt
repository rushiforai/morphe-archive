package app.mapsvoice.cards

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.res.imageResource

// The Destroyer 05 on a card: moves its doors and lights to what the car reports. The drawing itself is in Destroyer05.kt.

/**
 * [lights]: what the car reports, 1 = on: parking lights, low beam, high beam, left and right turn signal, front and rear
 * fog lamp; null (nothing reported) draws them off. BYD Destroyer Services sends the turn signals since 1.3.0 (API 7), the
 * fog lamps since 1.5.0 (API 13). The Destroyer 05 has no front fog lamps (owner, 2026-12-20), so only the rear one is drawn.
 * The front driving lights are lit unless the car says they are off ([drivingLight]; eighth in [lights]); the
 * parking lights (the position lamps, first in [lights]) and the beams light the tail lights' red line at the back, the
 * beams also the road, the high beam more strongly.
 * [doors]: 1 = open: left front, right front, left rear, right rear, hood, trunk. They swing open and shut,
 * within the drawing (SWING).
 */
@Composable
internal fun Destroyer05Drawing(colour: String?, sunroof: Boolean, dark: Boolean, lights: List<Int>?, doors: List<Int>?, modifier: Modifier, wheelColor: Color = DESTROYER_05_WHEEL) {
    val open = List(6) { i ->
        animateFloatAsState(if (doors?.getOrNull(i) == 1) 1f else 0f, spring(0.75f, Spring.StiffnessLow), label = "door")
    }
    val beam by animateFloatAsState(if (lights.lowBeam() || lights.highBeam()) 1f else 0f, label = "beam")
    val tail by animateFloatAsState(if (lights != null && lights.take(3).any { it == 1 }) 1f else 0f, label = "tail lights")
    val high by animateFloatAsState(if (lights.highBeam()) 1f else 0f, label = "high beam")
    val driving by animateFloatAsState(if (lights.drivingLight()) 1f else 0f, label = "driving lights")
    val fog by animateFloatAsState(if (lights.rearFog()) 1f else 0f, label = "rear fog")
    // One clock for both sides, so hazards blink together (owner, 2026-12-18: they didn't).
    val on = List(2) { side -> lights?.getOrNull(3 + side) == 1 }
    val clock = flashing(on.any { it })
    val light = ImageBitmap.imageResource(R.drawable.headlights)   // drawn by prebuilt/livecards/headlights.py
    val state = remember { Destroyer05State() }
    Canvas(modifier) {
        for (i in 0..5) state.open[i] = open[i].value
        for (i in 0..1) state.signal[i] = if (on[i]) clock.value else -1f
        state.beam = beam; state.high = high; state.tail = tail; state.fog = fog; state.driving = driving
        destroyer05(colour, sunroof, dark, state, light, wheelColor)
    }
}

/** Is the high beam on? Third in the [Destroyer05Drawing]'s lights. */
internal fun List<Int>?.highBeam() = this?.getOrNull(2) == 1

/** Is the low beam on? Second in them. */
internal fun List<Int>?.lowBeam() = this?.getOrNull(1) == 1

/** Is the rear fog lamp on? Seventh in them. */
internal fun List<Int>?.rearFog() = this?.getOrNull(6) == 1

/** The rear fog lamp's sign, for beside the card's title. */
@Composable
internal fun FogSign(dark: Boolean, modifier: Modifier) = Canvas(modifier) { fogSign(dark) }

/** The headlights' sign, for beside the card's title. */
@Composable
internal fun BeamSign(high: Boolean, dark: Boolean, modifier: Modifier) = Canvas(modifier) { beamSign(high, dark) }

private const val SIGNAL_MS = 900

/** Where a turn signal is in its flash, 0..1, over and over as long as it is [on]; else -1. The readings come too seldom to follow the real one. */
@Composable
private fun flashing(on: Boolean): State<Float> = if (!on) OFF else rememberInfiniteTransition(label = "signal")
    .animateFloat(0f, 1f, infiniteRepeatable(tween(SIGNAL_MS, easing = LinearEasing), RepeatMode.Restart), label = "signal")
private val OFF: State<Float> = mutableFloatStateOf(-1f)
