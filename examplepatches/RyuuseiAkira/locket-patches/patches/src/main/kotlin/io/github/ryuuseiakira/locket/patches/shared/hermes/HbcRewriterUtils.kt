// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/shared/hermes/HbcRewriterUtils.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Shared Hermes bytecode inspection & relocation utilities

package io.github.ryuuseiakira.locket.patches.shared.hermes

import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDocument.Companion.FLAG_HAS_DEBUG_INFO
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CREATE_CLOSURE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CREATE_CLOSURE_LONG_INDEX
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CREATE_GENERATOR
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CREATE_GENERATOR_CLOSURE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CREATE_GENERATOR_CLOSURE_LONG_INDEX
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CREATE_GENERATOR_LONG_INDEX
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_GET_ENVIRONMENT
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JSTRICT_NOT_EQUAL
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JSTRICT_NOT_EQUAL_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_RET

/** Four fresh scratch registers allocated above a function's live register range plus the expanded frame size. */
internal data class ScratchQuad(
    val r0: Int,
    val r1: Int,
    val r2: Int,
    val r3: Int,
    val newFrameSize: Int,
)

/**
 * Shared low-level bytecode inspection, register allocation, and relocation helpers used across
 * Hermes HBC v96 rewriters.
 */
internal object HbcRewriterUtils {

    /** Walks [code] instruction-by-instruction and returns the starting PC of every instruction. */
    fun collectInsnPcs(code: ByteArray): IntArray {
        val pcs = ArrayList<Int>(code.size / 3 + 1)
        var pos = 0
        while (pos < code.size) {
            pcs.add(pos)
            pos += HbcOpcodes.stepInstruction(code, pos, code.size)
        }
        return pcs.toIntArray()
    }

    /**
     * Scans every instruction in [origCode] via [HbcDecoder.maxUsedLocalRegister] to compute the
     * highest register operand index referenced anywhere in the function, clamped to
     * `(frameSize - 1).coerceAtLeast(0)`.
     */
    fun maxReferencedReg(origCode: ByteArray, frameSize: Int): Int {
        val maxReg = HbcDecoder.maxUsedLocalRegister(origCode)
        val upperBound = (frameSize - 1).coerceAtLeast(0)
        return if (maxReg >= 0) minOf(maxReg, upperBound) else upperBound
    }

    /**
     * Collects target function indices from closure creation opcodes via
     * [HbcDecoder.collectChildClosures], filtered by [generatorsOnly] (`false` = regular + async
     * closures, `true` = generator closures + `CreateGenerator`, `null` = all closure opcodes).
     */
    fun collectClosures(code: ByteArray, generatorsOnly: Boolean? = false): List<Int> =
        HbcDecoder.collectChildClosures(code, generatorsOnly)

    /**
     * Collects target function indices strictly from plain `CreateClosure` and
     * `CreateClosureLongIndex` instructions (excluding async and generator closures).
     */
    fun collectPlainCreateClosureTargets(code: ByteArray): List<Int> {
        val result = ArrayList<Int>()
        var pos = 0
        while (pos < code.size) {
            val op = code[pos]
            val len = HbcOpcodes.stepInstruction(code, pos, code.size)
            when (op) {
                OP_CREATE_CLOSURE -> if (pos + 5 <= code.size) {
                    result.add(HbcOpcodes.readU16Le(code, pos + 3))
                }
                OP_CREATE_CLOSURE_LONG_INDEX -> if (pos + 7 <= code.size) {
                    result.add(HbcOpcodes.readI32Le(code, pos + 3))
                }
            }
            pos += len
        }
        return result
    }

