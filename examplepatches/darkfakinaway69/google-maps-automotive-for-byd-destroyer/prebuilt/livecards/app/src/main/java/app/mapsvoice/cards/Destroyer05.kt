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
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import kotlin.math.roundToInt

// Everything that is true of the BYD Destroyer 05 only: its tank, and its drawing from above (its shape and paints).
// Used only when BYD Destroyer Services says the car is one (the extension's Destroyer05).

private const val TANK_LITRES = 48

/**
 * "25.44" and "/ 48 L": the gauge's percent of the tank, to two decimals (owner, 2026-12-20). The gauge counts in whole
 * percents, so the real fuel is within 0.48 L above it.
 */
internal fun destroyer05Litres(percent: Int) = String.format(java.util.Locale.US, "%.2f", percent * TANK_LITRES / 100.0) to "/ $TANK_LITRES L"

/** The body is darker towards its sides: [edge], [side] (at [sideAt] of its width), [middle]. [outline]: keeps it apart from the card. [gloss]: more reflections. */
private class Paint(
    val edge: Color, val side: Color, val middle: Color, val sideAt: Float,
    val mirrors: Color, val outline: Color?, val glass: Pair<Color, Color>,
    val shine: Color, val shineAlpha: Float, val headlights: Color,
    val outlineOnLight: Color? = outline, val gloss: Boolean = false,
)

/** The car's colours, from photos of the car. The ids are the extension's (Destroyer05.COLOURS). */
private val PAINTS = mapOf(
    // The blackest there is: its shape shows in what it reflects, not in a greyer paint.
    "cosmos_black" to Paint(
        edge = Color(0xFF0B0C0E), side = Color(0xFF020203), middle = Color(0xFF000000), sideAt = 0.1f,
        mirrors = Color(0xFF050506), outline = Color(0xFF59606D), glass = Color(0xFF46505F) to Color(0xFF1D232D),
        shine = Color(0xFFE3ECFA), shineAlpha = 0.26f, headlights = Color(0xFFFFF3C4), outlineOnLight = Color(0xFF17191D), gloss = true,
    ),
    "arctic_white" to Paint(
        edge = Color(0xFFC4CBD6), side = Color(0xFFEFF2F6), middle = Color(0xFFFFFFFF), sideAt = 0.14f,
        mirrors = Color(0xFFE4E7EC), outline = Color(0xFF8D96A5), glass = Color(0xFF3B4A63) to Color(0xFF1C2638),
        shine = Color(0xFFC9D2DE), shineAlpha = 0.12f, headlights = Color(0xFFFFF6DA),
    ),
    "harbour_grey" to Paint(
        edge = Color(0xFF62636A), side = Color(0xFF84858B), middle = Color(0xFF9C9EA6), sideAt = 0.14f,
        mirrors = Color(0xFF6C6D72), outline = null, glass = Color(0xFF33405A) to Color(0xFF161E2E),
        shine = Color(0xFFD3DAEA), shineAlpha = 0.16f, headlights = Color(0xFFFFF3C4),
    ),
    "quartz_blue" to Paint(
        edge = Color(0xFF101D31), side = Color(0xFF192C4E), middle = Color(0xFF233D65), sideAt = 0.14f,
        mirrors = Color(0xFF172A49), outline = Color(0xFF4B678F), glass = Color(0xFF7F93B3) to Color(0xFF4A5C7B),
        shine = Color(0xFFA9C4EE), shineAlpha = 0.14f, headlights = Color(0xFFFFF3C4),
    ),
)
private fun paint(colour: String?) = PAINTS[colour] ?: PAINTS.getValue("cosmos_black")

/** A sample of the paint, for choosing it. */
internal fun destroyer05Sample(colour: String): Brush = paint(colour).run {
    Brush.linearGradient(0.3f to middle, 0.5f to lerp(middle, shine, 0.25f), 0.72f to side)
}

/** What the car stands on: a shade darker than the other tiles, most in front of it, so that its light shows and every paint stands out. */
internal fun destroyer05Ground(dark: Boolean): Brush = Brush.verticalGradient(
    if (dark) listOf(Color(0xFF15171D), Color(0xFF30333B)) else listOf(Color(0xFFC3CCDD), Color(0xFFE6E9F2)),
)

/** Same as [destroyer05Ground] for the horizontal car (front pointing right): darker on the right where the headlights shine. */
internal fun destroyer05GroundHorizontal(dark: Boolean): Brush = Brush.horizontalGradient(
    if (dark) listOf(Color(0xFF30333B), Color(0xFF15171D)) else listOf(Color(0xFFE6E9F2), Color(0xFFC3CCDD)),
)

