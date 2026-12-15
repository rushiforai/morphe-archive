/*
 * Rambler Bangla - Unlimited Undo History patch for Gboard.
 *
 * Ported and adapted from PixelBoard (Akshay Kadam, @Akshayykadam)
 * Repository: https://github.com/Akshayykadam/PixelBoard
 * Licensed under the GNU General Public License v3.0 (GPL-3.0).
 */
package dev.abotmaker.ramblerenhancements.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

private const val UNDO_OFFER_TRACE_NAME = "UndoStack.offer"
private const val MONOTONIC_CHUNK_ASSERT_MSG = "Chunk ID must be monotonically incremental"
private const val UNDO_BUFFER_CHAR_CAP = 0x10000L
private const val UNLIMITED_UNDO_TOGGLE_METHOD = "isUnlimitedUndoEnabled"

private val NARROW_IGET_OPCODES = setOf(
    Opcode.IGET, Opcode.IGET_BOOLEAN, Opcode.IGET_BYTE, Opcode.IGET_CHAR, Opcode.IGET_SHORT,
)
private val NARROW_SGET_OR_CONST_OPCODES = setOf(
    Opcode.SGET, Opcode.SGET_BOOLEAN, Opcode.SGET_BYTE, Opcode.SGET_CHAR, Opcode.SGET_SHORT,
    Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST, Opcode.CONST_HIGH16,
)

internal val gboardUnlimitedUndoBytecodePatch = bytecodePatch(
    description = "Bypass chunk-count and 65,536-character eviction loops in Gboard's UndoStack.offer.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(ramblerSharedExtensionPatch)

    execute {
        val offerMethod = findMethodWithStrings(UNDO_OFFER_TRACE_NAME, MONOTONIC_CHUNK_ASSERT_MSG)
            ?: throw PatchException("FAIL-CLOSED: Could not locate Gboard UndoStack.offer method")
        if (!installUnlimitedUndoHook(offerMethod) && !offerMethod.isUnlimitedUndoAlreadyPatched()) {
            throw PatchException(
                "FAIL-CLOSED: Could not match UndoStack.offer eviction loop in " +
                    "${offerMethod.definingClass}->${offerMethod.name}",
            )
        }
    }
}

@Suppress("unused")
val gboardUnlimitedUndoPatch = ramblerFeaturePatch(
    name = "Unlimited Undo History",
    description = "Removes Gboard's chunk-count and 65,536-character Undo stack eviction caps " +
        "with a live Settings toggle so long typing/dictation sessions stay undoable (ported from " +
        "PixelBoard, GPL-3.0). Verified on Gboard 18.5.4 (current GboardWu target); newer " +
        "versions are best-effort and unverified.",
    feature = RamblerFeature.UNLIMITED_UNDO,
    gboardUnlimitedUndoResourcePatch,
    gboardUnlimitedUndoBytecodePatch,
)

private data class UndoOfferAnchors(
    val addLastIdx: Int,
    val postEvictIdx: Int,
    val resolvedSizeReg: Int,
    val resolvedObjReg: Int,
)

