/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.pinterest.ads

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patches.pinterest.ui.UI_HOOKS
import app.morphe.patches.pinterest.ui.calls
import app.morphe.patches.pinterest.ui.instructions
import app.morphe.patches.pinterest.ui.mutable
import app.morphe.patches.pinterest.ui.one
import app.morphe.util.addInstructionsAtControlFlowLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Field
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.value.StringEncodedValue

/** The JSON name of the pin field that says whether its "See more like this?" bubble shows. */
internal const val FEEDBACK_FLYOUT = "show_feedback_flyout"

internal const val FEEDBACK_FLYOUT_HOOK = "$UI_HOOKS->feedbackFlyout(Ljava/lang/Boolean;)Ljava/lang/Boolean;"

/** The pin's getter for that field, and each place it hands an answer back, with the register the answer is in. */
internal class FeedbackFlyout(val getter: Method, val returns: List<Pair<Int, Int>>)

/** True when one of [field]'s annotations names it [json], the way Pinterest's models name their JSON. */
internal fun Field.isJson(json: String) = annotations.any { annotation ->
    annotation.elements.any { it.name == "value" && (it.value as? StringEncodedValue)?.value == json }
}

/**
 * Every reader of the pin's JSON names [FEEDBACK_FLYOUT]; the model among their classes, inner
 * classes counted as their outer one, is the one with a Boolean field of that name. Its getter is
 * the instance method taking nothing and answering a Boolean that reads the field, and every
 * screen that decides on the bubble asks it. Null when no class reads the name. Throws when one
 * does and the getter isn't there in that shape.
 */
internal fun feedbackFlyoutOrNull(): FeedbackFlyout? {
    val owners = classDefByStrings(FEEDBACK_FLYOUT).map { it.type.substringBefore('$').removeSuffix(";") + ";" }.distinct()
    if (owners.isEmpty()) return null
    val fields = owners.mapNotNull { classDefByOrNull(it) }.flatMap { model ->
        model.fields.filter { it.type == "Ljava/lang/Boolean;" && it.isJson(FEEDBACK_FLYOUT) }
    }
    val field = fields.one("The pin's $FEEDBACK_FLYOUT field")
    val getter = classDefBy(field.definingClass).methods.filter { method ->
        !AccessFlags.STATIC.isSet(method.accessFlags) && method.parameterTypes.isEmpty() &&
            method.returnType == "Ljava/lang/Boolean;" && method.instructions().any { reads(it, field) }
    }.one("The pin's $FEEDBACK_FLYOUT getter")
    val body = getter.instructions()
    // 14.45.0's getter had one return. 14.46.0's (`ihw.s7`) answers FALSE straight away when the
    // field is unset and the field otherwise, so every return carries the answer out.
    val returns = body.indices.filter { body[it].opcode == Opcode.RETURN_OBJECT }
        .map { it to (body[it] as OneRegisterInstruction).registerA }
    if (returns.isEmpty()) throw PatchException("The $FEEDBACK_FLYOUT getter never returns")
    return FeedbackFlyout(getter, returns)
}

private fun reads(instruction: Instruction, field: Field): Boolean {
    if (instruction.opcode != Opcode.IGET_OBJECT) return false
    val read = (instruction as ReferenceInstruction).reference as? FieldReference ?: return false
    return read.definingClass == field.definingClass && read.name == field.name && read.type == field.type
}

/**
 * Hands the getter's answer to [FEEDBACK_FLYOUT_HOOK] on its way out of every return. Each hook
 * goes in on its return's label, so a branch to the return passes through it, and the last return
 * goes first so the earlier indices still hold. Goes in once.
 */
internal fun installFeedbackFlyout(flyout: FeedbackFlyout) = with(flyout) {
    val method = mutable(getter)
    if (method.calls().any { "$it" == FEEDBACK_FLYOUT_HOOK }) return@with
    for ((at, register) in returns.sortedByDescending { it.first }) {
        method.addInstructionsAtControlFlowLabel(at, """
            invoke-static/range { v$register .. v$register }, $FEEDBACK_FLYOUT_HOOK
            move-result-object v$register
        """)
    }
}