// The drawing is WIDTH x HEIGHT, the car itself starting at TOP: above it, the headlights' light; below it (the car is
// 253.4 long) room for the rear fog lamp's glow (owner, 2026-12-20: there was little space below the car). SWING is kept
// free on both sides for the open doors, so that nothing beside the drawing is ever under one.
private const val WIDTH = 140f
private const val HEIGHT = 310f
private const val TOP = 34f
private const val SWING = 9f
internal const val DESTROYER_05_ASPECT = (WIDTH + 2 * SWING) / HEIGHT

/** Where the axles are in the drawing, from its top (0) to its bottom (1). */
private const val FRONT_WHEEL = 51f
private const val REAR_WHEEL = 196f
internal const val FRONT_AXLE = (FRONT_WHEEL + TOP) / HEIGHT
internal const val REAR_AXLE = (REAR_WHEEL + TOP) / HEIGHT

/** Blue, as in the car's own instrument cluster: it stands out on every paint and card. */
private val WHEEL = Color(0xFF3F7FF2)

private fun path(data: String): Path = PathParser().parsePathString(data).toPath()

// Measured on the car's own top view (its instrument cluster). What is on both sides is the left one; the right is mirrored.
private val BODY = path("M70 0 C82 0 91 1.4 97.5 5.2 C107 10.8 114 22 116.6 36 C118.2 46 118.2 62 118.6 78 C119 100 119.4 116 119.6 136 C119.8 156 120 172 121 186 C121.8 202 120.6 220 117 234 C114.6 243 110.5 247.6 103 249.6 C93 252.2 82 253.4 70 253.4 C58 253.4 47 252.2 37 249.6 C29.5 247.6 25.4 243 23 234 C19.4 220 18.2 202 19 186 C20 172 20.2 156 20.4 136 C20.6 116 21 100 21.4 78 C21.8 62 21.8 46 23.4 36 C26 22 33 10.8 42.5 5.2 C49 1.4 58 0 70 0Z")
private val HOOD_SHINE = path("M47 12 C41 24 38 40 37.5 55 C42 53.4 46 52.4 50 51.8 C50 38 51.5 24 55 10.5 C52 10.4 49.5 11 47 12Z")
/** On the left; what a glossy car reflects on its trunk. */
private val TRUNK_GLOSS = path("M38 236 C47 238.4 58 239.6 70 239.6 V242.4 C58 242.4 47.6 241.4 39.4 239Z")
/** The hood's creases and, at its sides, the edge of the fender and of the trunk. */
private val CREASES = path("M56.5 7 C54.6 22 53.6 37 53.4 52.6 M45.5 13 C41.5 25 39 39 38.2 54.5 M31.5 24 C28.8 34 27.8 47 27.8 61 M31.6 233 C31.6 238 32.4 243 34 247")
private val WINDSHIELD = path("M30.8 64.3 C42 57.6 55 55 70 55 C85 55 98 57.6 109.2 64.3 L104.2 106.1 C93 103.8 82 103 70 103 C58 103 47 103.8 35.8 106.1Z")
private val WINDSHIELD_SHADE = path("M102.4 61 C101 78 96 94 88.6 103.8 C94 104.3 99 105 104.2 106.1 L109.2 64.3 C107 63 104.8 62 102.4 61Z")
private val WINDSHIELD_SHINE = path("M42 70 C49 65.5 57 63.4 65 62.8 L55 95 C51 95.2 48 95.5 45.5 96Z")
private val REAR_WINDOW = path("M37.2 192.8 C48 195.4 59 196.2 70 196.2 C81 196.2 92 195.4 102.8 192.8 L107.2 228 C96 232.2 83 233.8 70 233.8 C57 233.8 44 232.2 32.8 228Z")
/** All of a side's windows: one slim shape, pointed at both ends. The pillars between them are black bands across it. */
private val SIDE_WINDOWS = path("M28.6 64 C26.9 76 26.4 88 26.2 100 L26 178 C26 198 26.4 214 28 229 C31 217 34.4 200 35.3 172 C35.7 150 35.4 126 33.6 108 C32.2 93 30.4 78 28.6 64Z")
private val MIDDLE_PILLAR = path("M24 129.6 L37 133.8 L37 144.6 L24 141Z")
private val REAR_PILLAR = path("M24 182.6 L37 177.6 L37 188 L24 194Z")
/** The strip of the body between the roof and the side windows, from the fender to the trunk: in the paint, with no line around it. */
private val RAIL = path("M27.8 58 C30 76 32.2 92 33.6 108 C35 126 35.4 146 35.3 164 C35.2 190 33.6 212 29.8 243 C34.4 218 37.6 192 37.7 164 C37.8 144 37 124 35.6 107 C34 91 31.6 75 27.8 58Z")
/** The doors' gaps in the paint: before the front one, between them, behind the rear one. */
private val DOOR_GAPS = path("M21.2 75.6 L27.4 74 M20.4 138 L26 139.4 M19.2 186 C22 186.6 24 186.2 26 185")
private val SHOULDER = path("M24.2 80 C23.6 110 23.4 150 23 180 C22.8 200 24 218 27 232")
private val MIRROR = path("M23 81.6 C19.8 82 16.4 83.4 13.4 86 C12.4 87 12 88.8 12.8 89.2 C13.6 89.6 15.6 88.8 17.6 87.8 C19.6 86.8 21.4 85.8 23 85Z")
private val SHADOW = floatArrayOf(2f, 4f, 6f, 8f, 10f)
private val PILLAR_BLACK = Color(0xFF060709)
private val SUNROOF = path("M55 113 L85 113 Q91 113 91 119 L91 132 Q91 138 85 138 L55 138 Q49 138 49 132 L49 119 Q49 113 55 113Z")
/** A headlight: a slim, dark lens, and along its lower edge (the front one, from above) the strip of the driving light. */
private val HEADLIGHT = path("M27.4 26 C30.4 16.6 37 9.2 46.4 5 C39.4 10 32.6 17.6 27.4 26Z")
private val DRIVING_LIGHT = path("M29.4 24.6 L28.4 24 C31.4 16.4 37.6 9.6 45.8 5.6")
/**
 * The turn signal on the left: at the front, on the mirror (it turns with it) and at the back. Each is drawn from its
 * inner end outwards, as the car's sequential signals light (owner, 2026-12-20: "from inside going outside").
 */
