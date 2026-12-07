// patches/src/test/kotlin/app/zaxor/patches/locket/camera/HighQualityMediaPatchTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit tests for HighQualityMediaPatch

package app.zaxor.patches.locket.camera

import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class HighQualityMediaPatchTest {
    @Test
    fun `patch metadata, defaults, dependencies, and options are configured properly`() {
        assertEquals("High-quality media", highQualityMediaPatch.name)
        assertTrue(highQualityMediaPatch.default)
        assertEquals("com.locket.Locket", highQualityMediaPatch.compatibility?.single()?.packageName)
        assertTrue(spoofFirebaseCertPatch in highQualityMediaPatch.dependencies)
        assertTrue(locketSettingsMenuPatch in highQualityMediaPatch.dependencies)
        assertEquals(
            setOf("imageUploadSizePx", "imageUploadQualityPercent", "videoResolutionPx", "maxRecordingSeconds", "videoBitrateKbps"),
            highQualityMediaPatch.options.keys,
        )
        assertEquals(1440, highQualityMediaPatch.options["imageUploadSizePx"]?.default)
        assertEquals(92, highQualityMediaPatch.options["imageUploadQualityPercent"]?.default)
        assertEquals(1080, highQualityMediaPatch.options["videoResolutionPx"]?.default)
        assertEquals(15, highQualityMediaPatch.options["maxRecordingSeconds"]?.default)
        assertEquals(0, highQualityMediaPatch.options["videoBitrateKbps"]?.default)
    }
}
