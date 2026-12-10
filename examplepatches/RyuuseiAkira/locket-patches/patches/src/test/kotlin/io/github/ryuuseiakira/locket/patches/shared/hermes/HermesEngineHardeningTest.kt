// patches/src/test/kotlin/io/github/ryuuseiakira/locket/patches/shared/hermes/HermesEngineHardeningTest.kt
// Kotlin / JUnit 5 tests for Task 6 Hermes validator, streaming output, zero-copy scan & assembler checks

package io.github.ryuuseiakira.locket.patches.shared.hermes

import io.github.ryuuseiakira.locket.patches.shared.HbcTestFixtures
import io.github.ryuuseiakira.locket.patches.shared.SyntheticFunction
import java.io.ByteArrayOutputStream
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class HermesEngineHardeningTest {

    private fun emptyDoc(): HbcDocument {
        val raw = HbcTestFixtures.buildBundle(
            strings = listOf("fn"),
            functions = listOf(
                SyntheticFunction(
                    nameId = 0,
                    code = byteArrayOf(HbcOpcodes.OP_LOAD_CONST_UNDEFINED, 0, HbcOpcodes.OP_RET, 0),
                    frameSize = 8,
                ),
            ),
        )
        return HbcDocument.parse(raw)
    }

    @Test
    fun `HbcValidator validates stack-top call frameSize, dst, callee, and post-call liveness`() {
        val doc = emptyDoc()

        // 1. Valid Call (argc=2) in frameSize=10 (safe locals 0..3, header 4..9):
        val validCall = byteArrayOf(
            HbcOpcodes.OP_LOAD_CONST_UNDEFINED, 0,
            HbcOpcodes.OP_CALL, 1, 0, 2,
            HbcOpcodes.OP_RET, 1,
        )
        HbcValidator.validateFunction(doc, validCall, frameSize = 10, highestReadCacheIndex = 0)

        // 2. Insufficient frameSize for Call (argc=2 requires 6 + 2 = 8, given 7):
        val smallFrameCall = byteArrayOf(
            HbcOpcodes.OP_LOAD_CONST_UNDEFINED, 0,
            HbcOpcodes.OP_CALL, 0, 0, 2,
            HbcOpcodes.OP_RET, 0,
        )
        assertFailsWith<IllegalArgumentException> {
            HbcValidator.validateFunction(doc, smallFrameCall, frameSize = 7, highestReadCacheIndex = 0)
        }

        // 3. dst inside CallerExtraRegistersAtEnd [frameSize - 6, frameSize):
        val badDstCall = byteArrayOf(
            HbcOpcodes.OP_LOAD_CONST_UNDEFINED, 0,
            HbcOpcodes.OP_CALL, 4, 0, 1,
            HbcOpcodes.OP_RET, 4,
        )
        assertFailsWith<IllegalArgumentException> {
            HbcValidator.validateFunction(doc, badDstCall, frameSize = 10, highestReadCacheIndex = 0)
        }

        // 4. callee inside CallerExtraRegistersAtEnd [frameSize - 6, frameSize):
        val badCalleeCall = byteArrayOf(
            HbcOpcodes.OP_LOAD_CONST_UNDEFINED, 5,
            HbcOpcodes.OP_CALL, 1, 5, 1,
            HbcOpcodes.OP_RET, 1,
        )
        assertFailsWith<IllegalArgumentException> {
            HbcValidator.validateFunction(doc, badCalleeCall, frameSize = 10, highestReadCacheIndex = 0)
        }

        // 5. Post-call live register inside CallerExtraRegistersAtEnd [4, 10) for CallDirect & CallBuiltin:
        val liveHeaderAfterCallDirect = byteArrayOf(
            HbcOpcodes.OP_LOAD_CONST_UNDEFINED, 6,
            HbcOpcodes.OP_CALL_DIRECT, 0, 1, 0, 0,
            HbcOpcodes.OP_RET, 6,
        )
        assertFailsWith<IllegalArgumentException> {
            HbcValidator.validateFunction(doc, liveHeaderAfterCallDirect, frameSize = 10, highestReadCacheIndex = 0)
        }

        val liveHeaderAfterCallBuiltin = byteArrayOf(
            HbcOpcodes.OP_LOAD_CONST_UNDEFINED, 7,
            HbcOpcodes.OP_CALL_BUILTIN, 0, 1, 1,
            HbcOpcodes.OP_RET, 7,
        )
        assertFailsWith<IllegalArgumentException> {
            HbcValidator.validateFunction(doc, liveHeaderAfterCallBuiltin, frameSize = 10, highestReadCacheIndex = 0)
        }

        // 6. CallLong with huge u32 argc overflows frameSize check:
        val hugeCallLong = byteArrayOf(
            HbcOpcodes.OP_LOAD_CONST_UNDEFINED, 0,
            HbcOpcodes.OP_CALL_LONG, 1, 0, 20, 0, 0, 0,
            HbcOpcodes.OP_RET, 1,
        )
        assertFailsWith<IllegalArgumentException> {
            HbcValidator.validateFunction(doc, hugeCallLong, frameSize = 12, highestReadCacheIndex = 0)
        }
    }

    @Test
    fun `writeFinalTo streams identical HBC and SHA-1 footer to toFinalBytes with takeOwnership`() {
        val orig = HbcTestFixtures.buildBundle(
            strings = listOf("fnA", "propA"),
            functions = listOf(
                SyntheticFunction(
                    nameId = 0,
                    code = byteArrayOf(HbcOpcodes.OP_LOAD_CONST_TRUE, 0, HbcOpcodes.OP_RET, 0),
                    frameSize = 8,
                ),
            ),
        )
        val docCopy = HbcDocument.parse(orig, takeOwnership = false)
        val expected = docCopy.toFinalBytes()

        val ownedBuf = orig.copyOf()
        val docOwned = HbcDocument.parse(ownedBuf, takeOwnership = true)
        val streamed = ByteArrayOutputStream().also { docOwned.writeFinalTo(it) }.toByteArray()
        assertContentEquals(expected, streamed)
        // Re-parse verifies updated fileLength + valid SHA-1 trailer.
        assertEquals(streamed.size - HbcDocument.SHA1_SIZE, HbcDocument.parse(streamed).origContentEnd)
    }

    @Test
    fun `zero-copy containsAllStringRefs matches string IDs including empty and over-64 sets`() {
        val strings = (0 until 75).map { "s$it" }
        val code = ByteArrayOutputStream().apply {
            for (id in 0 until 70) {
                write(HbcOpcodes.OP_LOAD_CONST_STRING.toInt())
                write(0)
                write(id and 0xff)
                write((id ushr 8) and 0xff)
            }
            write(HbcOpcodes.OP_RET.toInt())
            write(0)
        }.toByteArray()
        val raw = HbcTestFixtures.buildBundle(
            strings = strings,
            functions = listOf(SyntheticFunction(nameId = 0, code = code, frameSize = 8)),
        )
        val doc = HbcDocument.parse(raw)
        val meta = doc.readFunctionMeta(0)

        assertTrue(doc.containsAllStringRefs(meta, emptyList()))
        assertTrue(doc.containsAllStringRefs(meta, listOf(0, 63, 63)))
        assertFalse(doc.containsAllStringRefs(meta, listOf(0, 74)))
        assertTrue(doc.containsAllStringRefs(meta, (0 until 70).toList()))
        assertFalse(doc.containsAllStringRefs(meta, (0 until 71).toList()))
    }

    @Test
    fun `emitSafeJsonParse rejects aliasing rInput with scratch registers`() {
        val doc = emptyDoc()
        val asm = HbcAssembler(doc)
        val lbl = asm.createLabel("err")
        asm.bind(lbl)

        assertFailsWith<IllegalArgumentException> {
            asm.emitSafeJsonParse(rDst = 3, rInput = 1, rTmp0 = 1, rTmp1 = 2, jsonStrId = 0, parseStrId = 0, onError = lbl)
        }
        assertFailsWith<IllegalArgumentException> {
            asm.emitSafeJsonParse(rDst = 3, rInput = 2, rTmp0 = 1, rTmp1 = 2, jsonStrId = 0, parseStrId = 0, onError = lbl)
        }
    }

    @Test
    fun `applyRemoteConfigReturnConst rejects non-2-byte return opcodes`() {
        val strings = listOf("fnCfg", "getBoolean", "k")
        val code = byteArrayOf(
            HbcOpcodes.OP_GET_BY_ID_SHORT, 1, 0, 0, 1,
            HbcOpcodes.OP_LOAD_CONST_STRING, 2, 2, 0,
            HbcOpcodes.OP_CALL2, 3, 1, 0, 2,
            HbcOpcodes.OP_RET, 3,
        )
        val raw = HbcTestFixtures.buildBundle(
            strings = strings,
            functions = listOf(SyntheticFunction(nameId = 0, code = code, frameSize = 12, readCacheCount = 1)),
        )
        assertFailsWith<IllegalArgumentException> {
            HermesPatcher.patch(
                raw,
                HermesMutation.RemoteConfigReturnConst(
                    functionName = "fnCfg",
                    getterMethodName = "getBoolean",
                    configKey = "k",
                    returnOpcode = HbcOpcodes.OP_LOAD_CONST_INT, // 6 bytes, must fail length == 2 check
                ),
            )
        }
    }
}
