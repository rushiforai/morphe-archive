// patches/src/test/kotlin/io/github/ryuuseiakira/locket/patches/locket/ui/DisplayAndFeedbackPatchTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit tests for consolidated DisplayAndFeedbackPatch

package io.github.ryuuseiakira.locket.patches.locket.ui

import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class DisplayAndFeedbackPatchTest {
    @Test
    fun `patch metadata, category, options, default enabled state, and dependencies are configured properly`() {
        assertEquals("Display, blur & haptics", displayAndFeedbackPatch.name)
        assertEquals(Constants.CATEGORY_APPEARANCE, displayAndFeedbackPatch.category)
        assertTrue(displayAndFeedbackPatch.default)
        assertEquals(1, displayAndFeedbackPatch.compatibility?.size)
        assertEquals("com.locket.Locket", displayAndFeedbackPatch.compatibility?.single()?.packageName)
        assertTrue(spoofSignaturePatch in displayAndFeedbackPatch.dependencies)
        assertTrue(locketSettingsMenuPatch in displayAndFeedbackPatch.dependencies)
        assertTrue(displayAndFeedbackPatch.description?.contains("Toggle in Settings:") == true)
        assertTrue(displayAndFeedbackPatch.description?.contains("Restart") == true)

        assertEquals(setOf("refreshMode", "flashListGallery"), displayAndFeedbackPatch.options.keys)
        val refreshOption = checkNotNull(displayAndFeedbackPatch.options["refreshMode"])
        assertEquals("max", refreshOption.default)
        assertEquals(setOf("max", "120", "90", "system"), ALLOWED_HIGH_REFRESH_RATE_MODES)
        assertEquals(setOf("max", "120", "90", "system"), refreshOption.values?.values?.toSet())
        assertEquals(true, displayAndFeedbackPatch.options["flashListGallery"]?.default)
    }
}
