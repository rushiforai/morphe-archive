// patches/src/test/kotlin/io/github/ryuuseiakira/locket/patches/locket/camera/UnlimitedCaptionsPatchTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit tests for UnlimitedCaptionsPatch

package io.github.ryuuseiakira.locket.patches.locket.camera

import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class UnlimitedCaptionsPatchTest {
    @Test
    fun `patch metadata, defaults, dependencies, and options are configured properly`() {
        assertEquals("Unlimited captions", unlimitedCaptionsPatch.name)
        assertTrue(unlimitedCaptionsPatch.default)
        assertEquals("com.locket.Locket", unlimitedCaptionsPatch.compatibility?.single()?.packageName)
        assertTrue(spoofSignaturePatch in unlimitedCaptionsPatch.dependencies)
        assertTrue(locketSettingsMenuPatch in unlimitedCaptionsPatch.dependencies)
        assertEquals(
            setOf("maxLines", "maxMultilineChars", "maxSingleLineChars", "uncapHistoryLines"),
            unlimitedCaptionsPatch.options.keys,
        )
        assertEquals(12, unlimitedCaptionsPatch.options["maxLines"]?.default)
        assertEquals(1000, unlimitedCaptionsPatch.options["maxMultilineChars"]?.default)
        assertEquals(240, unlimitedCaptionsPatch.options["maxSingleLineChars"]?.default)
        assertEquals(true, unlimitedCaptionsPatch.options["uncapHistoryLines"]?.default)
    }
}
