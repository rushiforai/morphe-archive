/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/shared/hermes/HbcRelocator.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / HBC v96 function relocation, exception-table shifting & jump widening

package app.zaxor.patches.locket.shared.hermes

import app.zaxor.patches.locket.shared.hermes.HbcDocument.Companion.FLAG_HAS_DEBUG_INFO
import app.zaxor.patches.locket.shared.hermes.HbcDocument.Companion.FLAG_HAS_EXCEPTION_HANDLER
import app.zaxor.patches.locket.shared.hermes.HbcDocument.Companion.MAX_SMALL_BYTECODE_SIZE
import app.zaxor.patches.locket.shared.hermes.HbcDocument.Companion.MAX_SMALL_FRAME_SIZE
import app.zaxor.patches.locket.shared.hermes.HbcDocument.Companion.MAX_SMALL_OFFSET

/** Outcome of relocating one or more Hermes functions into [HbcDocument]'s append tail. */
internal data class RelocationResult(
    val sites: List<AppliedSite>,
)

/**
 * Result of inserting a bytecode block via [HbcRelocator.insertAndAdjustJumpsWithMap], exposing both
 * the actual post-widening PC of the inserted block ([insertedAtPc]) and the exact mapping from
 * original instruction PCs to new instruction PCs ([origToNewPc]).
 */
internal class InsertionOutcome(
    val code: ByteArray,
    val insertedAtPc: Int,
    val origToNewPc: Map<Int, Int>,
)

internal object HbcRelocator {

    fun insertAndAdjustJumps(
        origCode: ByteArray,
        insertOff: Int,
        insertedBlock: ByteArray,
        label: String,
    ): ByteArray = insertAndAdjustJumpsWithMap(origCode, insertOff, insertedBlock, label).code

    /**
     * Inserts [insertedBlock] at [insertOff] inside [origCode], updating all relative jump offsets.
     * Automatically widens any `Addr8` short jump whose updated relative distance overflows
     * `[-128, 127]` into its 32-bit `*Long` opcode (+3 bytes) and re-converges all offsets.
     *
     * When [redirectTargetsAtInsertOff] is `true`, existing jumps in [origCode] targeting
     * [insertOff] land on the inserted block entry (`insertedAtPc`) rather than skipping past it.
     */
    fun insertAndAdjustJumpsWithMap(
        origCode: ByteArray,
        insertOff: Int,
        insertedBlock: ByteArray,
        label: String,
        redirectTargetsAtInsertOff: Boolean = false,
    ): InsertionOutcome {
        data class Insn(val origPc: Int, val raw: ByteArray, val jump: JumpMatch?)

        val insns = ArrayList<Insn>()
        var pos = 0
        while (pos < origCode.size) {
            require((origCode[pos].toInt() and 0xff) != 0x85) {
                "Cannot relocate bytecode containing SwitchImm (0x85) at +$pos in $label."
            }
            val len = HbcOpcodes.stepInstruction(origCode, pos, origCode.size)
            val jmp = HbcDecoder.decodeJump(origCode, pos, origCode.size)
            insns.add(Insn(pos, origCode.copyOfRange(pos, pos + len), jmp))
            pos += len
        }

        val widened = BooleanArray(insns.size)
        val newOffsets = IntArray(insns.size)
        var actualInsertedAtPc = 0

        fun recomputeOffsets(): Map<Int, Int> {
            val origToNew = HashMap<Int, Int>(insns.size + 1)
            var cursor = 0
            var inserted = false
            for (i in insns.indices) {
                val ins = insns[i]
                if (!inserted && ins.origPc >= insertOff) {
                    actualInsertedAtPc = cursor
                    cursor += insertedBlock.size
                    inserted = true
                }
                newOffsets[i] = cursor
                origToNew[ins.origPc] = cursor
                cursor += ins.raw.size + if (widened[i]) 3 else 0
            }
            if (!inserted) {
                actualInsertedAtPc = cursor
                cursor += insertedBlock.size
            }
            origToNew[origCode.size] = cursor
            return origToNew
        }

        fun resolvedJumpTarget(origToNew: Map<Int, Int>, targetRelPc: Int): Int {
            if (redirectTargetsAtInsertOff && targetRelPc == insertOff) {
                return actualInsertedAtPc
            }
            return origToNew[targetRelPc]
                ?: throw IllegalArgumentException("Unaligned jump target +$targetRelPc in $label.")
        }

        var origToNew = recomputeOffsets()
        var changed = true
        var guard = 0
        while (changed) {
            require(++guard <= insns.size + 4) { "Jump widening failed to converge in $label." }
            changed = false
            for (i in insns.indices) {
                val jmp = insns[i].jump ?: continue
                if (jmp.isLong || widened[i]) continue
                val newTgt = resolvedJumpTarget(origToNew, jmp.targetRelPc)
                val newRel = newTgt - newOffsets[i]
                if (newRel !in Byte.MIN_VALUE..Byte.MAX_VALUE) {
                    widened[i] = true
                    changed = true
                }
            }
            if (changed) origToNew = recomputeOffsets()
        }

        val out = ByteArrayList(origCode.size + insertedBlock.size + 32)
        var inserted = false
        for (i in insns.indices) {
            val ins = insns[i]
            if (!inserted && ins.origPc >= insertOff) {
                out.addBytes(insertedBlock)
                inserted = true
            }
            val jmp = ins.jump
            if (jmp == null) {
                out.addBytes(ins.raw)
            } else {
                val newTgt = resolvedJumpTarget(origToNew, jmp.targetRelPc)
                val newRel = newTgt - newOffsets[i]
                if (jmp.isLong) {
                    out.addByte(ins.raw[0])
                    out.addI32Le(newRel)
                    if (ins.raw.size > 5) out.addBytes(ins.raw, 5, ins.raw.size - 5)
                } else if (widened[i]) {
                    out.addByte(HbcOpcodes.widenJumpOpcode(ins.raw[0]))
                    out.addI32Le(newRel)
                    if (ins.raw.size > 2) out.addBytes(ins.raw, 2, ins.raw.size - 2)
                } else {
                    out.addByte(ins.raw[0])
                    out.addByte(newRel)
                    if (ins.raw.size > 2) out.addBytes(ins.raw, 2, ins.raw.size - 2)
                }
            }
        }
        if (!inserted) {
            out.addBytes(insertedBlock)
        }
        return InsertionOutcome(
            code = out.toByteArray(),
            insertedAtPc = actualInsertedAtPc,
            origToNewPc = origToNew,
        )
    }

