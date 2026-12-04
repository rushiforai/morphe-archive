// patches/src/test/kotlin/io/github/ryuuseiakira/locket/patches/locket/ui/DisableHapticsPatchTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit tests for DisableHapticsPatch

package io.github.ryuuseiakira.locket.patches.locket.ui

import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class DisableHapticsPatchTest {
    @Test
    fun `patch metadata, default enabled state, and dependencies are configured properly`() {
        assertEquals("Disable haptic feedback", disableHapticsPatch.name)
        assertTrue(disableHapticsPatch.default)
        assertEquals(1, disableHapticsPatch.compatibility?.size)
        assertEquals("com.locket.Locket", disableHapticsPatch.compatibility?.single()?.packageName)
        assertTrue(spoofSignaturePatch in disableHapticsPatch.dependencies)
        assertTrue(locketSettingsMenuPatch in disableHapticsPatch.dependencies)
        assertTrue(disableHapticsPatch.description?.contains("Toggle in Settings: Restart") == true)
    }
}
