// patches/src/test/kotlin/io/github/ryuuseiakira/locket/patches/locket/camera/CameraGridOverlayPatchTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit tests for CameraGridOverlayPatch

package io.github.ryuuseiakira.locket.patches.locket.camera

import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CameraGridOverlayPatchTest {
    @Test
    fun `patch metadata, defaults, options, and dependencies are configured properly`() {
        assertEquals("Camera grid overlay", cameraGridOverlayPatch.name)
        assertTrue(cameraGridOverlayPatch.default)
        assertEquals("com.locket.Locket", cameraGridOverlayPatch.compatibility?.single()?.packageName)
        assertTrue(spoofSignaturePatch in cameraGridOverlayPatch.dependencies)
        assertTrue(locketSettingsMenuPatch in cameraGridOverlayPatch.dependencies)
        assertEquals("thirds", cameraGridOverlayPatch.options["gridStyle"]?.default)
        assertEquals(40, cameraGridOverlayPatch.options["gridOpacityPct"]?.default)
        assertEquals(true, cameraGridOverlayPatch.options["showQuickToggle"]?.default)
    }
}
