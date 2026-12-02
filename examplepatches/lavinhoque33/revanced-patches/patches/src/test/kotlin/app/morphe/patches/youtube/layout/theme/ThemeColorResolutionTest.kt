/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-01.
 */
package app.morphe.patches.youtube.layout.theme

import app.morphe.patcher.patch.PatchException
import org.junit.Assert.assertEquals
import org.junit.Test

class ThemeColorResolutionTest {
    private val declaredColors = mapOf(
        "yt_black3" to "@color/yt_ref_color_constants_baseline_black_black3",
        "yt_ref_color_constants_baseline_black_black3" to "#FF0F0F0F",
        "loop_a" to "@color/loop_b",
        "loop_b" to "@color/loop_a",
    )

    @Test
    fun resolvesAReferenceChainToTheColorItStandsFor() {
        // 'yt_black3' is replaced by the theme, so an option left as '@color/yt_black3' would refer to itself.
        assertEquals("#FF0F0F0F", resolveColorValue("@color/yt_black3", declaredColors))
    }

    @Test
    fun keepsColorsThatAreNotReferencesToTheApp() {
        assertEquals("#FFE6E9EF", resolveColorValue("#FFE6E9EF", declaredColors))
        assertEquals(
            "@android:color/system_neutral1_900",
            resolveColorValue("@android:color/system_neutral1_900", declaredColors),
        )
    }

    @Test
    fun keepsAReferenceToAColorTheAppDoesNotDeclare() {
        assertEquals("@color/missing", resolveColorValue("@color/missing", declaredColors))
    }

    @Test(expected = PatchException::class)
    fun rejectsReferencesThatLoop() {
        resolveColorValue("@color/loop_a", declaredColors)
    }
}
