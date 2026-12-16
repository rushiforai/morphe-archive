package app.mapsvoice.cards

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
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

/** "27" and "/ 48 L", worked out from the fuel gauge, which counts in whole percents (about half a litre). */
internal fun destroyer05Litres(percent: Int) = (percent * TANK_LITRES / 100f).roundToInt().toString() to "/ $TANK_LITRES L"

/** The body is darker towards its sides: [edge], [side] (at [sideAt] of its width), [middle]. [outline]: keeps it apart from the card. */
private class Paint(
    val edge: Color, val side: Color, val middle: Color, val sideAt: Float,
    val mirrors: Color, val outline: Color?, val glass: Pair<Color, Color>,
    val shine: Color, val shineAlpha: Float, val headlights: Color,
)

/** The car's colours, from photos of the car. The ids are the extension's (Destroyer05.COLOURS). */
private val PAINTS = mapOf(
    "cosmos_black" to Paint(
        edge = Color(0xFF26282E), side = Color(0xFF08090B), middle = Color(0xFF030304), sideAt = 0.12f,
        mirrors = Color(0xFF0B0C0F), outline = Color(0xFF5B606B), glass = Color(0xFF5F6B80) to Color(0xFF39424F),
        shine = Color(0xFFDCE6F5), shineAlpha = 0.16f, headlights = Color(0xFFFFF3C4),
    ),
    "arctic_white" to Paint(
        edge = Color(0xFFD3D8DF), side = Color(0xFFF3F5F8), middle = Color(0xFFFFFFFF), sideAt = 0.14f,
        mirrors = Color(0xFFE4E7EC), outline = Color(0xFFAEB5C0), glass = Color(0xFF3B4A63) to Color(0xFF1C2638),
        shine = Color(0xFFC9D2DE), shineAlpha = 0.12f, headlights = Color(0xFFFFC02E),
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

// The drawing is WIDTH x HEIGHT, the car itself starting at TOP: above it, the headlights' light.
private const val WIDTH = 140f
private const val HEIGHT = 310f
private const val TOP = 54f
internal const val DESTROYER_05_ASPECT = WIDTH / HEIGHT

/** Where the axles are in the drawing, from its top (0) to its bottom (1). */
internal const val FRONT_AXLE = (48f + TOP) / HEIGHT
internal const val REAR_AXLE = (191f + TOP) / HEIGHT

private fun path(data: String): Path = PathParser().parsePathString(data).toPath()

private val MIRRORS = path("M117 78 C123 75 131 78 131.5 85 C131 90 125 90.5 117 89Z M23 78 C17 75 9 78 8.5 85 C9 90 15 90.5 23 89Z")
private val BODY = path("M70 0 C86 0 97 2 103 9 C112 17 119 28 120.5 46 C121 60 119.8 70 119.8 80 L119.8 133 C119.8 160 121 180 121 196 C120.5 214 118.5 226 115 238 C112 246 108 248.5 103 249.5 C94 252 84 253.4 70 253.4 C56 253.4 46 252 37 249.5 C32 248.5 28 246 25 238 C21.5 226 19.5 214 19 196 C19 180 20.2 160 20.2 133 L20.2 80 C20.2 70 19 60 19.5 46 C21 28 28 17 37 9 C43 2 54 0 70 0Z")
private val HOOD_SHINE = path("M44 13 C35 25 31 42 30.5 58 C35 55.5 40 54 45 53 C45 38 47 24 53 10 C49 10.5 46.5 11.5 44 13Z")
private val WINDOWS = path("M70 58 C90 58 104 61 111 69 C113 90 114 110 114 140 C114 172 113 200 108 224 C98 232 86 234 70 234 C54 234 42 232 32 224 C27 200 26 172 26 140 C26 110 27 90 29 69 C36 61 50 58 70 58Z")
private val WINDSHIELD_SHINE = path("M41 74 C48 68 57 65 66 64 L56 96 C51 96.3 48 96.6 45.5 97Z")
private val ROOF = path("M70 100 C84 100 94 101 99.5 103 C103 121 103 176 99.5 193 C94 195 84 196 70 196 C56 196 46 195 40.5 193 C37 176 37 121 40.5 103 C46 101 56 100 70 100Z")
/** The front (A) pillars, in the paint. */
private val FRONT_PILLARS = path("M30 66 L42 105 M110 66 L98 105")
/** Per side (left, right): the rear (C) pillar (a line) and the middle (B) pillar between the doors (a block). */
private val PILLARS = listOf(path("M33 227 L42 190"), path("M107 227 L98 190"))
private val B_PILLARS = listOf(path("M24 141.5 H42 V151 H24Z"), path("M98 141.5 H116 V151 H98Z"))
/** With the doors closed the middle and rear pillars are black, as on the real car; a side's open door shows them in the paint. */
private val PILLAR_BLACK = Color(0xFF060709)
private val SUNROOF = path("M55 113 L85 113 Q91 113 91 119 L91 132 Q91 138 85 138 L55 138 Q49 138 49 132 L49 119 Q49 113 55 113Z")
private val HEADLIGHTS = path("M112.5 27 C110 16 102 8.5 91 4.5 C92.5 11 100 14.5 104.5 22 C107.5 27.5 112 32 112.5 27Z M27.5 27 C30 16 38 8.5 49 4.5 C47.5 11 40 14.5 35.5 22 C32.5 27.5 28 32 27.5 27Z")
private val REAR_LIGHT = path("M70 246 C63 246 56.5 245.5 50 244.6 C41 243.35 34 240.3 29 236.6 C33 242.6 41 246.55 50 247.8 C56.5 248.7 63 249.2 70 249.2 C77 249.2 83.5 248.7 90 247.8 C99 246.55 107 242.6 111 236.6 C106 240.3 99 243.35 90 244.6 C83.5 245.5 77 246 70 246Z")

private val HOOD = path("M70 4 C84 4 92 6 98 11 C106 19 111 32 111.5 60 C101 53 88 51 70 51 C52 51 39 53 28.5 60 C29 32 34 19 42 11 C48 6 56 4 70 4Z")
private val TRUNK = path("M34 229 C44 235 56 237 70 237 C84 237 96 235 106 229 L109 238 C104 244 96 247 70 247 C44 247 36 244 31 238Z")

/** A side door, on the left: from its hinge at [top] back to [bottom], as seen from above. The right ones are mirrored. */
private class Door(val top: Float, val bottom: Float)
private val FRONT_DOOR = Door(86f, 142f)
private val REAR_DOOR = Door(149f, 183f)
private const val DOOR_SIDE = 19.5f
private const val DOOR_ANGLE = 28f

/** What is seen where a door was, and the edge that makes an open one stand out on every paint. */
private val INSIDE = Color(0xFF3B3E47)
private val OPEN_EDGE = Color(0xFFFF8F3A)

/** The headlights when they are off. */
private val HEADLIGHTS_OFF = Color(0xFF8A93A1)

/**
 * [lights]: what the car reports, 1 = on: parking lights, low beam, high beam; null (nothing reported) draws them off.
 * The parking lights light the lamps only, the beams also the road.
 * [doors]: 1 = open: left front, right front, left rear, right rear, hood, trunk. They swing open and shut. At this angle and
 * length the side doors stay clear of the tyres' numbers beside the drawing.
 */
@Composable
internal fun Destroyer05Drawing(colour: String?, sunroof: Boolean, dark: Boolean, lights: List<Int>?, doors: List<Int>?, modifier: Modifier) {
    val open = List(6) { i ->
        animateFloatAsState(if (doors?.getOrNull(i) == 1) 1f else 0f, spring(0.75f, Spring.StiffnessLow), label = "door")
    }
    val beam by animateFloatAsState(if (lights != null && lights.drop(1).any { it == 1 }) 1f else 0f, label = "beam")
    val lamps by animateFloatAsState(if (lights != null && lights.any { it == 1 }) 1f else 0f, label = "lamps")
    val paint = paint(colour)
    val tyre = if (dark) Color(0xFF0C0D10) else Color(0xFF33343C)
    val light = ImageBitmap.imageResource(R.drawable.headlights)   // drawn by prebuilt/livecards/headlights.py
    Canvas(modifier) {
        val scale = size.height / HEIGHT
        val body = Brush.horizontalGradient(
            0f to paint.edge, paint.sideAt to paint.side, 0.5f to paint.middle, 1 - paint.sideAt to paint.side,
            1f to paint.edge, startX = 19f, endX = 121f,
        )
        fun glass(from: Float, to: Float) = Brush.verticalGradient(listOf(paint.glass.first, paint.glass.second), from, to)
        withTransform({
            scale(scale, scale, Offset.Zero)
            translate(0f, TOP)
        }) {
            for (y in floatArrayOf(30f, 173f)) for (x in floatArrayOf(16f, 111f)) {
                drawRoundRect(tyre, Offset(x, y), Size(13f, 36f), CornerRadius(4.5f))
            }
            for ((part, brush) in listOf(MIRRORS to Brush.linearGradient(listOf(paint.mirrors, paint.mirrors)), BODY to body)) {
                drawPath(part, brush)
                if (paint.outline != null) drawPath(part, paint.outline, style = Stroke(1.2f))
            }
            drawPath(HOOD_SHINE, Brush.verticalGradient(
                listOf(paint.shine.copy(alpha = paint.shineAlpha), paint.shine.copy(alpha = paint.shineAlpha * 0.12f)), 10f, 58f,
            ))
            drawPath(WINDOWS, glass(58f, 234f))
            drawPath(WINDSHIELD_SHINE, Color.White, alpha = 0.04f)
            drawPath(ROOF, body)
            drawPath(FRONT_PILLARS, paint.side, style = Stroke(5f, cap = StrokeCap.Round))
            for (side in 0..1) {
                val shown = maxOf(open[side].value, open[side + 2].value).coerceIn(0f, 1f)
                val pillar = lerp(PILLAR_BLACK, paint.side, shown)
                drawPath(PILLARS[side], pillar, style = Stroke(5f, cap = StrokeCap.Round))
                drawPath(B_PILLARS[side], pillar)
            }
            if (sunroof) drawPath(SUNROOF, glass(113f, 138f))
            for ((i, door) in listOf(FRONT_DOOR, FRONT_DOOR, REAR_DOOR, REAR_DOOR).withIndex()) {
                val by = open[i].value
                if (by > 0.001f) scale(if (i % 2 == 0) 1f else -1f, 1f, Offset(WIDTH / 2, 0f)) { sideDoor(door, by, body, glass(door.top, door.bottom)) }
            }
            lid(HOOD, 56f, open[4].value, body)
            lid(TRUNK, 232f, open[5].value, body)
            drawImage(light, dstOffset = IntOffset(0, -TOP.toInt()), dstSize = IntSize(WIDTH.toInt(), 90), alpha = beam)
            drawPath(HEADLIGHTS, lerp(HEADLIGHTS_OFF, paint.headlights, lamps))
            drawPath(REAR_LIGHT, Color(0xFFE0443E))
        }
    }
}

/** A left door, open [by] 0..1, turned about its front end. */
private fun DrawScope.sideDoor(door: Door, by: Float, body: Brush, glass: Brush) {
    val length = door.bottom - door.top
    val edge = by.coerceIn(0f, 1f)
    drawRoundRect(INSIDE, Offset(DOOR_SIDE, door.top), Size(7f, length), CornerRadius(2f), alpha = edge)
    rotate(DOOR_ANGLE * by, Offset(DOOR_SIDE + 2f, door.top)) {
        val at = Offset(DOOR_SIDE, door.top)
        drawRoundRect(body, at, Size(6.5f, length), CornerRadius(2.5f))
        drawRoundRect(glass, Offset(DOOR_SIDE + 3.2f, door.top + 8f), Size(2f, length - 12f), CornerRadius(1f))
        drawRoundRect(OPEN_EDGE, at, Size(6.5f, length), CornerRadius(2.5f), alpha = edge, style = Stroke(1.8f))
    }
}

/** The hood or the trunk lid, open [by] 0..1: from above, one standing up looks shorter, towards its [hinge]. */
private fun DrawScope.lid(shape: Path, hinge: Float, by: Float, body: Brush) {
    if (by <= 0.001f) return
    val edge = by.coerceIn(0f, 1f)
    drawPath(shape, INSIDE, alpha = edge)
    drawPath(shape, OPEN_EDGE, alpha = edge, style = Stroke(1.2f))
    scale(1f + 0.05f * by, 1f - 0.62f * by, Offset(WIDTH / 2, hinge)) {
        drawPath(shape, body)
        drawPath(shape, OPEN_EDGE, alpha = edge, style = Stroke(1.8f))
    }
}