    /**
     * Composes one or more sequential [InsertionOutcome.origToNewPc] maps into a single
     * `origPc -> finalPc` map, optionally shifting every mapped PC by a prepended [delta] (e.g.
     * prologue length) so relocated exception handler tables stay exact across multi-insertion rewrites.
     */
    fun composePcMap(vararg maps: Map<Int, Int>, delta: Int = 0): Map<Int, Int> {
        if (maps.isEmpty()) return emptyMap()
        val result = HashMap<Int, Int>(maps[0].size)
        for ((origPc, firstMapped) in maps[0]) {
            var cur = firstMapped
            var valid = true
            for (i in 1 until maps.size) {
                val next = maps[i][cur]
                if (next == null) {
                    valid = false
                    break
                }
                cur = next
            }
            if (valid) {
                result[origPc] = cur + delta
            }
        }
        return result
    }

    /** Reads `(start, end, target)` exception-handler triples for [orig], or empty if none exist. */
    fun readExceptionHandlers(doc: HbcDocument, orig: FunctionMeta): List<Triple<Int, Int, Int>> {
        if ((orig.flags and FLAG_HAS_EXCEPTION_HANDLER) == 0) return emptyList()
        val origInfoOff = orig.infoOffset
        require(origInfoOff in 0..(doc.contentEnd - 4)) {
            "fn#${orig.index} has out-of-range exception table offset $origInfoOff."
        }
        val excCount = doc.u32Le(origInfoOff).toInt()
        require(excCount in 1..64 && origInfoOff + 4 + excCount * 12 <= doc.contentEnd) {
            "fn#${orig.index} has invalid exception handler count $excCount."
        }
        val result = ArrayList<Triple<Int, Int, Int>>(excCount)
        for (i in 0 until excCount) {
            val base = origInfoOff + 4 + i * 12
            val start = doc.u32Le(base).toInt()
            val end = doc.u32Le(base + 4).toInt()
            val target = doc.u32Le(base + 8).toInt()
            require(start in 0..orig.codeSize && end in start..orig.codeSize && target in 0..orig.codeSize) {
                "fn#${orig.index} exception entry #$i ($start,$end,$target) out of range 0..${orig.codeSize}."
            }
            result.add(Triple(start, end, target))
        }
        return result
    }

