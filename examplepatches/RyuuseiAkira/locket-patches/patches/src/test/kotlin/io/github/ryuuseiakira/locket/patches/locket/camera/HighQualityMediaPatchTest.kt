// patches/src/test/kotlin/io/github/ryuuseiakira/locket/patches/locket/camera/HighQualityMediaPatchTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit tests for HighQualityMediaPatch

package io.github.ryuuseiakira.locket.patches.locket.camera

import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class HighQualityMediaPatchTest {
    @Test
    fun `patch metadata, defaults, dependencies, and options are configured properly`() {
        assertEquals("High-quality media & JPEG uploads", highQualityMediaPatch.name)
        assertTrue(highQualityMediaPatch.default)
        assertEquals("com.locket.Locket", highQualityMediaPatch.compatibility?.single()?.packageName)
        assertTrue(spoofSignaturePatch in highQualityMediaPatch.dependencies)
        assertTrue(locketSettingsMenuPatch in highQualityMediaPatch.dependencies)
        assertTrue(highQualityMediaPatch.description?.contains("JPEG") == true)
        assertEquals(
            setOf("imageUploadSizePx", "imageUploadQualityPercent", "videoResolutionPx", "maxRecordingSeconds"),
            highQualityMediaPatch.options.keys,
        )
        assertEquals(1440, highQualityMediaPatch.options["imageUploadSizePx"]?.default)
        assertEquals(92, highQualityMediaPatch.options["imageUploadQualityPercent"]?.default)
        assertEquals(1080, highQualityMediaPatch.options["videoResolutionPx"]?.default)
        assertEquals(15, highQualityMediaPatch.options["maxRecordingSeconds"]?.default)
    }
}
