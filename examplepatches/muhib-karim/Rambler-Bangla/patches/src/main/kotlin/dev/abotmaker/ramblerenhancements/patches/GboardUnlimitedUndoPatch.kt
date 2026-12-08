/*
 * Rambler Bangla - Unlimited Undo History patch for Gboard.
 *
 * Ported and adapted from PixelBoard (Akshay Kadam, @Akshayykadam)
 * Repository: https://github.com/Akshayykadam/PixelBoard
 * Licensed under the GNU General Public License v3.0 (GPL-3.0).
 */
package dev.abotmaker.ramblerenhancements.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val UNDO_OFFER_TRACE_NAME = "UndoStack.offer"
private const val MONOTONIC_CHUNK_ASSERT_MSG = "Chunk ID must be monotonically incremental"
private const val UNDO_BUFFER_CHAR_CAP = 0x10000L
private const val UNLIMITED_UNDO_TOGGLE_METHOD = "isUnlimitedUndoEnabled"

internal val gboardUnlimitedUndoBytecodePatch = bytecodePatch(
    description = "Bypass chunk-count and 65,536-character eviction loops in Gboard's UndoStack.offer.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(ramblerSharedExtensionPatch)

    execute {
        val offerMethod = findUndoOfferMethod(
            UNDO_OFFER_TRACE_NAME,
            MONOTONIC_CHUNK_ASSERT_MSG,
        ) ?: throw PatchException(
            "FAIL-CLOSED: Could not locate Gboard UndoStack.offer method",
        )
        if (!installUnlimitedUndoHook(offerMethod) && !offerMethod.isUnlimitedUndoAlreadyPatched()) {
            throw PatchException(
                "FAIL-CLOSED: Could not match UndoStack.offer eviction loop in " +
                    "${offerMethod.definingClass}->${offerMethod.name}",
            )
        }
    }
}

@Suppress("unused")
val gboardUnlimitedUndoPatch = bytecodePatch(
    name = "Unlimited Undo History",
    description = "Removes Gboard's chunk-count and 65,536-character Undo stack eviction caps " +
        "with a live Settings toggle so long typing/dictation sessions stay undoable (ported from " +
        "PixelBoard, GPL-3.0). Verified on Gboard 18.5.4 (current GboardWu target); newer " +
        "versions are best-effort and unverified.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(
        ramblerSharedExtensionPatch,
        ramblerSharedSettingsResourcePatch,
        gboardUnlimitedUndoResourcePatch,
        gboardUnlimitedUndoBytecodePatch,
    )

    execute {
        RamblerPatchStateStore.state(this).selectedFeatures.add(RamblerFeature.UNLIMITED_UNDO)
    }
}

