// patches/src/test/kotlin/io/github/ryuuseiakira/locket/patches/locket/camera/CameraCaptureStabilityPatchTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit tests for CameraCaptureStabilityPatch & ReturnTrueFromAsyncCaptureOverrides

package io.github.ryuuseiakira.locket.patches.locket.camera

import app.morphe.patcher.patch.Option
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants
import io.github.ryuuseiakira.locket.patches.shared.HbcTestFixtures
import io.github.ryuuseiakira.locket.patches.shared.SyntheticFunction
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDocument
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesPatcher
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CameraCaptureStabilityPatchTest {

    @Test
    fun `patch metadata, default enabled state, dependencies, and JPEG quality option are configured properly`() {
        assertEquals("Camera capture stability & speed", cameraCaptureStabilityPatch.name)
        assertTrue(cameraCaptureStabilityPatch.default)
        assertEquals(Constants.CATEGORY_CAMERA_MEDIA, cameraCaptureStabilityPatch.category)
        assertEquals(1, cameraCaptureStabilityPatch.compatibility?.size)
        assertEquals("com.locket.Locket", cameraCaptureStabilityPatch.compatibility?.single()?.packageName)
        assertTrue(spoofSignaturePatch in cameraCaptureStabilityPatch.dependencies)
        assertTrue(locketSettingsMenuPatch in cameraCaptureStabilityPatch.dependencies)
        assertTrue(cameraCaptureStabilityPatch.description?.lowercase()?.contains("quality") == true)

        assertEquals(setOf("defaultCameraJpegQuality"), cameraCaptureStabilityPatch.options.keys)
        @Suppress("UNCHECKED_CAST")
        val qualityOpt = checkNotNull(cameraCaptureStabilityPatch.options["defaultCameraJpegQuality"] as? Option<Int?>)
        assertEquals(85, qualityOpt.default)
        assertFalse(qualityOpt.required)
        assertEquals(setOf(75, 85, 92, 100), qualityOpt.values?.values?.toSet())

        val prev = qualityOpt.value
        try {
            qualityOpt.value = null
            assertEquals(null, qualityOpt.value)
            qualityOpt.value = 60
            assertEquals(60, qualityOpt.value)
            qualityOpt.value = 100
            assertEquals(100, qualityOpt.value)
            assertFailsWith<Exception> { qualityOpt.value = 59 }
            assertFailsWith<Exception> { qualityOpt.value = 101 }
        } finally {
            qualityOpt.value = prev
        }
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
