// patches/src/test/kotlin/app/zaxor/patches/locket/camera/CameraGridOverlayPatchTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit tests for CameraGridOverlayPatch

package app.zaxor.patches.locket.camera

import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CameraGridOverlayPatchTest {
    @Test
    fun `patch metadata, defaults, options, and dependencies are configured properly`() {
        assertEquals("Camera grid overlay", cameraGridOverlayPatch.name)
        assertTrue(cameraGridOverlayPatch.default)
        assertEquals("com.locket.Locket", cameraGridOverlayPatch.compatibility?.single()?.packageName)
        assertTrue(spoofFirebaseCertPatch in cameraGridOverlayPatch.dependencies)
        assertTrue(locketSettingsMenuPatch in cameraGridOverlayPatch.dependencies)
        assertEquals("thirds", cameraGridOverlayPatch.options["gridStyle"]?.default)
        assertEquals(40, cameraGridOverlayPatch.options["gridOpacityPct"]?.default)
        assertEquals(true, cameraGridOverlayPatch.options["showQuickToggle"]?.default)
    }
}
