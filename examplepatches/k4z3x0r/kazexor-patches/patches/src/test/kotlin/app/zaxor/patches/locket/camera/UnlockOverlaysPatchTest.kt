// patches/src/test/kotlin/app/zaxor/patches/locket/camera/UnlockOverlaysPatchTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit tests for UnlockOverlaysPatch

package app.zaxor.patches.locket.camera

import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class UnlockOverlaysPatchTest {
    @Test
    fun `patch metadata, default enabled state, and dependencies are configured properly`() {
        assertEquals("Unlock all caption overlays", unlockOverlaysPatch.name)
        assertTrue(unlockOverlaysPatch.default)
        assertEquals("com.locket.Locket", unlockOverlaysPatch.compatibility?.single()?.packageName)
        assertTrue(spoofFirebaseCertPatch in unlockOverlaysPatch.dependencies)
        assertTrue(locketSettingsMenuPatch in unlockOverlaysPatch.dependencies)
        assertTrue(unlockOverlaysPatch.description?.contains("Toggle in Settings: Restart") == true)
    }
}