private val SIGNALS = listOf(
    path("M45.8 5.6 C37.6 9.6 31.4 16.4 28.4 24"),          // front: from the nose out to the corner
    path("M19.8 83 C17.6 83.8 15.6 85.2 13.8 87.2"),          // mirror: from the door out to its tip
    path("M37 247 C30.2 244.6 26.4 239.6 24.4 231"),          // back: from the middle out to the corner
)
private val SIGNAL_LENGTHS = SIGNALS.map { PathMeasure().apply { setPath(it, false) }.length }
private val AMBER = Color(0xFFFFA800)
/**
 * The rear fog lamp: on the Destroyer 05 one only, at the back on the left, red (owner, 2026-12-20), in the bumper below
 * the trunk. Drawn on the left only, never mirrored, with a faint glow: far less than the headlights' light.
 */
/**
 * Where its light starts: the body's edge behind the lamp. A soft glow only, on the ground just behind the car (owner,
 * 2026-12-21: starting right at the car's end, very short and a little wider).
 */
private val FOG_AT = Offset(46f, 251.9f)
private val FOG_RED = Color(0xFFFF3030)
/**
 * The tail lights: the Destroyer 05's light bar across the back, along the trunk's lower edge, lit with the position
 * lamps or the beams (owner, 2026-12-20: "a glowing red line behind").
 */
// Along the back of the body, just inside its outline (owner, 2026-12-21: "very near to the outline of the car").
private val TAIL = path("M22.6 229 C24.9 241.4 29 246.4 37.1 248.4 C47 251 58 252.2 70 252.2 C82 252.2 93 251 102.9 248.4 C111 246.4 115.1 241.4 117.4 229")
private val TAIL_RED = Color(0xFFE5232F)
/** The arrow beside the nose, on the left; green, as in the instrument cluster. It moves outwards by ARROW_WAY. */
private val ARROW = path("M-2.6 8 L7.4 -1.6 Q9 -3 9 -0.9 L9 3.6 L17 3.6 Q18.6 3.6 18.6 5.2 L18.6 10.8 Q18.6 12.4 17 12.4 L9 12.4 L9 16.9 Q9 19 7.4 17.6Z")
private const val ARROW_WAY = 5f
private const val SIGNAL_MS = 900

private val HOOD = path("M70 4 C82 4 90 5.4 95.5 8.8 C104 14.4 108.4 28 109 58.4 C98 54 86 52 70 52 C54 52 42 54 31 58.4 C31.6 28 36 14.4 44.5 8.8 C50 5.4 58 4 70 4Z")
private val TRUNK = path("M34 232 C45 236 57 237.4 70 237.4 C83 237.4 95 236 106 232 L108 239 C104 245 94 249 70 249 C46 249 36 245 32 239Z")

