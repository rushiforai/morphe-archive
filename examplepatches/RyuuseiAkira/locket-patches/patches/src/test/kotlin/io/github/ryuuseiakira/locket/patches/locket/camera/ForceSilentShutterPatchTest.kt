// patches/src/test/kotlin/io/github/ryuuseiakira/locket/patches/locket/camera/ForceSilentShutterPatchTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit tests for ForceSilentShutterPatch

package io.github.ryuuseiakira.locket.patches.locket.camera

import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ForceSilentShutterPatchTest {
    @Test
    fun `patch metadata, defaults, and dependencies are configured properly`() {
        assertEquals("Force-silent shutter", forceSilentShutterPatch.name)
        assertTrue(forceSilentShutterPatch.default)
        assertEquals("com.locket.Locket", forceSilentShutterPatch.compatibility?.single()?.packageName)
        assertTrue(spoofSignaturePatch in forceSilentShutterPatch.dependencies)
        assertTrue(locketSettingsMenuPatch in forceSilentShutterPatch.dependencies)
    }
}
