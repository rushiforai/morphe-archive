/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 *
 * Ported for Melo. See the included NOTICE file for GPLv3 §7(b) terms.
 */

package app.crimera.patches.instagram.misc.reels.seekbar

import app.crimera.patches.instagram.utils.Constants.PATCHES_DESCRIPTOR
import app.crimera.patches.instagram.utils.bytecode.classesLoadingString
import app.crimera.patches.instagram.utils.bytecode.freeLocalsAt
import app.crimera.patches.instagram.utils.bytecode.jumpTargets
import app.crimera.patches.instagram.utils.bytecode.loadsString
import app.crimera.patches.instagram.utils.bytecode.localRegisterCount
import app.crimera.patches.instagram.utils.bytecode.parameterRegisterNumber
import app.crimera.patches.instagram.utils.bytecode.readOnly
import app.crimera.patches.instagram.utils.bytecode.requireThisIntact
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXTENSION_ROOT = "Lapp/morphe/extension/"
private const val REELS_PLAYER_PAUSE = "ClipsVideoPlayerController.pauseCurrentPlayer pauseReason="
private const val FORGET_SEEK_TARGET = "$PATCHES_DESCRIPTOR/reels/ReelSeekBar;->forgetSeekTarget()Z"
private const val SEEK_TARGET = "Keep a seek bar on Reels: seek target"

internal data class SeekTargetSite(
    val method: Method,
    val seekAt: Int,
    val target: FieldReference,
    val current: MethodReference,
    val item: MethodReference,
    val itemInterface: Boolean,
    val scratch: List<Int>,
)

internal fun BytecodePatchContext.findSeekTargetSite(): SeekTargetSite {
    val controllers = classesLoadingString(REELS_PLAYER_PAUSE)
        .filter { classDef -> !classDef.type.startsWith(EXTENSION_ROOT) && classDef.methods.any { loadsString(it, REELS_PLAYER_PAUSE) } }
    val controller = controllers.singleOrNull()
        ?: refuseSeekTarget("expected one class loading \"$REELS_PLAYER_PAUSE\", found ${controllers.size}")
    val seeks = controller.methods.filter { method ->
        !AccessFlags.STATIC.isSet(method.accessFlags) &&
            method.implementation != null &&
            method.returnType == "Z" &&
            method.parameterTypes.map(CharSequence::toString) == listOf("I", "Z", "Z")
    }.mapNotNull { seekShape(it.readOnly(), controller.type) }
    val seek = seeks.singleOrNull()
        ?: refuseSeekTarget("expected one instance (IZZ)Z seek method on ${controller.type}, found ${seeks.size}")

    if (seek.seekAt in seek.method.jumpTargets()) {
        refuseSeekTarget("${seek.method.text()} jumps to its player seek at instruction ${seek.seekAt}")
    }
    seek.method.requireThisIntact(SEEK_TARGET, listOf(seek.seekAt))
    return seek.copy(scratch = seek.method.freeLocalsAt(SEEK_TARGET, seek.seekAt, 2))
}

internal fun BytecodePatchContext.applySeekTarget(site: SeekTargetSite) {
    val method = findMutable(site.method)
    val seek = method.getInstruction(site.seekAt)
    if (seek.methodReference()?.let { it.parameterTypes.map(CharSequence::toString) } != listOf("I", "Z", "Z")) {
        refuseSeekTarget("${site.method.text()} no longer has its player seek at instruction ${site.seekAt}")
    }
    val (flag, cleared) = site.scratch
    val self = method.localRegisterCount()
    val itemCall = if (site.itemInterface) "invoke-interface" else "invoke-virtual"
    method.addInstructions(
        site.seekAt,
        """
            invoke-static { }, $FORGET_SEEK_TARGET
            move-result v$flag
            if-eqz v$flag, :seek
            invoke-virtual/range { v$self .. v$self }, ${site.current.text()}
            move-result-object v$flag
            $itemCall { v$flag }, ${site.item.text()}
            move-result-object v$flag
            if-eqz v$flag, :seek
            const/4 v$cleared, 0x0
            iput v$cleared, v$flag, ${site.target.text()}
        """,
        ExternalLabel("seek", seek),
    )
}