private fun findUndoOfferAnchors(instructions: List<Instruction>): UndoOfferAnchors? {
    val monotonicIdx = instructions.indexOfFirst { it.stringRefOrNull == MONOTONIC_CHUNK_ASSERT_MSG }
    if (monotonicIdx < 0) return null

    val addLastIdx = ((monotonicIdx + 1) until minOf(instructions.size, monotonicIdx + 30)).firstOrNull { idx ->
        instructions[idx].isInvokeVirtual() &&
            instructions[idx].methodRefIf(name = "addLast", params = listOf(TYPE_OBJECT), returnType = "V") != null
    } ?: return null

    val charCapIdx = ((addLastIdx + 1) until instructions.size)
        .firstOrNull { instructions[it].literalLongValue() == UNDO_BUFFER_CHAR_CAP } ?: return null

    val lastRemoveFirstIdx = ((charCapIdx + 1) until minOf(instructions.size, charCapIdx + 60)).lastOrNull { idx ->
        instructions[idx].isInvokeVirtual() &&
            instructions[idx].methodRefIf(name = "removeFirst", params = emptyList(), returnType = TYPE_OBJECT) != null
    } ?: return null

    for (idx in (lastRemoveFirstIdx + 1) until minOf(instructions.size - 2, lastRemoveFirstIdx + 20)) {
        val iget = instructions[idx] as? TwoRegisterInstruction ?: continue
        val addLit = instructions[idx + 1] as? TwoRegisterInstruction ?: continue
        val valueOf = instructions[idx + 2]
        if (iget.fieldRefIf(Opcode.IGET, type = "I") == null ||
            addLit.opcode != Opcode.ADD_INT_LIT8 ||
            addLit.literalIntValue() != -1 ||
            addLit.registerB != iget.registerA ||
            !valueOf.isInvokeStatic() ||
            !valueOf.isExactMethodRef("Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;")
        ) continue
        return UndoOfferAnchors(addLastIdx, idx, iget.registerA, iget.registerB)
    }
    return null
}

internal fun installUnlimitedUndoHook(method: MutableMethod): Boolean {
    val implementation = method.implementation ?: return false
    val instructions = implementation.instructions.toList()
    if (method.isUnlimitedUndoAlreadyPatched()) return false

    val anchors = findUndoOfferAnchors(instructions) ?: return false
    val nextInstruction = instructions.getOrNull(anchors.addLastIdx + 1) ?: return false
    if (nextInstruction.isGoto()) return false

    val postEvictTarget = instructions[anchors.postEvictIdx]
    val sizeReg = anchors.resolvedSizeReg
    val canLiveToggle = sizeReg in 0..15 &&
        anchors.resolvedObjReg != sizeReg &&
        writesRegisterWithoutReadingIt(nextInstruction, sizeReg) &&
        writesRegisterWithoutReadingIt(postEvictTarget, sizeReg) &&
        isRegisterDeadAt(implementation, anchors.addLastIdx + 1, sizeReg) &&
        isRegisterDeadAt(implementation, anchors.postEvictIdx, sizeReg)

    val snippet = if (canLiveToggle) {
        """
            invoke-static {}, $FLAG_RUNTIME_TYPE->$UNLIMITED_UNDO_TOGGLE_METHOD()Z
            move-result v$sizeReg
            if-nez v$sizeReg, :rambler_undo_post_evict
        """.trimIndent()
    } else {
        "goto/16 :rambler_undo_post_evict"
    }
    method.addInstructionsWithLabels(
        anchors.addLastIdx + 1,
        snippet,
        ExternalLabel("rambler_undo_post_evict", postEvictTarget),
    )
    return true
}

internal fun MutableMethod.isUnlimitedUndoAlreadyPatched(): Boolean {
    val instructions = implementation?.instructions?.toList() ?: return false
    if (hasMethodCall(FLAG_RUNTIME_TYPE, UNLIMITED_UNDO_TOGGLE_METHOD)) return true

    val anchors = findUndoOfferAnchors(instructions) ?: return false
    val jumpIdx = anchors.addLastIdx + 1
    if (instructions.getOrNull(jumpIdx)?.isGoto() != true) return false
    val codeAddrs = instructions.buildCodeAddresses()
    return instructions.resolveBranchTargetIndex(codeAddrs, jumpIdx) == anchors.postEvictIdx
}

private fun writesRegisterWithoutReadingIt(instruction: Instruction, targetReg: Int): Boolean =
    when (instruction.opcode) {
        in NARROW_IGET_OPCODES -> {
            val twoReg = instruction as? TwoRegisterInstruction ?: return false
            twoReg.registerA == targetReg && twoReg.registerB != targetReg
        }
        in NARROW_SGET_OR_CONST_OPCODES -> (instruction as? OneRegisterInstruction)?.registerA == targetReg
        else -> false
    }