/** The car's paint around the openings, between the doors and behind the rear one; seen only with a door of that side open. */
private val MIDDLE_FRAME = path("M21.2 132 L37 132 L37 143.4 L27 140.6 L21.2 138.6Z")
private val REAR_FRAME = path("M21 176 L37 178 L37 184.2 L26 182 L21 182Z")

/**
 * A left door, drawn shut; open, it turns by [angle] about [hinge]. [panel]: all of it, its outside (in the paint) to the left;
 * [glass]: the windows' side of it; [end]: its dark end, at the back of the front door and at the hinge of the rear one.
 * [opening]: what it leaves open. [cover]: the part of the car its front end goes under.
 */
private class Door(
    val hinge: Offset, val angle: Float, val panel: Path, val glass: Path, val end: Path, val opening: Path, val cover: Path,
)
private val FRONT_DOOR = Door(
    Offset(23.4f, 75f), 34f,
    panel = path("M21.2 74 C20.8 90 20.6 106 20.4 121 C20.4 123.6 21 125 22.4 126.6 L28 133.4 C29.2 134.8 30.6 134.6 31 133 C32 129.6 32.2 126 32 122 C31.6 106 30.4 92 27.8 78 L26 73Z"),
    glass = path("M27 79 C25.8 94 25.4 108 25.2 123 L31.4 130 C32.2 127 32.1 124 32 122 C31.6 106 30.4 92 27.8 78Z"),
    end = path("M20.4 120 C20.4 123.6 21 125 22.4 126.6 L28 133.4 C29.2 134.8 30.6 134.6 31 133 C31.6 131 31.9 128.6 32 126.4 L30.8 127.4 C28.6 126.8 25.4 123.4 23.6 120.8Z"),
    opening = path("M26.4 76.6 L29.8 76 C33 92 35.4 108 36 133.2 L24.6 133.2 Q23 133.2 23 131.6 L23 84Z"),
    cover = path("M19 58 L29.6 58 C30 64 30.6 70 31.4 76 L27.6 74.4 L19 76.4Z"),
)
private val REAR_DOOR = Door(
    Offset(23f, 138.6f), 36f,
    panel = path("M20.6 137.4 C20.3 150 20.1 162 19.8 173 C19.8 177 20 180 20.6 181.4 C21.4 182.8 23 182.4 24.4 181 C26 179.2 28 178.4 30 177.4 C32 176.4 32.6 175 32.6 172.6 L32.6 141 C32.6 138.8 31.6 137.6 29.6 137.4Z"),
    glass = path("M25.2 144.6 L32.6 146.4 L32.6 172.6 C32.4 175 31.8 176 30 177 C28.6 177.6 26.6 178.2 25 178.8Z"),
    end = path("M25.2 137.4 L29.6 137.4 C31.6 137.6 32.6 138.8 32.6 141 L32.6 147.2 L25.2 145Z"),
    opening = path("M23 139.4 L27 140.6 L37 143.4 L37 181 L26.4 179.2 Q22.8 178.4 22.8 174.8Z"),
    cover = MIDDLE_FRAME,
)
/** The seats, seen through an open door, and over them their backrests. */
private val SEATS = path("M29 98.4 H38 V122 H25.3 V102.1 Q25.3 98.4 29 98.4Z M26.6 148 H38 V171 H25.3 V149.3 Q25.3 148 26.6 148Z")
private val BACKRESTS = path("M28 116.4 H38 V126 H28 Q24.8 126 24.8 122.8 V119.6 Q24.8 116.4 28 116.4Z M28 165.4 H38 V175 H28 Q24.8 175 24.8 171.8 V168.6 Q24.8 165.4 28 165.4Z")
/** What is seen where a door was, and the edge that makes an open one stand out on every paint. */
private val INSIDE = Color(0xFF24262D)
private val CABIN = Color(0xFF2A2E37) to Color(0xFF0F1216)
private val SEAT = Color(0xFF656B77) to Color(0xFF3C414C)
private val BACKREST = Color(0xFF808694) to Color(0xFF4E545F)
private val OPEN_EDGE = Color(0xFFFF8F3A)

/** The headlights when they are off. */
private val HEADLIGHTS_OFF = Color(0xFF8A93A1)
/** Their lens beside the lit strip: dark, so that the strip shows on a white car too. */
private val LENS = Color(0xFF2B313C)

