// patches/src/test/kotlin/app/zaxor/patches/locket/gold/LocketGoldRingPatchTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit tests for LocketGoldRingPatch

package app.zaxor.patches.locket.gold

import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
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
        assertTrue(spoofFirebaseCertPatch in locketGoldRingPatch.dependencies)
        assertTrue(locketSettingsMenuPatch in locketGoldRingPatch.dependencies)
        assertTrue(locketGoldRingPatch.description?.contains("Toggle in Settings: Restart") == true)
    }
}
