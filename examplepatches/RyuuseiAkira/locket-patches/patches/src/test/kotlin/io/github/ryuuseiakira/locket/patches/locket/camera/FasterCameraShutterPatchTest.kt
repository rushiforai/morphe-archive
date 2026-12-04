// patches/src/test/kotlin/io/github/ryuuseiakira/locket/patches/locket/camera/FasterCameraShutterPatchTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit tests for FasterCameraShutterPatch

package io.github.ryuuseiakira.locket.patches.locket.camera

import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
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
        assertTrue(spoofSignaturePatch in fasterCameraShutterPatch.dependencies)
        assertTrue(locketSettingsMenuPatch in fasterCameraShutterPatch.dependencies)
        assertTrue(fasterCameraShutterPatch.description?.lowercase()?.contains("quality") == true)
    }
}