    /**
     * Collects target function indices from `CreateClosure`, `CreateGeneratorClosure`, and
     * `CreateGenerator` (excluding `CreateAsyncClosure`, unlike [collectClosures]).
     */
    fun collectCreateClosureTargets(code: ByteArray): List<Int> {
        val result = ArrayList<Int>()
        var pos = 0
        while (pos < code.size) {
            val op = code[pos]
            val len = HbcOpcodes.stepInstruction(code, pos, code.size)
            when (op) {
                OP_CREATE_CLOSURE, OP_CREATE_GENERATOR_CLOSURE, OP_CREATE_GENERATOR ->
                    if (pos + 5 <= code.size) {
                        result.add(HbcOpcodes.readU16Le(code, pos + 3))
                    }
                OP_CREATE_CLOSURE_LONG_INDEX, OP_CREATE_GENERATOR_CLOSURE_LONG_INDEX, OP_CREATE_GENERATOR_LONG_INDEX ->
                    if (pos + 7 <= code.size) {
                        result.add(HbcOpcodes.readI32Le(code, pos + 3))
                    }
            }
            pos += len
        }
        return result
    }

    /**
     * Locates the single `Ret` instruction in [code] and returns `(retPc to retReg)`.
     * Throws [IllegalStateException] if [code] contains zero or multiple `Ret` instructions.
     */
    fun findUniqueRet(code: ByteArray, label: String): Pair<Int, Int> {
        var retPc = -1
        var retReg = -1
        var pos = 0
        while (pos < code.size) {
            if (code[pos] == OP_RET) {
                check(retPc < 0) { "Expected single Ret in $label, found multiple." }
                retPc = pos
                retReg = code[pos + 1].toInt() and 0xff
            }
            pos += HbcOpcodes.stepInstruction(code, pos, code.size)
        }
        check(retPc >= 0) { "Could not locate Ret instruction in $label." }
        return retPc to retReg
    }

    /** Decodes all 4 Hermes environment store opcodes (`Store[NP]ToEnvironment[L]`) at [pos]. */
    fun decodeStoreEnv(code: ByteArray, pos: Int): StoreEnvMatch? =
        HbcDecoder.decodeStoreEnv(code, pos, code.size)

    /** Reads the `(lhsReg, rhsReg)` register operands of a short or long binary conditional jump at [pos]. */
    fun readBinaryJumpRegs(code: ByteArray, pos: Int): Pair<Int, Int> {
        val op = code[pos]
        return if (HbcOpcodes.isShortJumpOpcode(op)) {
            (code[pos + 2].toInt() and 0xff) to (code[pos + 3].toInt() and 0xff)
        } else {
            (code[pos + 5].toInt() and 0xff) to (code[pos + 6].toInt() and 0xff)
        }
    }

    /**
     * Finds the environment slot loaded from [envLevel] whose result register immediately serves as
     * the object operand of a `GetById` referencing [targetStringId], or `-1` if not found.
     */
    fun findEnvSlotBeforeGetById(code: ByteArray, envLevel: Int, targetStringId: Int): Int {
        var pos = 0
        var envReg = -1
        var lastReg = -1
        var lastSlot = -1
        while (pos < code.size) {
            val op = code[pos]
            val len = HbcOpcodes.stepInstruction(code, pos, code.size)
            if (op == OP_GET_ENVIRONMENT) {
                val dst = code[pos + 1].toInt() and 0xff
                val lvl = code[pos + 2].toInt() and 0xff
                if (lvl == envLevel) envReg = dst
            } else {
                val load = HbcDecoder.decodeLoadFromEnvironment(code, pos)
                if (load != null && load.envReg == envReg) {
                    lastReg = load.dstReg
                    lastSlot = load.slot
                }
            }
            val get = HbcDecoder.decodeGetById(code, pos)
            if (get != null && get.stringId == targetStringId && get.objReg == lastReg && lastSlot >= 0) {
                return lastSlot
            }
            pos += len
        }
        return -1
    }

    /** Returns `true` if [code] loads [targetSlot] from an environment obtained at [envLevel]. */
    fun hasLoadFromEnvSlot(code: ByteArray, envLevel: Int, targetSlot: Int): Boolean {
        var envReg = -1
        var pos = 0
        while (pos < code.size) {
            val op = code[pos]
            if (op == OP_GET_ENVIRONMENT && (code[pos + 2].toInt() and 0xff) == envLevel) {
                envReg = code[pos + 1].toInt() and 0xff
            } else {
                val load = HbcDecoder.decodeLoadFromEnvironment(code, pos)
                if (load != null && load.envReg == envReg && load.slot == targetSlot) return true
            }
            pos += HbcOpcodes.stepInstruction(code, pos, code.size)
        }
        return false
    }

