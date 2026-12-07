// patches/src/test/kotlin/app/zaxor/patches/locket/camera/FasterCameraShutterPatchTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit tests for FasterCameraShutterPatch

package app.zaxor.patches.locket.camera

import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class FasterCameraShutterPatchTest {
    @Test
    fun `patch metadata, default enabled state, and dependencies are configured properly`() {
        assertEquals("Faster camera shutter", fasterCameraShutterPatch.name)
        assertTrue(fasterCameraShutterPatch.default)
        assertEquals(1, fasterCameraShutterPatch.compatibility?.size)
        assertEquals("com.locket.Locket", fasterCameraShutterPatch.compatibility?.single()?.packageName)
        assertTrue(spoofFirebaseCertPatch in fasterCameraShutterPatch.dependencies)
        assertTrue(locketSettingsMenuPatch in fasterCameraShutterPatch.dependencies)
        assertTrue(fasterCameraShutterPatch.description?.lowercase()?.contains("quality") == true)
    }
}
