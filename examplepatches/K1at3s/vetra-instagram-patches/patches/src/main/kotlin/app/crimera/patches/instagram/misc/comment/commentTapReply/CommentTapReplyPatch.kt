/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 *
 * Ported & refined for Melo. See the included NOTICE file for GPLv3 §7(b) terms.
 */

package app.crimera.patches.instagram.misc.comment.commentTapReply

import app.crimera.patches.instagram.misc.settings.settingsPatch
import app.crimera.patches.instagram.utils.Constants.COMPATIBILITY_INSTAGRAM
import app.crimera.patches.instagram.utils.Constants.PATCHES_DESCRIPTOR
import app.crimera.patches.instagram.utils.bytecode.classesAccessing
import app.crimera.patches.instagram.utils.bytecode.classesLoadingString
import app.crimera.patches.instagram.utils.bytecode.freeLocalsAt
import app.crimera.patches.instagram.utils.bytecode.jumpTargets
import app.crimera.patches.instagram.utils.bytecode.readOnly
import app.crimera.patches.instagram.utils.bytecode.stringLoadedAt
import app.crimera.patches.instagram.utils.enableSettings
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val PATCH = "Don't reply on comment tap"
private const val TAP_TO_REPLY = "TAP_TO_REPLY"
private const val GESTURE_LISTENER = "Landroid/view/GestureDetector\$SimpleOnGestureListener;"
private const val SINGLE_TAP = "onSingleTapConfirmed"
private const val MOTION_EVENT = "Landroid/view/MotionEvent;"
private const val STRING = "Ljava/lang/String;"
private const val CONSTANT_REACH = 6
private const val SKIP_REPLY = "$PATCHES_DESCRIPTOR/comment/CommentTapReply;->skipReply()I"

@Suppress("unused")
val commentTapReplyPatch = bytecodePatch(
    name = PATCH,
    description = "Prevents tapping a comment row from opening the reply bar and keyboard while keeping the Reply button working.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    dependsOn(settingsPatch)

    execute {
        val constant = tapToReplyConstant()
        val listeners = classesAccessing(constant.definingClass, constant.name, Opcode.SGET_OBJECT)
            .filter { it.superclass == GESTURE_LISTENER }
            .flatMap { listener -> listener.methods.filter(::isSingleTap) }
            .map { it.definingClass }
            .distinct()

        if (listeners.isEmpty()) {
            throw PatchException("$PATCH: no comment row single-tap listener reads ${constant.definingClass}->${constant.name}")
        }

        for (listenerType in listeners) {
            val tap = mutableClassDefBy(listenerType).methods.single(::isSingleTap)
            val code = tap.readOnly().implementation?.instructions?.toList().orEmpty()
            val at = replyAt(code, constant)
            if (at < 0) {
                throw PatchException("$PATCH: $listenerType->$SINGLE_TAP does not match expected reply call after ${constant.name}")
            }
            if (at in tap.jumpTargets()) {
                throw PatchException("$PATCH: $listenerType->$SINGLE_TAP jumps directly to its reply reason")
            }
            val answer = tap.freeLocalsAt(PATCH, at, 1, targets = listOf(at + 2), highest = 255).single()
            tap.addInstructions(
                at,
                """
                    invoke-static { }, $SKIP_REPLY
                    move-result v$answer
                    if-nez v$answer, :melo_no_reply
                """,
                ExternalLabel("melo_no_reply", tap.getInstruction(at + 2)),
            )
        }

        enableSettings("commentTapNoReply")
    }
}

private fun BytecodePatchContext.tapToReplyConstant(): FieldReference {
    val found = classesLoadingString(TAP_TO_REPLY).flatMap { classDef ->
        classDef.methods.filter { it.name == "<clinit>" }.mapNotNull { clinit ->
            val code = clinit.readOnly().implementation?.instructions?.toList().orEmpty()
            val at = code.indices.singleOrNull { stringLoadedAt(code, it) == TAP_TO_REPLY } ?: return@mapNotNull null
            val store = (at + 1 until minOf(code.size, at + 1 + CONSTANT_REACH))
                .firstOrNull { code[it].opcode == Opcode.SPUT_OBJECT }
                ?: return@mapNotNull null
            code[store].field()?.takeIf { it.definingClass == classDef.type && it.type == classDef.type }
        }
    }
    return found.singleOrNull()
        ?: throw PatchException("$PATCH: expected one enum constant named \"$TAP_TO_REPLY\", found ${found.size}")
}

private fun replyAt(code: List<Instruction>, constant: FieldReference): Int {
    val found = code.indices.filter { at ->
        val read = code[at]
        val call = code.getOrNull(at + 1)
        val reference = (call as? ReferenceInstruction)?.reference as? MethodReference
        read.opcode == Opcode.SGET_OBJECT &&
            read.field().sameAs(constant) &&
            (call?.opcode == Opcode.INVOKE_INTERFACE || call?.opcode == Opcode.INVOKE_VIRTUAL) &&
            reference != null &&
            reference.returnType == "V" &&
            reference.parameterTypes.map(Any::toString) == listOf(constant.type, STRING, STRING) &&
            (call as FiveRegisterInstruction).registerCount == 4 &&
            call.registerD == (read as OneRegisterInstruction).registerA &&
            code.getOrNull(at + 2)?.opcode == Opcode.RETURN
    }
    return found.singleOrNull() ?: -1
}

private fun isSingleTap(method: Method) =
    method.name == SINGLE_TAP &&
        method.returnType == "Z" &&
        method.parameterTypes.map(Any::toString) == listOf(MOTION_EVENT) &&
        method.implementation != null &&
        !AccessFlags.STATIC.isSet(method.accessFlags)

private fun Instruction.field(): FieldReference? = (this as? ReferenceInstruction)?.reference as? FieldReference

private fun FieldReference?.sameAs(other: FieldReference) =
    this != null && definingClass == other.definingClass && name == other.name && type == other.type
