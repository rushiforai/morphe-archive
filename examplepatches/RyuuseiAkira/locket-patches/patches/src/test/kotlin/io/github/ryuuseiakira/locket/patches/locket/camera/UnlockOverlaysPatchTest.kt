// patches/src/test/kotlin/io/github/ryuuseiakira/locket/patches/locket/camera/UnlockOverlaysPatchTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit tests for UnlockOverlaysPatch

package io.github.ryuuseiakira.locket.patches.locket.camera

import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class UnlockOverlaysPatchTest {
    @Test
    fun `patch metadata, default enabled state, and dependencies are configured properly`() {
        assertEquals("Unlock all caption overlays", unlockOverlaysPatch.name)
        assertEquals(Constants.CATEGORY_CAPTIONS, unlockOverlaysPatch.category)
        assertTrue(unlockOverlaysPatch.default)
        assertEquals("com.locket.Locket", unlockOverlaysPatch.compatibility?.single()?.packageName)
        assertTrue(spoofSignaturePatch in unlockOverlaysPatch.dependencies)
        assertTrue(locketSettingsMenuPatch in unlockOverlaysPatch.dependencies)
        assertTrue(unlockOverlaysPatch.description?.contains("Toggle in Settings: Restart") == true)
        assertEquals(setOf("customCaptionPresets", "customPresets"), unlockOverlaysPatch.options.keys)
        assertEquals(true, unlockOverlaysPatch.options["customCaptionPresets"]?.default)
        assertEquals("", unlockOverlaysPatch.options["customPresets"]?.default)
    }
}