    /** Returns the first slot index loaded from `env[0]` in [code], or `-1` if none is found. */
    fun findFirstEnv0LoadSlot(code: ByteArray): Int {
        var env0Reg = -1
        var pos = 0
        while (pos < code.size) {
            val op = code[pos]
            if (op == OP_GET_ENVIRONMENT && (code[pos + 2].toInt() and 0xff) == 0) {
                env0Reg = code[pos + 1].toInt() and 0xff
            } else {
                val load = HbcDecoder.decodeLoadFromEnvironment(code, pos)
                if (load != null && load.envReg == env0Reg) return load.slot
            }
            pos += HbcOpcodes.stepInstruction(code, pos, code.size)
        }
        return -1
    }

    /**
     * Scans a `Home` `captureStage` `useEffect` body to resolve the `env[0]` slot holding
     * `captureStage` by matching `captureStage !== CaptureStage.PRECAPTURE`, or `-1` if not found.
     */
    fun extractCaptureStageEnvSlot(effectCode: ByteArray, precaptureId: Int): Int {
        var env0Reg = -1
        val regToSlot = HashMap<Int, Int>()
        var precaptureReg = -1
        var pos = 0
        while (pos < effectCode.size) {
            val op = effectCode[pos]
            val len = HbcOpcodes.stepInstruction(effectCode, pos, effectCode.size)
            if (op == OP_GET_ENVIRONMENT) {
                val dst = effectCode[pos + 1].toInt() and 0xff
                val lvl = effectCode[pos + 2].toInt() and 0xff
                if (lvl == 0) env0Reg = dst
            } else {
                val load = HbcDecoder.decodeLoadFromEnvironment(effectCode, pos)
                if (load != null && load.envReg == env0Reg) {
                    regToSlot[load.dstReg] = load.slot
                }
                val get = HbcDecoder.decodeGetById(effectCode, pos)
                if (get != null && get.stringId == precaptureId) {
                    precaptureReg = get.dstReg
                }
                if ((op == OP_JSTRICT_NOT_EQUAL || op == OP_JSTRICT_NOT_EQUAL_LONG) && precaptureReg >= 0) {
                    val (lhs, rhs) = readBinaryJumpRegs(effectCode, pos)
                    val stageReg = when {
                        lhs == precaptureReg -> rhs
                        rhs == precaptureReg -> lhs
                        else -> -1
                    }
                    if (stageReg >= 0) {
                        regToSlot[stageReg]?.let { return it }
                    }
                }
            }
            pos += len
        }
        return -1
    }

    /** Reads the string table ID from `LoadConstString[LongIndex]` at [pos], or `null` otherwise. */
    fun readLoadConstStringId(code: ByteArray, pos: Int, codeEnd: Int = code.size): Int? =
        HbcDecoder.readLoadConstStringId(code, pos, codeEnd)

    /** Reads the string table ID from `GetById[Short|Long]` at [pos], or `null` otherwise. */
    fun readGetByIdStringId(code: ByteArray, pos: Int): Int? =
        HbcDecoder.decodeGetById(code, pos)?.stringId

    /** Reads the string table ID from `PutNewOwnById[Short|Long]` at [pos], or `null` otherwise. */
    fun readPutNewOwnByIdStringId(code: ByteArray, pos: Int): Int? =
        HbcDecoder.decodePutNewOwnById(code, pos)?.stringId

    /** Reads the string table ID from `PutById[Long]` at [pos], or `null` otherwise. */
    fun readPutByIdStringId(code: ByteArray, pos: Int): Int? =
        HbcDecoder.decodePutById(code, pos)?.stringId

