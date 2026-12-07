// patches/src/test/kotlin/io/github/ryuuseiakira/locket/patches/locket/camera/SelfieScreenFlashPatchTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit tests for SelfieScreenFlashPatch

package io.github.ryuuseiakira.locket.patches.locket.camera

import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.HbcTestFixtures.assertValidSha1Footer
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesPatcher
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SelfieScreenFlashPatchTest {
    @Test
    fun `patch metadata, defaults, options, and dependencies are configured properly`() {
        assertEquals("Selfie screen-flash boost", selfieScreenFlashPatch.name)
        assertTrue(selfieScreenFlashPatch.default)
        assertEquals("com.locket.Locket", selfieScreenFlashPatch.compatibility?.single()?.packageName)
        assertTrue(spoofSignaturePatch in selfieScreenFlashPatch.dependencies)
        assertTrue(locketSettingsMenuPatch in selfieScreenFlashPatch.dependencies)
        assertEquals("white", selfieScreenFlashPatch.options["defaultTone"]?.default)
        assertEquals(true, selfieScreenFlashPatch.options["peakBrightness"]?.default)
        assertEquals(500, selfieScreenFlashPatch.options["settleDelayMs"]?.default)
    }

    @Test
    fun `SelfieScreenFlash relocates HomeFauxFlash tone, showFauxFlash bypass, and front flash capture triggers on real bundle`() {
        val bundlePath = System.getenv("LOCKET_BUNDLE_PATH")?.let(::File)?.takeIf(File::isFile) ?: return
        val rawBundle = bundlePath.readBytes()

        val result = HermesPatcher.patch(
            rawBundle,
            HermesMutation.SelfieScreenFlash(),
        )
        assertValidSha1Footer(result.bytes)
        assertEquals(4, result.appliedSites.size, "Expected 4 SelfieScreenFlash sites (tone + skipExpoBrightness + flashOn + flashOff).")
    }
}