/**
 * [lights]: what the car reports, 1 = on: parking lights, low beam, high beam, left and right turn signal, front and rear
 * fog lamp; null (nothing reported) draws them off. BYD Destroyer Services sends the turn signals since 1.3.0 (API 7), the
 * fog lamps since 1.5.0 (API 13). The Destroyer 05 has no front fog lamps (owner, 2026-12-20), so only the rear one is drawn.
 * The front driving lights are always lit, as on the Destroyer 05 (owner, 2026-12-20: on whatever the switch says); the
 * parking lights (the position lamps, first in [lights]) and the beams light the tail lights' red line at the back, the
 * beams also the road, the high beam more strongly.
 * [doors]: 1 = open: left front, right front, left rear, right rear, hood, trunk. They swing open and shut,
 * within the drawing (SWING).
 */
@Composable
internal fun Destroyer05Drawing(colour: String?, sunroof: Boolean, dark: Boolean, lights: List<Int>?, doors: List<Int>?, modifier: Modifier, wheelColor: Color = WHEEL) {
    val open = List(6) { i ->
        animateFloatAsState(if (doors?.getOrNull(i) == 1) 1f else 0f, spring(0.75f, Spring.StiffnessLow), label = "door")
    }
    val beam by animateFloatAsState(if (lights != null && (lights.getOrNull(1) == 1 || lights.getOrNull(2) == 1)) 1f else 0f, label = "beam")
    val lamps = 1f   // the driving lights: always on on the Destroyer 05
    val tail by animateFloatAsState(if (lights != null && lights.take(3).any { it == 1 }) 1f else 0f, label = "tail lights")
    val high by animateFloatAsState(if (lights.highBeam()) 1f else 0f, label = "high beam")
    val fog by animateFloatAsState(if (lights?.getOrNull(6) == 1) 1f else 0f, label = "rear fog")
    // One clock for both sides, so hazards blink together (owner, 2026-12-18: they didn't).
    val on = List(2) { side -> lights?.getOrNull(3 + side) == 1 }
    val clock = flashing(on.any { it })
    fun signalAt(side: Int) = if (on[side]) clock.value else -1f
    val paint = paint(colour)
    val light = ImageBitmap.imageResource(R.drawable.headlights)   // drawn by prebuilt/livecards/headlights.py
    Canvas(modifier) {
        val scale = size.height / HEIGHT
        val body = Brush.horizontalGradient(
            0f to paint.edge, paint.sideAt to paint.side, 0.5f to paint.middle, 1 - paint.sideAt to paint.side,
            1f to paint.edge, startX = 19f, endX = 121f,
        )
        val outline = if (dark) paint.outline else paint.outlineOnLight
        val line = paint.outline ?: lerp(paint.edge, Color.Black, 0.25f)   // around the parts
        val shoulder = lerp(paint.middle, Color.White, if (paint.middle.red > 0.5f) 0.75f else 0.42f)
        val sideGlass = lerp(paint.glass.second, Color.Black, 0.25f)
        fun glass(from: Float, to: Float) = Brush.verticalGradient(listOf(paint.glass.first, paint.glass.second), from, to)
        withTransform({
            scale(scale, scale, Offset.Zero)
            translate(SWING, TOP)
        }) {
            // A soft shadow on the ground: without it a white car is lost on the light card.
            translate(0f, 1.5f) { for (width in SHADOW) drawPath(BODY, Color.Black, alpha = 0.035f, style = Stroke(width)) }
            for (side in 0..1) side(side) {
                // Mostly under the body: only their outer edges show.
                drawRoundRect(wheelColor, Offset(18f, FRONT_WHEEL - 18f), Size(13f, 36f), CornerRadius(3.5f))
                drawRoundRect(wheelColor, Offset(15.2f, REAR_WHEEL - 18f), Size(13f, 36f), CornerRadius(3.5f))
                // On the front door: it turns with it, and so stays by the hinge.
                rotate(FRONT_DOOR.angle * open[side].value, FRONT_DOOR.hinge) {
                    drawPath(MIRROR, paint.mirrors)
                    drawPath(MIRROR, outline ?: line, style = Stroke(1f))
                    signal(1, signalAt(side))
                }
            }
            drawPath(BODY, body)
            if (outline != null) drawPath(BODY, outline, style = Stroke(1.2f))
            for (side in 0..if (paint.gloss) 1 else 0) side(side) {
                drawPath(HOOD_SHINE, Brush.verticalGradient(
                    listOf(paint.shine.copy(alpha = paint.shineAlpha), paint.shine.copy(alpha = paint.shineAlpha * 0.12f)), 10f, 56f,
                ))
            }
            if (paint.gloss) for (side in 0..1) side(side) {
                drawPath(TRUNK_GLOSS, Brush.verticalGradient(listOf(paint.shine.copy(alpha = 0.2f), paint.shine.copy(alpha = 0.06f)), 236f, 242f))
            }
            for (side in 0..1) side(side) { drawPath(CREASES, line, alpha = 0.6f, style = Stroke(0.8f, cap = StrokeCap.Round)) }
            lid(HOOD, edge = 4f, hinge = 56f, open[4].value, body)
            lid(TRUNK, edge = 249f, hinge = 234f, open[5].value, body)
            drawPath(WINDSHIELD, glass(55f, 106f))
            drawPath(WINDSHIELD_SHADE, Color.Black, alpha = 0.22f)
            drawPath(WINDSHIELD_SHINE, Color.White, alpha = 0.05f)
            drawPath(REAR_WINDOW, glass(193f, 234f))
            if (sunroof) drawPath(SUNROOF, glass(113f, 138f))
            // Under the turn signals' amber, which lies on the same corners.
            if (tail > 0f) tailLights(tail)
            for (side in 0..1) side(side) {
                drawPath(SHOULDER, shoulder, alpha = 0.35f, style = Stroke(0.8f, cap = StrokeCap.Round))
                drawPath(DOOR_GAPS, line, style = Stroke(0.8f))
                drawPath(SIDE_WINDOWS, sideGlass)
                clipPath(SIDE_WINDOWS) {
                    drawPath(MIDDLE_PILLAR, PILLAR_BLACK)
                    drawPath(REAR_PILLAR, PILLAR_BLACK)
                }
                drawPath(HEADLIGHT, lerp(lerp(paint.side, HEADLIGHTS_OFF, 0.45f), LENS, lamps))
                drawPath(DRIVING_LIGHT, paint.headlights, alpha = 0.3f * lamps, style = Stroke(3.2f, cap = StrokeCap.Round))   // its glow
                drawPath(DRIVING_LIGHT, paint.headlights, alpha = lamps, style = Stroke(1.2f, cap = StrokeCap.Round))
                signal(0, signalAt(side)); signal(2, signalAt(side))
                val opened = maxOf(open[side].value, open[side + 2].value).coerceIn(0f, 1f)
                drawPath(MIDDLE_FRAME, body, alpha = opened)
                drawPath(REAR_FRAME, body, alpha = open[side + 2].value.coerceIn(0f, 1f))
                // The rear door first: the front one's end may lie over it.
                sideDoor(REAR_DOOR, open[side + 2].value, body, sideGlass) { drawPath(REAR_DOOR.cover, body, alpha = opened) }
                sideDoor(FRONT_DOOR, open[side].value, body, sideGlass) {
                    clipPath(FRONT_DOOR.cover) {
                        drawPath(BODY, body)
                        if (outline != null) drawPath(BODY, outline, style = Stroke(1.2f))
                        drawPath(CREASES, line, alpha = 0.6f, style = Stroke(0.8f, cap = StrokeCap.Round))
                        drawPath(SIDE_WINDOWS, sideGlass)
                    }
                }
                drawPath(RAIL, body)
            }
            if (fog > 0f) rearFog(fog)
            for (side in 0..1) side(side) { arrow(signalAt(side), dark) }
            drawImage(light, dstOffset = IntOffset(0, -TOP.toInt()), dstSize = IntSize(WIDTH.toInt(), 70), alpha = beam)
            if (high > 0f) drawImage(light, dstOffset = IntOffset(0, -TOP.toInt()), dstSize = IntSize(WIDTH.toInt(), 70), alpha = high)
        }
    }
}

