/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-04.
 */

package app.morphe.patches.youtube.player.seekbar

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SmoothSeekbarVersionGateTest {
    @Test
    fun supportsOnlyTheTracedVersions() {
        listOf("20.05.46", "21.13.164", "21.39.525", "21.45.90", "21.49.128").forEach {
            assertTrue(it, isSmoothSeekbarVersionSupported(it))
        }
    }

    @Test
    fun rejectsNeighbouringAndMissingVersions() {
        listOf("20.05.45", "21.13.163", "21.13.1640", "21.39.52", "21.45.9", "21.45.91", "21.49.127", "21.49.1280", "",
            " 21.39.525")
            .forEach { assertFalse(it, isSmoothSeekbarVersionSupported(it)) }
        assertFalse(isSmoothSeekbarVersionSupported(null))
    }
}
