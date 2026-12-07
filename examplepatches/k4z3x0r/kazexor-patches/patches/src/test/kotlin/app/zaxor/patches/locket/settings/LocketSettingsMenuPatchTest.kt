// patches/src/test/kotlin/app/zaxor/patches/locket/settings/LocketSettingsMenuPatchTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit tests for LocketSettingsMenuPatch

package app.zaxor.patches.locket.settings

import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class LocketSettingsMenuPatchTest {
    @Test
    fun `patch metadata, options, compatibility, and spoof dependency are configured properly`() {
        assertEquals("Settings menu", locketSettingsMenuPatch.name)
        assertTrue(locketSettingsMenuPatch.default)
        assertEquals(1, locketSettingsMenuPatch.compatibility?.size)
        assertEquals("com.locket.Locket", locketSettingsMenuPatch.compatibility?.single()?.packageName)
        assertTrue(spoofFirebaseCertPatch in locketSettingsMenuPatch.dependencies)

        val logModeOpt = locketSettingsMenuPatch.options["defaultLogMode"]
        assertEquals("standard", logModeOpt.default)
        assertTrue(logModeOpt.required)
    }
}