/** Is the high beam on? Third in the [Destroyer05Drawing]'s lights. */
internal fun List<Int>?.highBeam() = this?.getOrNull(2) == 1

/** Is the low beam on? Second in them. */
internal fun List<Int>?.lowBeam() = this?.getOrNull(1) == 1

private val BEAM_LAMP = path("M13.6 4.6 H14.6 C19.2 4.6 22.2 7.8 22.2 12 C22.2 16.2 19.2 19.4 14.6 19.4 H13.6 C12 17.2 11.4 14.8 11.4 12 C11.4 9.2 12 6.8 13.6 4.6Z")
private val HIGH_RAYS = path("M1.8 5.8 H9.4 M1.8 8.9 H8.4 M1.8 12 H8.2 M1.8 15.1 H8.4 M1.8 18.2 H9.4")
private val LOW_RAYS = path("M9.4 5.6 L1.8 9.2 M8.4 9.8 L1.8 12.9 M8.2 14 L1.8 17 M9.2 17.6 L1.8 21.1")

/** Is the rear fog lamp on? Seventh in them. */
internal fun List<Int>?.rearFog() = this?.getOrNull(6) == 1

private val FOG_LAMP = path("M10.4 4.6 H9.4 C4.8 4.6 1.8 7.8 1.8 12 C1.8 16.2 4.8 19.4 9.4 19.4 H10.4 C12 17.2 12.6 14.8 12.6 12 C12.6 9.2 12 6.8 10.4 4.6Z")
private val FOG_RAYS = path("M15 7.4 H22.2 M15 12 H22.2 M15 16.6 H22.2")
private val FOG_WAVE = path("M18.6 3.4 C16.8 6.2 20.4 9 18.6 12 C16.8 15 20.4 17.8 18.6 20.6")