private fun BytecodePatchContext.findMutable(method: Method): MutableMethod =
    mutableClassDefBy(method.definingClass).methods.single {
        it.name == method.name &&
            it.returnType == method.returnType &&
            it.parameterTypes.map(CharSequence::toString) == method.parameterTypes.map(CharSequence::toString)
    }

private fun seekShape(method: Method, controller: String): SeekTargetSite? {
    val code = method.implementation?.instructions?.toList() ?: return null
    val position = method.parameterRegisterNumber(0)
    val flags = listOf(method.parameterRegisterNumber(1), method.parameterRegisterNumber(2))
    val store = code.indices.filter { at ->
        val instruction = code[at]
        instruction.opcode == Opcode.IPUT &&
            (instruction as TwoRegisterInstruction).registerA == position &&
            instruction.fieldReference()?.type == "I"
    }.singleOrNull() ?: return null
    val target = code[store].fieldReference()!!
    val seekAt = (store + 1 until code.size).filter { at ->
        val call = code[at]
        val reference = call.methodReference()
        (call.opcode == Opcode.INVOKE_VIRTUAL || call.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
            reference != null &&
            reference.returnType == "V" &&
            reference.parameterTypes.map(CharSequence::toString) == listOf("I", "Z", "Z") &&
            call.arguments().drop(1) == listOf(position) + flags
    }.singleOrNull() ?: return null

    val itemAt = code.resultAt((code[store] as TwoRegisterInstruction).registerB, store) ?: return null
    val itemCall = code[itemAt - 1]
    val item = itemCall.methodReference() ?: return null
    if ((itemCall.opcode != Opcode.INVOKE_INTERFACE && itemCall.opcode != Opcode.INVOKE_VIRTUAL) ||
        item.parameterTypes.isNotEmpty() ||
        item.returnType != target.definingClass
    ) {
        return null
    }
    val currentAt = code.resultAt(itemCall.arguments().single(), itemAt - 1) ?: return null
    val currentCall = code[currentAt - 1]
    val current = currentCall.methodReference() ?: return null
    if ((currentCall.opcode != Opcode.INVOKE_VIRTUAL && currentCall.opcode != Opcode.INVOKE_VIRTUAL_RANGE) ||
        currentCall.arguments() != listOf(method.localRegisterCount()) ||
        current.definingClass != controller ||
        current.parameterTypes.isNotEmpty() ||
        current.returnType != item.definingClass
    ) {
        return null
    }
    return SeekTargetSite(method, seekAt, target, current, item, itemCall.opcode == Opcode.INVOKE_INTERFACE, emptyList())
}

private fun List<Instruction>.resultAt(register: Int, before: Int): Int? {
    val at = (before - 1 downTo 1).firstOrNull { index ->
        val instruction = this[index]
        val destination = (instruction as? OneRegisterInstruction)?.registerA
        instruction.opcode.setsRegister() &&
            destination != null &&
            (destination == register || (instruction.opcode.setsWideRegister() && destination + 1 == register))
    } ?: return null
    return at.takeIf { this[it].opcode == Opcode.MOVE_RESULT_OBJECT && this[it - 1] is ReferenceInstruction }
}

private fun refuseSeekTarget(detail: String): Nothing = throw PatchException("$SEEK_TARGET: $detail")

private fun Instruction.methodReference(): MethodReference? = (this as? ReferenceInstruction)?.reference as? MethodReference

private fun Instruction.fieldReference(): FieldReference? = (this as? ReferenceInstruction)?.reference as? FieldReference

private fun Instruction.arguments(): List<Int> = when (this) {
    is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
    is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
    else -> emptyList()
}

private fun MethodReference.text(): String = "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"

private fun FieldReference.text(): String = "$definingClass->$name:$type"

private fun Method.text(): String = "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"
