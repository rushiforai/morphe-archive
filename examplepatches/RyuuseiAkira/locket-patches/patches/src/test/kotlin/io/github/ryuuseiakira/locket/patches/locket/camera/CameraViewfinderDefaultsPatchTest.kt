// patches/src/test/kotlin/io/github/ryuuseiakira/locket/patches/locket/camera/CameraViewfinderDefaultsPatchTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit tests for CameraViewfinderDefaultsPatch & GuardInitialCameraFacing

package io.github.ryuuseiakira.locket.patches.locket.camera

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
import kotlin.test.assertTrue

class CameraViewfinderDefaultsPatchTest {

    @Test
    fun `patch metadata, category, default enabled state, and dependencies match expected defaults`() {
        assertEquals("Camera viewfinder & orientation", cameraViewfinderDefaultsPatch.name)
        assertTrue(cameraViewfinderDefaultsPatch.default)
        assertEquals(Constants.CATEGORY_CAMERA_MEDIA, cameraViewfinderDefaultsPatch.category)
        assertTrue(cameraViewfinderDefaultsPatch.options.isEmpty())
        assertEquals(1, cameraViewfinderDefaultsPatch.compatibility?.size)
        assertEquals("com.locket.Locket", cameraViewfinderDefaultsPatch.compatibility?.single()?.packageName)
        assertTrue(spoofSignaturePatch in cameraViewfinderDefaultsPatch.dependencies)
        assertTrue(locketSettingsMenuPatch in cameraViewfinderDefaultsPatch.dependencies)
        assertTrue(cameraViewfinderDefaultsPatch.description?.contains("Restart") == true)
        assertTrue(cameraViewfinderDefaultsPatch.description?.contains("default OFF") == true)
    }

    @Test
    fun `GuardInitialCameraFacing guards useState front with RNFBConfigModule cameraPosition`() {
        val strings = listOf(
            "Home",
            "useState",
            "useCameraDevice",
            "cameraPosition",
            "front",
            "back",
            "__turboModuleProxy",
            "RNFBConfigModule",
            "getConstants",
        )
        val homeCode = byteArrayOf(
            HbcOpcodes.OP_GET_BY_ID_SHORT, 10, 8, 2, 1,
            HbcOpcodes.OP_LOAD_CONST_STRING, 11, 4, 0,
            HbcOpcodes.OP_CALL2, 12, 10, 3, 11,
            HbcOpcodes.OP_LOAD_CONST_STRING, 13, 2, 0,
            HbcOpcodes.OP_LOAD_CONST_STRING, 14, 3, 0,
            HbcOpcodes.OP_LOAD_CONST_STRING, 15, 5, 0,
            HbcOpcodes.OP_RET, 12,
        )
        val bundle = HbcTestFixtures.buildBundle(
            strings = strings,
            nonIdentifierStrings = setOf("RNFBConfigModule"),
            functions = listOf(SyntheticFunction(nameId = 0, code = homeCode, frameSize = 28)),
        )
        val result = HermesPatcher.patch(
            bundle,
            HermesMutation.GuardInitialCameraFacing(configKey = "cameraPosition"),
        )
        assertEquals(1, result.appliedSites.size)
        HbcTestFixtures.assertValidSha1Footer(result.bytes)

        // Regression check: trampoline must NOT overwrite argReg (r11 = 'front'), because Hermes
        // reuses that register later in Home for `cameraPosition === 'front'` (flashAvailable & fauxFlash).
        val patchedDoc = HbcDocument.parse(result.bytes)
        val fn = patchedDoc.readFunctionMeta(0)
        val patchedCode = patchedDoc.copySlice(fn.codeOffset, fn.codeSize)
        var pos = homeCode.size
        while (pos < patchedCode.size) {
            val op = patchedCode[pos]
            val len = HbcOpcodes.stepInstruction(patchedCode, pos, patchedCode.size)
            if (op == HbcOpcodes.OP_LOAD_CONST_STRING || op == HbcOpcodes.OP_LOAD_CONST_STRING_LONG_INDEX) {
                val dst = patchedCode[pos + 1].toInt() and 0xff
                assertTrue(dst != 11, "Trampoline must not overwrite 'front' argReg r11 (found LoadConstString into r11).")
            }
            pos += len
        }
    }
}