internal fun installUnlimitedUndoHook(method: MutableMethod): Boolean {
    val instructions = method.implementation?.instructions?.toList() ?: return false
    if (method.isUnlimitedUndoAlreadyPatched()) return false

    val monotonicIdx = instructions.indexOfFirst { instruction ->
        ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string ==
            MONOTONIC_CHUNK_ASSERT_MSG
    }
    if (monotonicIdx < 0) return false

    val addLastIdx = (monotonicIdx + 1 until minOf(instructions.size, monotonicIdx + 30))
        .firstOrNull { index ->
            val instruction = instructions[index]
            if (instruction.opcode != Opcode.INVOKE_VIRTUAL &&
                instruction.opcode != Opcode.INVOKE_VIRTUAL_RANGE
            ) {
                return@firstOrNull false
            }
            val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                ?: return@firstOrNull false
            ref.name == "addLast" &&
                ref.parameterTypes.map { it.toString() } == listOf("Ljava/lang/Object;") &&
                ref.returnType == "V"
        } ?: return false

    val nextInstruction = instructions.getOrNull(addLastIdx + 1) ?: return false
    if (nextInstruction.opcode == Opcode.GOTO ||
        nextInstruction.opcode == Opcode.GOTO_16 ||
        nextInstruction.opcode == Opcode.GOTO_32
    ) {
        return false
    }

    val charCapIdx = (addLastIdx + 1 until instructions.size).firstOrNull { index ->
        val instruction = instructions[index]
        when (instruction) {
            is NarrowLiteralInstruction -> instruction.narrowLiteral.toLong() == UNDO_BUFFER_CHAR_CAP
            is WideLiteralInstruction -> instruction.wideLiteral == UNDO_BUFFER_CHAR_CAP
            else -> false
        }
    } ?: return false

    val lastRemoveFirstIdx = (charCapIdx + 1 until minOf(instructions.size, charCapIdx + 60))
        .lastOrNull { index ->
            val instruction = instructions[index]
            if (instruction.opcode != Opcode.INVOKE_VIRTUAL &&
                instruction.opcode != Opcode.INVOKE_VIRTUAL_RANGE
            ) {
                return@lastOrNull false
            }
            val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                ?: return@lastOrNull false
            ref.name == "removeFirst" &&
                ref.parameterTypes.isEmpty() &&
                ref.returnType == "Ljava/lang/Object;"
        } ?: return false

    var resolvedSizeReg = -1
    val postEvictIdx = (lastRemoveFirstIdx + 1 until minOf(instructions.size - 2, lastRemoveFirstIdx + 20))
        .firstOrNull { index ->
            val iget = instructions[index]
            val addLit = instructions[index + 1]
            val valueOf = instructions[index + 2]
            if (iget.opcode != Opcode.IGET ||
                addLit.opcode != Opcode.ADD_INT_LIT8 ||
                (valueOf.opcode != Opcode.INVOKE_STATIC && valueOf.opcode != Opcode.INVOKE_STATIC_RANGE)
            ) {
                return@firstOrNull false
            }
            val fieldRef = (iget as? ReferenceInstruction)?.reference as? FieldReference
                ?: return@firstOrNull false
            val lit = (addLit as? NarrowLiteralInstruction)?.narrowLiteral ?: return@firstOrNull false
            val sizeReg = (iget as? TwoRegisterInstruction)?.registerA ?: return@firstOrNull false
            val methodRef = (valueOf as? ReferenceInstruction)?.reference as? MethodReference
                ?: return@firstOrNull false

            val matched = fieldRef.type == "I" &&
                lit == -1 &&
                (addLit as? TwoRegisterInstruction)?.registerB == sizeReg &&
                methodRef.toString() == "Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;"
            if (matched) {
                resolvedSizeReg = sizeReg
            }
            matched
        } ?: return false

    val postEvictTarget = instructions[postEvictIdx]
    val canLiveToggle = resolvedSizeReg in 0..15 &&
        writesRegisterWithoutReadingIt(nextInstruction, resolvedSizeReg)

    if (canLiveToggle) {
        method.addInstructionsWithLabels(
            addLastIdx + 1,
            """
                invoke-static {}, $FLAG_RUNTIME_TYPE->$UNLIMITED_UNDO_TOGGLE_METHOD()Z
                move-result v$resolvedSizeReg
                if-nez v$resolvedSizeReg, :rambler_undo_post_evict
            """.trimIndent(),
            ExternalLabel("rambler_undo_post_evict", postEvictTarget),
        )
    } else {
        method.addInstructionsWithLabels(
            addLastIdx + 1,
            "goto :rambler_undo_post_evict",
            ExternalLabel("rambler_undo_post_evict", postEvictTarget),
        )
    }
    return true
}

private fun MutableMethod.isUnlimitedUndoAlreadyPatched(): Boolean {
    val instructions = implementation?.instructions ?: return false
    return instructions.any { insn ->
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: return@any false
        ref.definingClass == FLAG_RUNTIME_TYPE && ref.name == UNLIMITED_UNDO_TOGGLE_METHOD
    }
}

private fun writesRegisterWithoutReadingIt(instruction: Instruction, targetReg: Int): Boolean =
    when (instruction.opcode) {
        Opcode.IGET,
        Opcode.IGET_BOOLEAN,
        Opcode.IGET_BYTE,
        Opcode.IGET_CHAR,
        Opcode.IGET_SHORT,
        -> {
            val twoReg = instruction as? TwoRegisterInstruction ?: return false
            twoReg.registerA == targetReg && twoReg.registerB != targetReg
        }
        Opcode.SGET,
        Opcode.SGET_BOOLEAN,
        Opcode.SGET_BYTE,
        Opcode.SGET_CHAR,
        Opcode.SGET_SHORT,
        Opcode.CONST_4,
        Opcode.CONST_16,
        Opcode.CONST,
        Opcode.CONST_HIGH16,
        -> {
            val oneReg = instruction as? OneRegisterInstruction ?: return false
            oneReg.registerA == targetReg
        }
        else -> false
    }

private fun BytecodePatchContext.findUndoOfferMethod(vararg required: String): MutableMethod? {
    var ownerType: String? = null
    classDefForEach { cls ->
        if (ownerType != null) return@classDefForEach
        if (cls.methods.any { it.hasRequiredStrings(*required) }) {
            ownerType = cls.type
        }
    }
    val resolvedType = ownerType ?: return null
    val mutableClass = mutableClassDefBy(resolvedType)
    return mutableClass.methods.firstOrNull { it.hasRequiredStrings(*required) }
}

private fun Method.hasRequiredStrings(vararg required: String): Boolean {
    val instructions = implementation?.instructions ?: return false
    val remaining = required.toMutableSet()
    for (instruction in instructions) {
        val stringRef = (instruction as? ReferenceInstruction)?.reference as? StringReference
            ?: continue
        remaining.remove(stringRef.string)
        if (remaining.isEmpty()) return true
    }
    return false
}