/** The dashboard's sign for the rear fog lamp: amber, rays to the right crossed by a wavy line. */
@Composable
internal fun FogSign(dark: Boolean, modifier: Modifier) = Canvas(modifier) {
    val colour = if (dark) Color(0xFFFFB020) else Color(0xFFB86A00)
    val scale = size.height / 24f
    withTransform({ scale(scale, scale, Offset.Zero) }) {
        drawPath(FOG_LAMP, colour)
        drawPath(FOG_RAYS, colour, style = Stroke(1.9f, cap = StrokeCap.Round))
        drawPath(FOG_WAVE, colour, style = Stroke(1.6f, cap = StrokeCap.Round))
    }
}

/** The dashboard's sign for the headlights, for beside the card's title: [high] blue with straight rays, else green with rays pointing down. */
@Composable
internal fun BeamSign(high: Boolean, dark: Boolean, modifier: Modifier) = Canvas(modifier) {
    val colour = if (high) (if (dark) Color(0xFF7FA8FF) else Color(0xFF1F5BFF)) else if (dark) Color(0xFF45D483) else Color(0xFF12803F)
    val scale = size.height / 24f
    withTransform({ scale(scale, scale, Offset.Zero) }) {
        drawPath(BEAM_LAMP, colour)
        drawPath(if (high) HIGH_RAYS else LOW_RAYS, colour, style = Stroke(1.9f, cap = StrokeCap.Round))
    }
}

/** Where a turn signal is in its flash, 0..1, over and over as long as it is [on]; else -1. The readings come too seldom to follow the real one. */
@Composable
private fun flashing(on: Boolean): State<Float> = if (!on) OFF else rememberInfiniteTransition(label = "signal")
    .animateFloat(0f, 1f, infiniteRepeatable(tween(SIGNAL_MS, easing = LinearEasing), RepeatMode.Restart), label = "signal")
private val OFF: State<Float> = mutableFloatStateOf(-1f)

/** How bright a turn signal is at [at] in its flash: quickly on, on for half of it, softly off. */
private fun flash(at: Float) = when {
    at < 0f -> 0f
    at < 0.1f -> at / 0.1f
    at < 0.5f -> 1f
    at < 0.7f -> (0.7f - at) / 0.2f
    else -> 0f
}

/** How much of a sequential signal is lit at [at] in its flash: it runs from its inner end outwards, stays, then goes off. */
private fun lit(at: Float) = if (at < 0f) 0f else (at / 0.4f).coerceIn(0f, 1f).let { 1f - (1f - it) * (1f - it) }

/** One of [SIGNALS] with its glow, lit from its inner end out to [lit] of its length. */
private fun DrawScope.signal(which: Int, at: Float) {
    val by = if (at < 0.6f) 1f else flash(at)
    val part = lit(at)
    if (at < 0f || by <= 0f || part <= 0f) return
    val length = SIGNAL_LENGTHS[which]
    val shape = Path().also { PathMeasure().apply { setPath(SIGNALS[which], false) }.getSegment(0f, length * part, it, true) }
    for ((width, alpha) in listOf(8f to 0.14f, 5f to 0.22f, 1.8f to 1f)) {
        drawPath(shape, AMBER, alpha = alpha * by, style = Stroke(width, cap = StrokeCap.Round))
    }
}

/** The tail lights, lit by [by] (0..1): a glowing red bar along the back with a subtle red glow behind it. */
private fun DrawScope.tailLights(by: Float) {
    scale(1.8f, 0.72f, Offset(70f, 254f)) {
        drawCircle(
            Brush.radialGradient(
                listOf(TAIL_RED.copy(alpha = 0.16f * by), TAIL_RED.copy(alpha = 0.06f * by), TAIL_RED.copy(alpha = 0f)),
                Offset(70f, 254f), 22f,
            ),
            radius = 22f, center = Offset(70f, 254f),
        )
    }
    for ((width, alpha) in listOf(10f to 0.08f, 6f to 0.16f, 3.2f to 0.30f, 1.3f to 1f)) {
        drawPath(TAIL, TAIL_RED, alpha = alpha * by, style = Stroke(width, cap = StrokeCap.Round))
    }
}

