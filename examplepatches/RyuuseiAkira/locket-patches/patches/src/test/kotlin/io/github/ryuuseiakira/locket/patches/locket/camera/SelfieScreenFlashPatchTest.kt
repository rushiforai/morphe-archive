// patches/src/test/kotlin/io/github/ryuuseiakira/locket/patches/locket/camera/SelfieScreenFlashPatchTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit tests for SelfieScreenFlashPatch

package io.github.ryuuseiakira.locket.patches.locket.camera

import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.HbcTestFixtures
import io.github.ryuuseiakira.locket.patches.shared.HbcTestFixtures.assertValidSha1Footer
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDocument
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcRelocator
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcValidator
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
        val rawBundle = HbcTestFixtures.requireRealBundle()

        val result = HermesPatcher.patch(
            rawBundle,
            HermesMutation.SelfieScreenFlash(),
        )
        assertValidSha1Footer(result.bytes)
        assertEquals(4, result.appliedSites.size, "Expected 4 SelfieScreenFlash sites (tone + skipExpoBrightness + flashOn + flashOff).")
        // C2: Verify all 4 sites (including sDelay in patchCaptureWithFlash across OP_CALL3) pass HbcValidator Call1..Call4 liveness!
        val doc = HbcDocument.parse(result.bytes)
        for (fnIdx in result.appliedSites.map { it.functionIndex }.distinct()) {
            val meta = doc.readFunctionMeta(fnIdx)
            val code = doc.copySlice(meta.codeOffset, meta.codeSize)
            val exc = HbcRelocator.readExceptionHandlers(doc, meta)
            HbcValidator.validateFunction(doc, code, meta.frameSize, meta.highestReadCacheIndex, exc)
        }
    }
}
