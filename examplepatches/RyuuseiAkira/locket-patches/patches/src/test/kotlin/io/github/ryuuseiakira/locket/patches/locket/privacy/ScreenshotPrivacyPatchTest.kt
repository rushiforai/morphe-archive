// patches/src/test/kotlin/io/github/ryuuseiakira/locket/patches/locket/privacy/ScreenshotPrivacyPatchTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit tests for ScreenshotPrivacyPatch

package io.github.ryuuseiakira.locket.patches.locket.privacy

import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ScreenshotPrivacyPatchTest {
    @Test
    fun `patch metadata, default enabled state, and dependencies are configured properly`() {
        assertEquals("Screenshot & recording privacy", screenshotPrivacyPatch.name)
        assertTrue(screenshotPrivacyPatch.default)
        assertEquals("com.locket.Locket", screenshotPrivacyPatch.compatibility?.single()?.packageName)
        assertTrue(spoofSignaturePatch in screenshotPrivacyPatch.dependencies)
        assertTrue(locketSettingsMenuPatch in screenshotPrivacyPatch.dependencies)
        assertTrue(screenshotPrivacyPatch.description?.contains("Toggle in Settings: Live") == true)
    }
}
