package app.fxaccent.patches.firefox.accent

import kotlin.math.atan2
import kotlin.math.cbrt
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * A color in OKLCH: perceptual lightness [l] (0..1), chroma [c] and hue [h] in degrees.
 *
 * OKLCH is used because changing only the hue and chroma of a color keeps its perceived
 * lightness, so the contrast between the tones of the Firefox palette stays as designed.
 */
internal data class OkLch(val l: Double, val c: Double, val h: Double) {

    /** The color as sRGB, or null if it is outside the sRGB gamut. */
    fun toRgbOrNull(): Int? {
        val (r, g, b) = toLinearRgb()
        val eps = 1e-4
        if (r < -eps || g < -eps || b < -eps || r > 1 + eps || g > 1 + eps || b > 1 + eps) return null
        return (channel(r) shl 16) or (channel(g) shl 8) or channel(b)
    }

    private fun toLinearRgb(): Triple<Double, Double, Double> {
        val hr = Math.toRadians(h)
        val a = c * cos(hr)
        val b = c * sin(hr)

        val l1 = (l + 0.3963377774 * a + 0.2158037573 * b).pow(3)
        val m1 = (l - 0.1055613458 * a - 0.0638541728 * b).pow(3)
        val s1 = (l - 0.0894841775 * a - 1.2914855480 * b).pow(3)

        return Triple(
            4.0767416621 * l1 - 3.3077115913 * m1 + 0.2309699292 * s1,
            -1.2684380046 * l1 + 2.6097574011 * m1 - 0.3413193965 * s1,
            -0.0041960863 * l1 - 0.7034186147 * m1 + 1.7076147010 * s1,
        )
    }

    companion object {
        /** @param rgb 0xRRGGBB, alpha is ignored. */
        fun fromRgb(rgb: Int): OkLch {
            val r = linear((rgb shr 16) and 0xFF)
            val g = linear((rgb shr 8) and 0xFF)
            val b = linear(rgb and 0xFF)

            val l1 = cbrt(0.4122214708 * r + 0.5363325363 * g + 0.0514459929 * b)
            val m1 = cbrt(0.2119034982 * r + 0.6806995451 * g + 0.1073969566 * b)
            val s1 = cbrt(0.0883024619 * r + 0.2817188376 * g + 0.6299787005 * b)

            val okL = 0.2104542553 * l1 + 0.7936177850 * m1 - 0.0040720468 * s1
            val okA = 1.9779984951 * l1 - 2.4285922050 * m1 + 0.4505937099 * s1
            val okB = 0.0259040371 * l1 + 0.7827717662 * m1 - 0.8086757660 * s1

            val hue = Math.toDegrees(atan2(okB, okA)).let { if (it < 0) it + 360 else it }
            return OkLch(okL, sqrt(okA * okA + okB * okB), hue)
        }

        /** The largest chroma that still fits in sRGB for a lightness and hue. */
        fun maxChroma(l: Double, h: Double): Double {
            var low = 0.0
            var high = 0.5
            repeat(30) {
                val mid = (low + high) / 2
                if (OkLch(l, mid, h).toRgbOrNull() != null) low = mid else high = mid
            }
            return low
        }

        private fun linear(channel: Int): Double {
            val c = channel / 255.0
            return if (c <= 0.04045) c / 12.92 else ((c + 0.055) / 1.055).pow(2.4)
        }

        private fun channel(linear: Double): Int {
            val c = linear.coerceIn(0.0, 1.0)
            val srgb = if (c <= 0.0031308) 12.92 * c else 1.055 * c.pow(1 / 2.4) - 0.055
            return (srgb * 255).roundToInt().coerceIn(0, 255)
        }
    }
}
