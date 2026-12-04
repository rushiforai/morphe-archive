// patches/src/test/kotlin/io/github/ryuuseiakira/locket/patches/locket/gold/LocketGoldRingPatchTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit tests for LocketGoldRingPatch

package io.github.ryuuseiakira.locket.patches.locket.gold

import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class LocketGoldRingPatchTest {
    @Test
    fun `patch metadata, default enabled state, and dependencies are configured properly`() {
        assertEquals("Locket Gold ring & badge", locketGoldRingPatch.name)
        assertTrue(locketGoldRingPatch.default)
        assertEquals(1, locketGoldRingPatch.compatibility?.size)
        assertEquals("com.locket.Locket", locketGoldRingPatch.compatibility?.single()?.packageName)
        assertTrue(spoofSignaturePatch in locketGoldRingPatch.dependencies)
        assertTrue(locketSettingsMenuPatch in locketGoldRingPatch.dependencies)
        assertTrue(locketGoldRingPatch.description?.contains("Toggle in Settings: Restart") == true)
    }
}