    /**
     * Validates [newCode] (and any shifted exception handlers), appends them into [doc]'s growable
     * tail without copying the whole bundle, updates the `SmallFuncHeader` in-place, and refreshes
     * [doc]'s function index.
     */
    fun relocateSmallFunction(
        doc: HbcDocument,
        orig: FunctionMeta,
        newCode: ByteArray,
        newFrameSize: Int,
        newHighestReadCacheIndex: Int,
        siteLabel: String,
        exceptionHandlerDelta: Int = 0,
        exceptionHandlerMap: Map<Int, Int>? = null,
        explicitExceptionHandlers: List<Triple<Int, Int, Int>>? = null,
        newEnvSize: Int = orig.envSize,
        newParamCount: Int = orig.paramCount,
    ): RelocationResult {
        require(!orig.overflowed) {
            "Relocated fn#${orig.index} ($siteLabel) unexpectedly uses LargeFuncHeader."
        }
        require(newFrameSize <= MAX_SMALL_FRAME_SIZE) {
            "Relocated fn#${orig.index} frameSize ($newFrameSize) exceeds SmallFuncHeader max ($MAX_SMALL_FRAME_SIZE)."
        }
        require(newEnvSize in orig.envSize..0xff) {
            "Relocated fn#${orig.index} ($siteLabel) envSize ($newEnvSize) out of range [${orig.envSize}, 255]."
        }
        require(newParamCount in 1..0x7f) {
            "Relocated fn#${orig.index} ($siteLabel) paramCount ($newParamCount) out of SmallFuncHeader range [1, 127]."
        }
        if (newFrameSize != orig.frameSize) {
            require(!HbcDecoder.containsStackTopCallOp(newCode)) {
                "Cannot change frameSize (${orig.frameSize} -> $newFrameSize) on fn#${orig.index} when relocated code contains stack-top Call/Construct/CallBuiltin opcodes."
            }
        }
        require(newCode.size <= MAX_SMALL_BYTECODE_SIZE) {
            "Relocated fn#${orig.index} code size (${newCode.size}) exceeds SmallFuncHeader max ($MAX_SMALL_BYTECODE_SIZE)."
        }

        val hasExc = (orig.flags and FLAG_HAS_EXCEPTION_HANDLER) != 0
        var shiftedExcWords: IntArray? = null
        val shiftedExcTriples = ArrayList<Triple<Int, Int, Int>>()
        if (hasExc) {
            require((orig.flags and FLAG_HAS_DEBUG_INFO) == 0) {
                "Relocated fn#${orig.index} cannot relocate exception handlers together with debug info."
            }
            val resolvedHandlers = if (explicitExceptionHandlers != null) {
                require(explicitExceptionHandlers.isNotEmpty()) {
                    "Explicit exception handlers for fn#${orig.index} must not be empty."
                }
                explicitExceptionHandlers
            } else {
                readExceptionHandlers(doc, orig).map { (start, end, target) ->
                    Triple(
                        exceptionHandlerMap?.getValue(start) ?: (start + exceptionHandlerDelta),
                        exceptionHandlerMap?.getValue(end) ?: (end + exceptionHandlerDelta),
                        exceptionHandlerMap?.getValue(target) ?: (target + exceptionHandlerDelta),
                    )
                }
            }
            val words = IntArray(1 + resolvedHandlers.size * 3)
            words[0] = resolvedHandlers.size
            for ((i, handler) in resolvedHandlers.withIndex()) {
                val (newStart, newEnd, newTarget) = handler
                words[1 + i * 3] = newStart
                words[1 + i * 3 + 1] = newEnd
                words[1 + i * 3 + 2] = newTarget
                shiftedExcTriples.add(handler)
            }
            shiftedExcWords = words
        }

        HbcValidator.validateFunction(
            doc = doc,
            code = newCode,
            frameSize = newFrameSize,
            highestReadCacheIndex = newHighestReadCacheIndex,
            exceptionHandlers = shiftedExcTriples,
        )

        val relocOff = doc.appendAligned4(newCode)
        require(relocOff <= MAX_SMALL_OFFSET) {
            "Relocated fn#${orig.index} offset ($relocOff) exceeds SmallFuncHeader max ($MAX_SMALL_OFFSET)."
        }

        val newInfoOff = if (shiftedExcWords != null) {
            val infoOff = doc.appendAligned4U32Array(shiftedExcWords)
            require(infoOff <= MAX_SMALL_OFFSET) {
                "Relocated fn#${orig.index} exception table offset ($infoOff) exceeds SmallFuncHeader max."
            }
            infoOff
        } else {
            orig.infoOffset
        }

        doc.writeSmallFuncRelocationHeader(
            funcIdx = orig.index,
            orig = orig,
            newOffset = relocOff,
            newSize = newCode.size,
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = newHighestReadCacheIndex,
            newInfoOffset = newInfoOff,
            newEnvSize = newEnvSize,
            newParamCount = newParamCount,
        )

        val updatedMeta = doc.readFunctionMeta(orig.index)
        doc.refreshFunction(updatedMeta)
        return RelocationResult(
            sites = listOf(
                AppliedSite(
                    label = siteLabel,
                    functionIndex = orig.index,
                    patchOffset = relocOff,
                    byteCount = newCode.size,
                    register = newFrameSize,
                ),
            ),
        )
    }
}