/**
 * The rear fog lamp, lit by [by] (0..1): a glow only, like the headlights' light but red and short: bright at the lamp,
 * spreading and fading on the ground behind it.
 */
private fun DrawScope.rearFog(by: Float) {
    // Only outside the car: it starts at the body's edge. 18 long and 14 to each side (owner, 2026-12-21: the short
    // one was too hard to notice), brighter at the lamp.
    clipPath(BODY, ClipOp.Difference) {
        scale(0.78f, 1f, FOG_AT) {
            drawCircle(Brush.radialGradient(
                0f to FOG_RED.copy(alpha = 0.8f * by), 0.45f to FOG_RED.copy(alpha = 0.35f * by), 1f to FOG_RED.copy(alpha = 0f),
                center = FOG_AT, radius = 18f,
            ), radius = 18f, center = FOG_AT)
        }
    }
}

/** A turn signal's arrow: a faint one stays, a bright one slides outwards with each flash. */
private fun DrawScope.arrow(at: Float, dark: Boolean) {
    if (at < 0f) return
    val green = if (dark) Color(0xFF45D483) else Color(0xFF159A50)
    val rest = 1f - (at / 0.5f).coerceAtMost(1f)
    drawPath(ARROW, green, alpha = 0.2f)
    translate(-ARROW_WAY * (1f - rest * rest), 0f) { drawPath(ARROW, green, alpha = flash(at)) }
}

/** Draws the left side's parts, on the right mirrored ([side] 1). */
private fun DrawScope.side(side: Int, draw: DrawScope.() -> Unit) =
    scale(if (side == 0) 1f else -1f, 1f, Offset(WIDTH / 2, 0f), draw)

/** The seats, darker towards the roof, which shades them. */
private fun DrawScope.cabin(door: Door, alpha: Float) = clipPath(door.opening) {
    for ((shape, colours) in listOf(door.opening to CABIN, SEATS to SEAT, BACKRESTS to BACKREST)) {
        drawPath(shape, Brush.horizontalGradient(0f to colours.first, 1f to colours.second, startX = 24f, endX = 36f), alpha = alpha)
    }
}

/** A left door, open [by] 0..1: the cabin behind it, the door turned outwards, then [cover], which its hinged end goes under. */
private fun DrawScope.sideDoor(door: Door, by: Float, body: Brush, glass: Color, cover: DrawScope.() -> Unit) {
    if (by <= 0.001f) return
    val edge = by.coerceIn(0f, 1f)
    cabin(door, edge)
    val top = door.hinge.y
    rotate(door.angle * by, door.hinge) {
        drawPath(door.panel, body)
        drawPath(door.glass, glass)
        drawPath(door.end, PILLAR_BLACK)
        // Fades out towards the hinge, where the door goes into the car.
        drawPath(door.panel, Brush.verticalGradient(listOf(OPEN_EDGE.copy(alpha = 0f), OPEN_EDGE), top + 8f, top + 22f), alpha = edge, style = Stroke(1.6f))
    }
    cover()
}

/** The hood or the trunk lid, open [by] 0..1: from above, one standing up looks shorter, from its free [edge] towards its [hinge]. */
private fun DrawScope.lid(shape: Path, edge: Float, hinge: Float, by: Float, body: Brush) {
    if (by <= 0.001f) return
    val shown = by.coerceIn(0f, 1f)
    val near = minOf(edge, hinge)
    val far = maxOf(edge, hinge)
    fun fromEdge(colours: List<Color>) = Brush.verticalGradient(if (edge < hinge) colours else colours.reversed(), near, far)
    // Not at the hinge, where the lid covers all of it.
    drawPath(shape, fromEdge(List(14) { if (it < 12) INSIDE else INSIDE.copy(alpha = 0f) }), alpha = shown)
    scale(1f, 1f - 0.62f * by, Offset(WIDTH / 2, hinge)) {
        drawPath(shape, body)
        // Fades out towards the hinge.
        drawPath(shape, fromEdge(listOf(OPEN_EDGE, OPEN_EDGE, OPEN_EDGE.copy(alpha = 0f), OPEN_EDGE.copy(alpha = 0f))), alpha = shown, style = Stroke(3f))
    }
}
