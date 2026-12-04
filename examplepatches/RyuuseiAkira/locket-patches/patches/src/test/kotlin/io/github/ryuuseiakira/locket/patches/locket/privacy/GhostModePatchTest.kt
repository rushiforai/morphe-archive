// patches/src/test/kotlin/io/github/ryuuseiakira/locket/patches/locket/privacy/GhostModePatchTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit tests for GhostModePatch

package io.github.ryuuseiakira.locket.patches.locket.privacy

import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class GhostModePatchTest {
    @Test
    fun `patch metadata, default enabled state, and dependencies are configured properly`() {
        assertEquals("Ghost mode", ghostModePatch.name)
        assertTrue(ghostModePatch.default)
        assertEquals(1, ghostModePatch.compatibility?.size)
        assertEquals("com.locket.Locket", ghostModePatch.compatibility?.single()?.packageName)
        assertTrue(spoofSignaturePatch in ghostModePatch.dependencies)
        assertTrue(locketSettingsMenuPatch in ghostModePatch.dependencies)
        assertTrue(ghostModePatch.description?.contains("Toggle in Settings: Restart") == true)
    }
}
