// patches/src/test/kotlin/app/zaxor/patches/locket/privacy/ScreenshotPrivacyPatchTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit tests for ScreenshotPrivacyPatch

package app.zaxor.patches.locket.privacy

import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ScreenshotPrivacyPatchTest {
    @Test
    fun `patch metadata, default enabled state, and dependencies are configured properly`() {
        assertEquals("Screenshot & recording privacy", screenshotPrivacyPatch.name)
        assertTrue(screenshotPrivacyPatch.default)
        assertEquals("com.locket.Locket", screenshotPrivacyPatch.compatibility?.single()?.packageName)
        assertTrue(spoofFirebaseCertPatch in screenshotPrivacyPatch.dependencies)
        assertTrue(locketSettingsMenuPatch in screenshotPrivacyPatch.dependencies)
        assertTrue(screenshotPrivacyPatch.description?.contains("Toggle in Settings: Live") == true)
    }
}
