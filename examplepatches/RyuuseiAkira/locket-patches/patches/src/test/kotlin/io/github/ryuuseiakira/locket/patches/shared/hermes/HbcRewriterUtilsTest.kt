// patches/src/test/kotlin/io/github/ryuuseiakira/locket/patches/shared/hermes/HbcRewriterUtilsTest.kt
// Kotlin / JUnit 5 unit tests for HbcRewriterUtils and shared HbcOpcodes constants

package io.github.ryuuseiakira.locket.patches.shared.hermes

import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDocument.Companion.FLAG_HAS_DEBUG_INFO
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDocument.Companion.MAX_SMALL_FRAME_SIZE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.CALL2_OUTGOING_SLOTS
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.CALL3_OUTGOING_SLOTS
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.CALL4_OUTGOING_SLOTS
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CALL
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CALL4
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CREATE_ASYNC_CLOSURE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CREATE_CLOSURE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CREATE_CLOSURE_LONG_INDEX
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CREATE_GENERATOR
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CREATE_GENERATOR_CLOSURE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CREATE_GENERATOR_CLOSURE_LONG_INDEX
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_DIV
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_GET_BY_ID
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_GET_BY_ID_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_GET_BY_ID_SHORT
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_GET_ENVIRONMENT
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JMP
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JMP_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JSTRICT_EQUAL
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JSTRICT_NOT_EQUAL
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JSTRICT_NOT_EQUAL_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LESS
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_FALSE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_STRING
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_STRING_LONG_INDEX
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_TRUE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_UNDEFINED
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT_L
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_MOV
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_NOT
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_PUT_BY_ID
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_PUT_BY_ID_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_PUT_NEW_OWN_BY_ID
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_PUT_NEW_OWN_BY_ID_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_PUT_NEW_OWN_BY_ID_SHORT
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_PUT_OWN_BY_VAL
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_RET
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_STORE_NP_TO_ENVIRONMENT
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_STORE_NP_TO_ENVIRONMENT_L
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_STORE_TO_ENVIRONMENT
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_STORE_TO_ENVIRONMENT_L
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class HbcRewriterUtilsTest {

    private fun fakeMeta(
        index: Int = 42,
        frameSize: Int = 16,
        flags: Int = 0,
        overflowed: Boolean = false,
    ): FunctionMeta = FunctionMeta(
        index = index,
        nameId = 0,
        codeOffset = 0,
        codeSize = 0,
        paramCount = 1,
        frameSize = frameSize,
        envSize = 0,
        highestReadCacheIndex = 0,
        highestWriteCacheIndex = 0,
        flags = flags,
        infoOffset = 0,
        overflowed = overflowed,
    )

    @Test
    fun `shared opcode and outgoing slot constants match HBC v96 spec`() {
        assertEquals(9, CALL3_OUTGOING_SLOTS)
        assertEquals(10, CALL4_OUTGOING_SLOTS)
        assertEquals(0x0b.toByte(), OP_NOT)
        assertEquals(0x12.toByte(), OP_LESS)
        assertEquals(0x1a.toByte(), OP_DIV)
        assertEquals(0x46.toByte(), OP_PUT_OWN_BY_VAL)
        assertEquals(0xbc.toByte(), OP_JSTRICT_EQUAL)
    }

    @Test
    fun `collectInsnPcs walks variable-length instructions`() {
        val code = byteArrayOf(
            OP_LOAD_CONST_TRUE, 0x00, // pc 0 (len 2)
            OP_MOV, 0x01, 0x00, // pc 2 (len 3)
            OP_LOAD_CONST_STRING, 0x02, 0x34, 0x12, // pc 5 (len 4)
            OP_RET, 0x01, // pc 9 (len 2)
        )
        assertContentEquals(intArrayOf(0, 2, 5, 9), HbcRewriterUtils.collectInsnPcs(code))
        assertContentEquals(intArrayOf(), HbcRewriterUtils.collectInsnPcs(byteArrayOf()))
    }

    @Test
    fun `findUniqueRet returns pc and reg for single Ret and throws IllegalStateException otherwise`() {
        val single = byteArrayOf(
            OP_LOAD_CONST_TRUE, 0x05,
            OP_RET, 0x05,
        )
        assertEquals(2 to 5, HbcRewriterUtils.findUniqueRet(single, "singleFn"))

        val missing = byteArrayOf(OP_LOAD_CONST_TRUE, 0x00, OP_MOV, 0x01, 0x00)
        assertFailsWith<IllegalStateException> {
            HbcRewriterUtils.findUniqueRet(missing, "missingFn")
        }

        val multiple = byteArrayOf(
            OP_RET, 0x01,
            OP_RET, 0x02,
        )
        assertFailsWith<IllegalStateException> {
            HbcRewriterUtils.findUniqueRet(multiple, "multiFn")
        }
    }

    @Test
    fun `maxReferencedReg tracks highest read or written register clamped by frameSize`() {
        val code = byteArrayOf(
            OP_LOAD_CONST_TRUE, 0x03,
            OP_MOV, 0x07, 0x02,
            OP_RET, 0x07,
        )
        assertEquals(7, HbcRewriterUtils.maxReferencedReg(code, frameSize = 20))
        // Clamped to frameSize - 1 if bytecode references a reg >= frameSize
        assertEquals(5, HbcRewriterUtils.maxReferencedReg(code, frameSize = 6))
        // Fallback when no registers are referenced
        val noRegs = byteArrayOf(OP_JMP, 0x02)
        assertEquals(9, HbcRewriterUtils.maxReferencedReg(noRegs, frameSize = 10))
    }

    @Test
    fun `readBinaryJumpRegs decodes both short and long binary jump opcodes`() {
        val shortJump = byteArrayOf(
            OP_JSTRICT_NOT_EQUAL, 0x04, 0x0a, 0x0b,
        )
        assertEquals(0x0a to 0x0b, HbcRewriterUtils.readBinaryJumpRegs(shortJump, 0))

        val longJump = byteArrayOf(
            OP_JSTRICT_NOT_EQUAL_LONG, 0x10, 0x00, 0x00, 0x00, 0x14, 0x15,
        )
        assertEquals(0x14 to 0x15, HbcRewriterUtils.readBinaryJumpRegs(longJump, 0))
    }

    @Test
    fun `writeI32Le writes signed 32-bit little-endian values including negative offsets`() {
        val buf = ByteArray(8)
        HbcRewriterUtils.writeI32Le(buf, 1, 0x12345678)
        assertEquals(0x78.toByte(), buf[1])
        assertEquals(0x56.toByte(), buf[2])
        assertEquals(0x34.toByte(), buf[3])
        assertEquals(0x12.toByte(), buf[4])
        assertEquals(0x12345678, HbcOpcodes.readI32Le(buf, 1))

        HbcRewriterUtils.writeI32Le(buf, 4, -123456)
        assertEquals(-123456, HbcOpcodes.readI32Le(buf, 4))
    }

    @Test
    fun `requireSmallMutableFn enforces non-overflowed, no debug info, and optional stack-top call rejection`() {
        val okCode = byteArrayOf(OP_LOAD_CONST_UNDEFINED, 0x00, OP_RET, 0x00)
        HbcRewriterUtils.requireSmallMutableFn(fakeMeta(), "okFn", rejectStackTopCalls = true, code = okCode)

        // Overflowed functions without debug info are supported via LargeFuncHeader relocation.
        HbcRewriterUtils.requireSmallMutableFn(fakeMeta(overflowed = true), "overflowFn")
        assertFailsWith<IllegalArgumentException> {
            HbcRewriterUtils.requireSmallMutableFn(fakeMeta(flags = FLAG_HAS_DEBUG_INFO), "debugFn")
        }

        val stackTopCode = byteArrayOf(OP_CALL, 0x00, 0x01, 0x02, OP_RET, 0x00)
        // Allowed when rejectStackTopCalls = false
        HbcRewriterUtils.requireSmallMutableFn(fakeMeta(), "allowedStackTop", rejectStackTopCalls = false, code = stackTopCode)
        // Rejected when rejectStackTopCalls = true
        assertFailsWith<IllegalArgumentException> {
            HbcRewriterUtils.requireSmallMutableFn(fakeMeta(), "rejectedStackTop", rejectStackTopCalls = true, code = stackTopCode)
        }
        // Rejected when rejectStackTopCalls = true without code
        assertFailsWith<IllegalArgumentException> {
            HbcRewriterUtils.requireSmallMutableFn(fakeMeta(), "missingCode", rejectStackTopCalls = true, code = null)
        }
    }

    @Test
    fun `allocateFreshScratchRegs reserves 4 fresh regs above maxReferencedReg and respects outgoing slots`() {
        val codeWithCall4 = byteArrayOf(
            OP_CALL4, 0x04, 0x00, 0x01, 0x02, 0x03, 0x05,
            OP_RET, 0x04,
        )
        // maxReferencedReg = 5 -> base = 6 -> regs 6,7,8,9; Call4 needs 10 slots -> newFrameSize = 6 + 4 + 10 = 20
        val quad = HbcRewriterUtils.allocateFreshScratchRegs(
            orig = fakeMeta(frameSize = 16),
            origCode = codeWithCall4,
            count = 4,
            callSlots = CALL2_OUTGOING_SLOTS,
        )
        assertEquals(ScratchQuad(6, 7, 8, 9, 20), quad)

        // Overflowing 8-bit Reg8 limit (255) fails cleanly
        val highRegCode = byteArrayOf(OP_MOV, 245.toByte(), 0x00, OP_RET, 0x00)
        assertFailsWith<IllegalArgumentException> {
            HbcRewriterUtils.allocateFreshScratchRegs(
                orig = fakeMeta(frameSize = 250),
                origCode = highRegCode,
                count = 4,
                callSlots = CALL2_OUTGOING_SLOTS,
            )
        }
    }

    @Test
    fun `insertMultipleAndAdjustJumps inserts blocks and widens overflowing short jumps`() {
        // pc 0: Jmp +4 -> targets pc 4 (Ret r0)
        // pc 2: LoadConstFalse r0
        // pc 4: Ret r0
        val orig = byteArrayOf(
            OP_JMP, 0x04,
            OP_LOAD_CONST_FALSE, 0x00,
            OP_RET, 0x00,
        )
        // Insert 130 bytes of LoadConstTrue (65x2 bytes) at pc 2 to force Jmp -> JmpLong widening
        val bigBlock = ByteArray(130) { i -> if (i % 2 == 0) OP_LOAD_CONST_TRUE else 0x01 }
        val smallBlock = byteArrayOf(OP_LOAD_CONST_UNDEFINED, 0x02)
        val outcome = HbcRewriterUtils.insertMultipleAndAdjustJumps(
            origCode = orig,
            insertions = listOf(
                InsertionSite(origPc = 2, block = bigBlock),
                InsertionSite(origPc = 4, block = smallBlock, redirectTargetsAtInsertOff = false),
            ),
            label = "multiInsertTest",
        )
        assertEquals(OP_JMP_LONG, outcome.code[0])
        val jmpRel = HbcOpcodes.readI32Le(outcome.code, 1)
        val newRetPc = outcome.origToNewPc.getValue(4)
        assertEquals(newRetPc, jmpRel)
        assertEquals(OP_RET, outcome.code[newRetPc])
    }

    @Test
    fun `decodeStoreEnv decodes all 4 StoreToEnvironment variants`() {
        val s1 = byteArrayOf(OP_STORE_TO_ENVIRONMENT, 0x01, 0x05, 0x09)
        val m1 = assertNotNull(HbcRewriterUtils.decodeStoreEnv(s1, 0))
        assertEquals(1, m1.envReg)
        assertEquals(5, m1.slot)
        assertEquals(9, m1.valReg)
        assertEquals(4, m1.len)

        val s2 = byteArrayOf(OP_STORE_NP_TO_ENVIRONMENT, 0x02, 0x07, 0x0a)
        val m2 = assertNotNull(HbcRewriterUtils.decodeStoreEnv(s2, 0))
        assertEquals(2, m2.envReg)
        assertEquals(7, m2.slot)
        assertEquals(10, m2.valReg)

        val s3 = byteArrayOf(OP_STORE_TO_ENVIRONMENT_L, 0x03, 0x05, 0x01, 0x0b)
        val m3 = assertNotNull(HbcRewriterUtils.decodeStoreEnv(s3, 0))
        assertEquals(3, m3.envReg)
        assertEquals(0x0105, m3.slot)
        assertEquals(11, m3.valReg)
        assertEquals(5, m3.len)

        val s4 = byteArrayOf(OP_STORE_NP_TO_ENVIRONMENT_L, 0x04, 0x34, 0x12, 0x0c)
        val m4 = assertNotNull(HbcRewriterUtils.decodeStoreEnv(s4, 0))
        assertEquals(4, m4.envReg)
        assertEquals(0x1234, m4.slot)
        assertEquals(12, m4.valReg)

        assertNull(HbcRewriterUtils.decodeStoreEnv(byteArrayOf(OP_RET, 0x00), 0))
    }

    @Test
    fun `collectClosures filters regular, async, and generator closures accurately`() {
        val code = byteArrayOf(
            OP_CREATE_CLOSURE, 0x00, 0x01, 0x10, 0x00, // fn#16 (non-gen)
            OP_CREATE_CLOSURE_LONG_INDEX, 0x00, 0x01, 0x00, 0x01, 0x01, 0x00, // fn#65792 (non-gen)
            OP_CREATE_ASYNC_CLOSURE, 0x00, 0x01, 0x20, 0x00, // fn#32 (non-gen, async)
            OP_CREATE_GENERATOR_CLOSURE, 0x00, 0x01, 0x30, 0x00, // fn#48 (gen)
            OP_CREATE_GENERATOR_CLOSURE_LONG_INDEX, 0x00, 0x01, 0x01, 0x02, 0x01, 0x00, // fn#66049 (gen)
            OP_CREATE_GENERATOR, 0x00, 0x01, 0x40, 0x00, // fn#64 (gen)
        )
        assertEquals(listOf(16, 65792, 32), HbcRewriterUtils.collectClosures(code, generatorsOnly = false))
        assertEquals(listOf(48, 66049, 64), HbcRewriterUtils.collectClosures(code, generatorsOnly = true))
        assertEquals(listOf(16, 65792, 32, 48, 66049, 64), HbcRewriterUtils.collectClosures(code, generatorsOnly = null))
        assertEquals(listOf(16, 65792), HbcRewriterUtils.collectPlainCreateClosureTargets(code))
        assertEquals(listOf(16, 65792, 48, 66049, 64), HbcRewriterUtils.collectCreateClosureTargets(code))
        // Truncated trailing closure opcodes must not throw IndexOutOfBoundsException
        assertEquals(emptyList(), HbcRewriterUtils.collectCreateClosureTargets(byteArrayOf(OP_CREATE_CLOSURE, 0x00, 0x01)))
        assertEquals(emptyList(), HbcRewriterUtils.collectCreateClosureTargets(byteArrayOf(OP_CREATE_CLOSURE_LONG_INDEX, 0x00, 0x01, 0x02)))
    }

    @Test
    fun `environment slot lookup helpers resolve slots accurately`() {
        val code = byteArrayOf(
            OP_GET_ENVIRONMENT, 0x02, 0x00, // r2 = env[0]
            OP_LOAD_FROM_ENVIRONMENT, 0x03, 0x02, 0x07, // r3 = env[0][7]
            OP_GET_BY_ID_SHORT, 0x04, 0x03, 0x00, 0x2a, // r4 = r3.prop(42)
            OP_GET_ENVIRONMENT, 0x05, 0x01, // r5 = env[1]
            OP_LOAD_FROM_ENVIRONMENT_L, 0x06, 0x05, 0x09, 0x01, // r6 = env[1][265]
            OP_JSTRICT_NOT_EQUAL, 0x04, 0x03, 0x04, // if (r3 !== r4)
            OP_RET, 0x04,
        )
        assertEquals(7, HbcRewriterUtils.findFirstEnv0LoadSlot(code))
        assertEquals(7, HbcRewriterUtils.findEnvSlotBeforeGetById(code, envLevel = 0, targetStringId = 42))
        assertEquals(-1, HbcRewriterUtils.findEnvSlotBeforeGetById(code, envLevel = 0, targetStringId = 99))
        assertTrue(HbcRewriterUtils.hasLoadFromEnvSlot(code, envLevel = 0, targetSlot = 7))
        assertTrue(HbcRewriterUtils.hasLoadFromEnvSlot(code, envLevel = 1, targetSlot = 265))
        assertFalse(HbcRewriterUtils.hasLoadFromEnvSlot(code, envLevel = 1, targetSlot = 7))
        assertEquals(7, HbcRewriterUtils.extractCaptureStageEnvSlot(code, precaptureId = 42))
        assertEquals(-1, HbcRewriterUtils.extractCaptureStageEnvSlot(code, precaptureId = 99))
    }

    @Test
    fun `string-id operand readers decode short, standard, and long variants`() {
        val code = byteArrayOf(
            OP_LOAD_CONST_STRING, 0x00, 0x34, 0x12, // pc 0 -> 0x1234
            OP_LOAD_CONST_STRING_LONG_INDEX, 0x00, 0x05, 0x00, 0x01, 0x00, // pc 4 -> 0x10005
            OP_GET_BY_ID_SHORT, 0x01, 0x02, 0x00, 0x55, // pc 10 -> 0x55
            OP_GET_BY_ID, 0x01, 0x02, 0x00, 0x78, 0x05, // pc 15 -> 0x0578
            OP_GET_BY_ID_LONG, 0x01, 0x02, 0x00, 0x01, 0x02, 0x03, 0x00, // pc 21 -> 0x030201
            OP_PUT_NEW_OWN_BY_ID_SHORT, 0x01, 0x02, 0x33, // pc 29 -> 0x33
            OP_PUT_NEW_OWN_BY_ID, 0x01, 0x02, 0x44, 0x04, // pc 33 -> 0x0444
            OP_PUT_NEW_OWN_BY_ID_LONG, 0x01, 0x02, 0x0a, 0x0b, 0x01, 0x00, // pc 38 -> 0x010b0a
            OP_PUT_BY_ID, 0x01, 0x02, 0x00, 0x21, 0x03, // pc 45 -> 0x0321
            OP_PUT_BY_ID_LONG, 0x01, 0x02, 0x00, 0x04, 0x05, 0x02, 0x00, // pc 51 -> 0x020504
        )
        assertEquals(0x1234, HbcRewriterUtils.readLoadConstStringId(code, 0))
        assertEquals(0x10005, HbcRewriterUtils.readLoadConstStringId(code, 4))
        assertNull(HbcRewriterUtils.readLoadConstStringId(code, 10))
        assertNull(HbcRewriterUtils.readLoadConstStringId(code, 0, codeEnd = 0))
        assertNull(HbcRewriterUtils.readLoadConstStringId(code, -1))
        assertNull(HbcRewriterUtils.readLoadConstStringId(code, code.size))
        assertEquals(0x55, HbcRewriterUtils.readGetByIdStringId(code, 10))
        assertEquals(0x0578, HbcRewriterUtils.readGetByIdStringId(code, 15))
        assertEquals(0x030201, HbcRewriterUtils.readGetByIdStringId(code, 21))
        assertNull(HbcRewriterUtils.readGetByIdStringId(code, 0))
        assertEquals(0x33, HbcRewriterUtils.readPutNewOwnByIdStringId(code, 29))
        assertEquals(0x0444, HbcRewriterUtils.readPutNewOwnByIdStringId(code, 33))
        assertEquals(0x010b0a, HbcRewriterUtils.readPutNewOwnByIdStringId(code, 38))
        assertNull(HbcRewriterUtils.readPutNewOwnByIdStringId(code, 0))
        assertEquals(0x0321, HbcRewriterUtils.readPutByIdStringId(code, 45))
        assertEquals(0x020504, HbcRewriterUtils.readPutByIdStringId(code, 51))
        assertNull(HbcRewriterUtils.readPutByIdStringId(code, 0))
        assertNull(HbcRewriterUtils.readPutByIdStringId(code, -1))
        assertNull(HbcRewriterUtils.readPutByIdStringId(code, code.size))
        assertNull(HbcRewriterUtils.readPutByIdStringId(byteArrayOf(OP_PUT_BY_ID, 0x01, 0x02, 0x00), 0))
        assertNull(HbcRewriterUtils.readPutByIdStringId(byteArrayOf(OP_PUT_BY_ID_LONG, 0x01, 0x02, 0x00, 0x01), 0))
    }
}
