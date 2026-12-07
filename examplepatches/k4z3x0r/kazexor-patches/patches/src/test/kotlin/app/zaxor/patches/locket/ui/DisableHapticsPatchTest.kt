// patches/src/test/kotlin/app/zaxor/patches/locket/ui/DisableHapticsPatchTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit tests for DisableHapticsPatch

package app.zaxor.patches.locket.ui

import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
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
        assertTrue(spoofFirebaseCertPatch in disableHapticsPatch.dependencies)
        assertTrue(locketSettingsMenuPatch in disableHapticsPatch.dependencies)
        assertTrue(disableHapticsPatch.description?.contains("Toggle in Settings: Restart") == true)
    }
}
