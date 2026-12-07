// patches/src/test/kotlin/app/zaxor/patches/locket/ui/BackgroundBlurPatchTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit tests for BackgroundBlurPatch

package app.zaxor.patches.locket.ui

import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class BackgroundBlurPatchTest {
    @Test
    fun `patch metadata, default enabled state, and dependencies are configured properly`() {
        assertEquals("Frosted background blur", backgroundBlurPatch.name)
        assertTrue(backgroundBlurPatch.default)
        assertEquals(1, backgroundBlurPatch.compatibility?.size)
        assertEquals("com.locket.Locket", backgroundBlurPatch.compatibility?.single()?.packageName)
        assertTrue(spoofFirebaseCertPatch in backgroundBlurPatch.dependencies)
        assertTrue(locketSettingsMenuPatch in backgroundBlurPatch.dependencies)
        assertTrue(backgroundBlurPatch.description?.contains("Toggle in Settings: Restart") == true)
    }
}
