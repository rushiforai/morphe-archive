// patches/src/test/kotlin/io/github/ryuuseiakira/locket/patches/locket/camera/DefaultBackCameraPatchTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit tests for DefaultBackCameraPatch & ReplaceCallStringConst

package io.github.ryuuseiakira.locket.patches.locket.camera

import io.github.ryuuseiakira.locket.patches.shared.HbcTestFixtures
import io.github.ryuuseiakira.locket.patches.shared.SyntheticFunction
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDocument
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesPatcher
import java.nio.charset.StandardCharsets
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class DefaultBackCameraPatchTest {
    @Test
    fun `patch metadata matches expected defaults`() {
        assertEquals("Default back camera", defaultBackCameraPatch.name)
        assertTrue(defaultBackCameraPatch.default)
        assertEquals(1, defaultBackCameraPatch.compatibility?.size)
        assertEquals("com.locket.Locket", defaultBackCameraPatch.compatibility?.single()?.packageName)
        assertTrue(defaultBackCameraPatch.description?.contains("Restart") == true)
        assertTrue(defaultBackCameraPatch.description?.contains("default OFF") == true)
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

    @Test
    fun `rewrites useState front string operand to back without altering string table`() {
        val strings = listOf("Home", "useState", "useCameraDevice", "cameraPosition", "front", "back")
        val strFront = 4
        val strBack = 5
        val homeCode = byteArrayOf(
            HbcOpcodes.OP_GET_BY_ID_SHORT, 34, 8, 25, 1,
            HbcOpcodes.OP_LOAD_CONST_STRING, 14, strFront.toByte(), 0,
            HbcOpcodes.OP_CALL2, 37, 34, 3, 14,
            HbcOpcodes.OP_LOAD_CONST_STRING, 15, 2, 0,
            HbcOpcodes.OP_LOAD_CONST_STRING, 16, 3, 0,
            HbcOpcodes.OP_LOAD_CONST_STRING, 17, strBack.toByte(), 0,
            HbcOpcodes.OP_RET, 37,
        )
        val decoyCode = byteArrayOf(
            HbcOpcodes.OP_GET_BY_ID_SHORT, 1, 2, 0, 1,
            HbcOpcodes.OP_LOAD_CONST_STRING, 3, strFront.toByte(), 0,
            HbcOpcodes.OP_CALL2, 4, 1, 2, 3,
            HbcOpcodes.OP_RET, 4,
        )

        val bundle = HbcTestFixtures.buildBundle(
            strings = strings,
            functions = listOf(
                SyntheticFunction(nameId = 0, code = decoyCode),
                SyntheticFunction(nameId = 0, code = homeCode, frameSize = 48, readCacheCount = 25),
            ),
        )

        val result = HermesPatcher.patch(
            bundle,
            HermesMutation.ReplaceCallStringConst(
                functionName = "Home",
                calleeName = "useState",
                fromValue = "front",
                toValue = "back",
                requiredStrings = listOf("useCameraDevice", "cameraPosition", "front", "back"),
            ),
        )

        val site = result.appliedSites.single()
        assertEquals(1, site.functionIndex)
        assertEquals(2, site.byteCount)
        assertEquals(14, site.register)
        assertEquals(strBack.toByte(), result.bytes[site.patchOffset])
        assertEquals(0, result.bytes[site.patchOffset + 1])

        assertTrue(String(result.bytes, StandardCharsets.US_ASCII).contains("front"))
        assertTrue(String(result.bytes, StandardCharsets.US_ASCII).contains("back"))
        HbcTestFixtures.assertValidSha1Footer(result.bytes)
    }

    @Test
    fun `supports long LoadConstStringLongIndex and reversed LoadConstString before GetById`() {
        val strings = listOf("Home", "useState", "front", "back")
        val homeCode = byteArrayOf(
            HbcOpcodes.OP_LOAD_CONST_STRING_LONG_INDEX, 5, 2, 0, 0, 0,
            HbcOpcodes.OP_GET_BY_ID, 1, 2, 7, 1, 0,
            HbcOpcodes.OP_CALL2, 9, 1, 2, 5,
            HbcOpcodes.OP_RET, 9,
        )
        val bundle = HbcTestFixtures.buildBundle(
            strings = strings,
            functions = listOf(SyntheticFunction(nameId = 0, code = homeCode, readCacheCount = 7)),
        )

        val result = HermesPatcher.patch(
            bundle,
            HermesMutation.ReplaceCallStringConst(
                functionName = "Home",
                calleeName = "useState",
                fromValue = "front",
                toValue = "back",
            ),
        )

        val site = result.appliedSites.single()
        assertEquals(4, site.byteCount)
        assertEquals(5, site.register)
        assertEquals(3.toByte(), result.bytes[site.patchOffset])
        assertEquals(0.toByte(), result.bytes[site.patchOffset + 1])
        assertEquals(0.toByte(), result.bytes[site.patchOffset + 2])
        assertEquals(0.toByte(), result.bytes[site.patchOffset + 3])
    }

    @Test
    fun `fails cleanly on ambiguous matches or identical source and target strings`() {
        val strings = listOf("Home", "useState", "front", "back")
        val duplicateCode = byteArrayOf(
            HbcOpcodes.OP_GET_BY_ID_SHORT, 1, 2, 0, 1,
            HbcOpcodes.OP_LOAD_CONST_STRING, 3, 2, 0,
            HbcOpcodes.OP_CALL2, 4, 1, 2, 3,
            HbcOpcodes.OP_GET_BY_ID_SHORT, 1, 2, 1, 1,
            HbcOpcodes.OP_LOAD_CONST_STRING, 3, 2, 0,
            HbcOpcodes.OP_CALL2, 4, 1, 2, 3,
            HbcOpcodes.OP_RET, 4,
        )
        val bundle = HbcTestFixtures.buildBundle(
            strings = strings,
            functions = listOf(SyntheticFunction(nameId = 0, code = duplicateCode)),
        )

        assertFailsWith<IllegalArgumentException> {
            HermesPatcher.patch(
                bundle,
                HermesMutation.ReplaceCallStringConst("Home", "useState", "front", "back"),
            )
        }
        assertFailsWith<IllegalArgumentException> {
            HermesPatcher.patch(
                bundle,
                HermesMutation.ReplaceCallStringConst("Home", "useState", "front", "front"),
            )
        }
    }
}
