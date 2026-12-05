// patches/src/test/kotlin/io/github/ryuuseiakira/locket/patches/locket/camera/SmoothCameraRenderPatchTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit tests for SmoothCameraRenderPatch & ReturnTrueFromAsyncCaptureOverrides

package io.github.ryuuseiakira.locket.patches.locket.camera

import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.HbcTestFixtures
import io.github.ryuuseiakira.locket.patches.shared.SyntheticFunction
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDocument
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesPatcher
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SmoothCameraRenderPatchTest {
    @Test
    fun `patch metadata, default enabled state, and dependencies are configured properly`() {
        assertEquals("Smooth camera UI render", smoothCameraRenderPatch.name)
        assertTrue(smoothCameraRenderPatch.default)
        assertEquals("com.locket.Locket", smoothCameraRenderPatch.compatibility?.single()?.packageName)
        assertTrue(spoofSignaturePatch in smoothCameraRenderPatch.dependencies)
        assertTrue(locketSettingsMenuPatch in smoothCameraRenderPatch.dependencies)
    }

    @Test
    fun `ReturnTrueFromAsyncCaptureOverrides inserts LoadConstTrue before trailing Ret while preserving stack-top frameSize`() {
        val strings = listOf("applyCaptureOverrides", "CameraConfig", "setCaptureOverrides")
        val fnCode = byteArrayOf(
            HbcOpcodes.OP_LOAD_CONST_STRING, 1, 1, 0, // CameraConfig
            HbcOpcodes.OP_LOAD_CONST_STRING, 2, 2, 0, // setCaptureOverrides
            HbcOpcodes.OP_CALL, 0, 2, 6,              // Call r0, r2, 6 (stack-top call)
            HbcOpcodes.OP_RET, 0,                     // Ret r0
        )
        val bundle = HbcTestFixtures.buildBundle(
            strings = strings,
            functions = listOf(SyntheticFunction(nameId = 0, code = fnCode, frameSize = 21)),
        )
        val res = HermesPatcher.patch(bundle, HermesMutation.ReturnTrueFromAsyncCaptureOverrides)
        HbcTestFixtures.assertValidSha1Footer(res.bytes)
        val site = res.appliedSites.single()
        assertEquals(21, site.register)

        val doc = HbcDocument.parse(res.bytes)
        val updated = doc.readFunctionMeta(0)
        val patchedCode = doc.copySlice(updated.codeOffset, updated.codeSize)
        assertTrue(
            byteArrayOf(HbcOpcodes.OP_LOAD_CONST_TRUE, 0, HbcOpcodes.OP_RET, 0)
                .contentEquals(patchedCode.copyOfRange(patchedCode.size - 4, patchedCode.size)),
        )
    }
}
