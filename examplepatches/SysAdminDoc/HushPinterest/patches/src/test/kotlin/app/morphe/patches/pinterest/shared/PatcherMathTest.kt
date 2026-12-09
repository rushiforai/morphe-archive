/*
 * Forked from https://github.com/SysAdminDoc/Hushfacebook at 16e3b7c (GPL-3.0),
 * modified for HushPinterest (Pinterest), 2026.
 *
 * Copyright 2026 Hushfacebook contributors
 * https://github.com/SysAdminDoc/Hushfacebook
 */
package app.morphe.patches.pinterest.shared

import app.morphe.patches.pinterest.ui.LOGO_MAX_SIDE
import app.morphe.patches.pinterest.ui.logoInsets
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * PatcherMath (Hushfacebook issue 685) gives what java.lang.Math gives on a JVM that gets it right,
 * over the ranges the patches feed it: here the custom splash logo's diagonal and the inset
 * percentages it writes.
 */
class PatcherMathTest {
    private fun assertClose(what: String, expected: Double, actual: Double, relative: Double = 1e-14) {
        val error = Math.abs(expected - actual)
        assertTrue("$what: $actual, Math gives $expected", error <= relative * Math.max(1.0, Math.abs(expected)))
    }

    /** Picture sides the splash logo takes: tiny, odd, common and the largest it keeps. */
    private val logoSides = listOf(1, 2, 3, 7, 17, 100, 192, 200, 256, 300, 400, 512, 640, 1000, 1024, 1080, 1920, LOGO_MAX_SIDE)

    @Test
    fun `sqrt matches Math sqrt on every logo diagonal`() {
        for (width in logoSides) {
            for (height in logoSides) {
                val square = width.toDouble() * width + height.toDouble() * height
                assertClose("sqrt($square)", Math.sqrt(square), PatcherMath.sqrt(square))
            }
        }
        // Every side up to the cap, as a square and against a one-pixel strip.
        for (side in 1..LOGO_MAX_SIDE) {
            val square = 2.0 * side * side
            assertClose("sqrt($square)", Math.sqrt(square), PatcherMath.sqrt(square))
            val strip = side.toDouble() * side + 1.0
            assertClose("sqrt($strip)", Math.sqrt(strip), PatcherMath.sqrt(strip))
        }
    }

    @Test
    fun `the logo insets print as the old format string printed them`() {
        for (width in logoSides) {
            for (height in logoSides) {
                for (round in listOf(false, true)) {
                    val (x, y) = logoInsets(width, height, round)
                    for (inset in listOf(x, y)) {
                        assertEquals(
                            "$width by $height, round $round",
                            String.format(Locale.US, "%.4f", inset * 100),
                            PatcherMath.fixed(inset * 100, 4),
                        )
                    }
                }
            }
        }
    }

    @Test
    fun `pow matches Math pow on both sRGB transfer curves`() {
        for (channel in 0..255) {
            val c = channel / 255.0
            val base = (c + 0.055) / 1.055
            assertClose("pow($base, 2.4)", Math.pow(base, 2.4), PatcherMath.pow(base, 2.4))
        }
        var linear = 0.0031308
        while (linear <= 1.0) {
            assertClose("pow($linear, 1/2.4)", Math.pow(linear, 1 / 2.4), PatcherMath.pow(linear, 1 / 2.4))
            linear += 0.0007
        }
    }

    @Test
    fun `pow refuses a base it can't take`() {
        for (base in listOf(0.0, -0.5)) {
            val refused = runCatching { PatcherMath.pow(base, 2.4) }.exceptionOrNull()
            assertTrue("pow($base) answered", refused is IllegalArgumentException)
        }
    }

    @Test
    fun `roots and hypot match Math`() {
        var x = 1e-6
        while (x < 1e6) {
            assertClose("cbrt($x)", Math.cbrt(x), PatcherMath.cbrt(x))
            assertClose("cbrt(-$x)", Math.cbrt(-x), PatcherMath.cbrt(-x))
            assertClose("sqrt($x)", Math.sqrt(x), PatcherMath.sqrt(x))
            assertClose("hypot($x, 3)", Math.hypot(x, 3.0), PatcherMath.hypot(x, 3.0))
            x *= 1.37
        }
        assertEquals(0.0, PatcherMath.cbrt(0.0), 0.0)
        assertEquals(0.0, PatcherMath.sqrt(0.0), 0.0)
        assertEquals(2.0, PatcherMath.cbrt(8.0), 0.0)
        assertEquals(12.0, PatcherMath.sqrt(144.0), 0.0)
        assertEquals(5.0, PatcherMath.hypot(3.0, 4.0), 0.0)
        assertTrue(PatcherMath.sqrt(-1.0).isNaN())
    }

    @Test
    fun `atan2 matches Math atan2 all the way round`() {
        for (degrees in -179..180) {
            for (radius in listOf(1e-3, 0.5, 2.0, 1e4)) {
                val angle = Math.toRadians(degrees.toDouble())
                val y = radius * Math.sin(angle)
                val x = radius * Math.cos(angle)
                assertClose("atan2($y, $x)", Math.atan2(y, x), PatcherMath.atan2(y, x))
            }
        }
        for ((y, x) in listOf(0.0 to 1.0, 1.0 to 0.0, 0.0 to -1.0, -1.0 to 0.0, 0.0 to 0.0, 1e-300 to 1.0, 1.0 to 1e-300)) {
            assertClose("atan2($y, $x)", Math.atan2(y, x), PatcherMath.atan2(y, x))
        }
        assertTrue(PatcherMath.atan2(Double.NaN, 1.0).isNaN())
    }

    @Test
    fun `abs matches Math abs`() {
        for (x in listOf(-3.7, -0.0, 0.0, 1e-300, -1e300, 2.5)) {
            assertEquals("abs($x)", Math.abs(x), PatcherMath.abs(x), 0.0)
        }
    }

    @Test
    fun `isFinite matches Double isFinite`() {
        val values = listOf(
            0.0, -0.0, 1.5, -2e300, Double.MAX_VALUE, -Double.MAX_VALUE, Double.MIN_VALUE,
            Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY,
        )
        for (x in values) {
            assertEquals("isFinite($x)", java.lang.Double.isFinite(x), PatcherMath.isFinite(x))
        }
    }

    @Test
    fun `fixed prints every alpha as the old format string did`() {
        for (alpha in 0..255) {
            val value = alpha / 255.0
            assertEquals("alpha $alpha", "%.4f".format(Locale.ROOT, value), PatcherMath.fixed(value, 4))
        }
    }
}