    /**
     * Validates that [fn] is a non-overflowed `SmallFuncHeader` without debug info, and optionally
     * verifies that [code] contains no stack-top call opcodes before frame-size expansion.
     */
    fun requireSmallMutableFn(
        fn: FunctionMeta,
        label: String,
        rejectStackTopCalls: Boolean = false,
        code: ByteArray? = null,
    ) {
        require((fn.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "Expected function without debug info for $label (fn#${fn.index})."
        }
        if (rejectStackTopCalls) {
            val bytecode = requireNotNull(code) {
                "Bytecode must be provided when rejectStackTopCalls=true for $label (fn#${fn.index})."
            }
            require(!HbcDecoder.containsStackTopCallOp(bytecode)) {
                "Function $label (fn#${fn.index}) contains stack-top Call/Construct/CallBuiltin opcodes."
            }
        }
    }

    /** Writes a signed 32-bit little-endian integer [value] into [buf] at [offset]. */
    fun writeI32Le(buf: ByteArray, offset: Int, value: Int) {
        buf[offset] = (value and 0xff).toByte()
        buf[offset + 1] = ((value ushr 8) and 0xff).toByte()
        buf[offset + 2] = ((value ushr 16) and 0xff).toByte()
        buf[offset + 3] = ((value ushr 24) and 0xff).toByte()
    }

    /**
     * Allocates [count] = 4 guaranteed-dead fresh registers above the highest register referenced
     * anywhere in [origCode], expanding `frameSize` to accommodate both [callSlots] and any
     * existing fixed-arity outgoing call slots in [origCode].
     *
     * Note on consolidation: compared to `AlwaysOnTorchRewriter`'s pre-extraction private copy
     * (which used `callSlots` directly without scanning [origCode]), this unified helper
     * deliberately tightens the lower bound via `maxOf(callSlots, HbcOpcodes.maxFixedCallOutgoingSlots(origCode))`
     * (matching [CommandChannelRewriter] / [CameraControlsRewriter]) so newly allocated high scratch registers can never overlap
     * an existing `Call3`/`Call4` outgoing frame region at `[frameSize - N .. frameSize - 1]`.
     */
    fun allocateFreshScratchRegs(
        orig: FunctionMeta,
        origCode: ByteArray,
        count: Int = 4,
        callSlots: Int,
    ): ScratchQuad {
        require(count == 4)
        val base = maxReferencedReg(origCode, orig.frameSize) + 1
        val effectiveCallSlots = maxOf(callSlots, HbcOpcodes.maxFixedCallOutgoingSlots(origCode))
        val newFrameSize = maxOf(orig.frameSize, base + count + effectiveCallSlots)
        require(newFrameSize <= 0xff) {
            "Expanded frameSize=$newFrameSize for fn#${orig.index} exceeds 8-bit Reg8 limit (255)."
        }
        return ScratchQuad(base, base + 1, base + 2, base + 3, newFrameSize)
    }

    /** Convenience delegate to [HbcRelocator.insertMultipleAndAdjustJumps]. */
    fun insertMultipleAndAdjustJumps(
        origCode: ByteArray,
        insertions: List<InsertionSite>,
        label: String,
    ): MultiInsertionOutcome = HbcRelocator.insertMultipleAndAdjustJumps(origCode, insertions, label)

    /**
     * Delegates to [RNFBConfigGuardRewriter.guardFunctionBodyWithFallback] for stubs that do not
     * need the cached `RNFBConfigModule` constants register parameter.
     */
    fun guardWithFallback(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        orig: FunctionMeta,
        configKey: String,
        siteLabel: String,
        minFrameSize: Int,
        emitStub: (asm: HbcAssembler, lblOrig: HbcAssembler.Label) -> Unit,
    ): RelocationResult = RNFBConfigGuardRewriter.guardFunctionBodyWithFallback(
        doc = doc,
        stringIds = stringIds,
        orig = orig,
        configKey = configKey,
        siteLabel = siteLabel,
        minFrameSize = minFrameSize,
    ) { asm, lblOrig, _ -> emitStub(asm, lblOrig) }
}
