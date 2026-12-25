/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21t
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction30t
import com.android.tools.smali.dexlib2.iface.MethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val PICKER = "Lcom/zing/zalo/ui/widget/reaction/bottomsheet/ExpandReactionPickerBottomSheet;"
internal const val REACTION_TIP_FLAG = "ENABLE_SHOW_TIP_IN_EXPAND_REACTION_PICKER"
internal const val CHOOSE_TIP = "tip.choose_reaction.expand_picker"
internal const val FAVORITES_TIP = "tip.entrypoint_edit.favorites_reaction"

private object ReactionTipsFingerprint : Fingerprint(
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(string(REACTION_TIP_FLAG), string(CHOOSE_TIP), string(FAVORITES_TIP)),
    custom = { method, owner -> owner.type == PICKER && method.implementation?.let(::findReactionTipGate) != null },
)

internal fun findReactionTipGate(body: MethodImplementation): Int? {
    val code = body.instructions.toList()
    val semantic = code.withIndex().filter { it.value.opcode != Opcode.NOP }
    fun stringAt(value: String) = semantic.singleOrNull {
        ((it.value as? ReferenceInstruction)?.reference as? StringReference)?.string == value
    }?.index
    val anchor = semantic.firstOrNull() ?: return null
    if (anchor.index != stringAt(REACTION_TIP_FLAG) ||
        anchor.value.opcode !in listOf(Opcode.CONST_STRING, Opcode.CONST_STRING_JUMBO)) return null
    val prefix = semantic.take(5)
    if (prefix.size != 5 || prefix.map { it.value.opcode }.drop(2) !=
        listOf(Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT, Opcode.IF_EQZ)) return null
    val enabled = prefix[1].value
    val read = prefix[2].value as? FiveRegisterInstruction ?: return null
    val ref = (read as? ReferenceInstruction)?.reference as? MethodReference ?: return null
    val result = prefix[3].value as? OneRegisterInstruction ?: return null
    val branch = prefix[4].value as? OneRegisterInstruction ?: return null
    val offset = branch as? OffsetInstruction ?: return null
    val flagRegister = (anchor.value as? OneRegisterInstruction)?.registerA ?: return null
    val enabledRegister = (enabled as? OneRegisterInstruction)?.registerA ?: return null
    if (ref.parameterTypes.map(CharSequence::toString) != listOf("Ljava/lang/String;", "Z", "Z") || ref.returnType != "Z" ||
        read.registerCount != 3 || read.registerC != flagRegister || read.registerD != enabledRegister ||
        read.registerE != enabledRegister || enabledRegister == flagRegister ||
        enabled.opcode !in listOf(Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST) ||
        (enabled as? NarrowLiteralInstruction)?.narrowLiteral != 1 || result.registerA != branch.registerA ||
        prefix[3].index != prefix[2].index + 1) return null
    val index = prefix.last().index
    var address = 0
    val addresses = code.map { instruction -> address.also { address += instruction.codeUnits } }
    val end = addresses.indexOf(addresses[index] + offset.codeOffset)
    val choose = stringAt(CHOOSE_TIP) ?: return null
    val favorites = stringAt(FAVORITES_TIP) ?: return null
    if (choose <= index || favorites <= choose || end <= favorites || end != semantic.last().index ||
        code[end].opcode != Opcode.RETURN_VOID) return null
    if (code.withIndex().any { (i, instruction) ->
            instruction is OffsetInstruction && addresses[i] + instruction.codeOffset in 0..addresses[index]
        } || body.tryBlocks.any { it.exceptionHandlers.any { handler -> handler.handlerCodeAddress <= addresses[index] } }) return null
    return index
}

internal fun suppressReactionTips(body: MutableMethodImplementation) {
    val index = requireNotNull(findReactionTipGate(body)) { "Native reaction hint branch changed or is ambiguous" }
    val branch = body.instructions[index] as BuilderInstruction21t
    body.replaceInstruction(index, BuilderInstruction30t(Opcode.GOTO_32, branch.target))
}

internal fun findChooseTipGate(body: MethodImplementation): Int? {
    val start = findReactionTipGate(body) ?: return null
    val code = body.instructions.toList()
    fun indexOfHint(key: String) = code.indexOfFirst {
        ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == key
    }
    val choose = indexOfHint(CHOOSE_TIP)
    val favorites = indexOfHint(FAVORITES_TIP)
    fun methodAt(index: Int): MethodReference? =
        (code.getOrNull(index) as? ReferenceInstruction)?.reference as? MethodReference
    var address = 0
    val addresses = code.map { instruction -> address.also { address += instruction.codeUnits } }
    return (start + 4 until choose).singleOrNull { index ->
        val gate = code[index]
        if (gate.opcode != Opcode.IF_EQZ || gate !is OneRegisterInstruction || gate !is OffsetInstruction) {
            return@singleOrNull false
        }
        val zero = code[index - 1]
        val result = code[index - 2]
        val child = methodAt(index - 3) ?: return@singleOrNull false
        if (zero.opcode != Opcode.CONST_4 || (zero as? NarrowLiteralInstruction)?.narrowLiteral != 0 ||
            (zero as? OneRegisterInstruction)?.registerA == gate.registerA ||
            result.opcode != Opcode.MOVE_RESULT_OBJECT ||
            (result as? OneRegisterInstruction)?.registerA != gate.registerA ||
            code[index - 3].opcode != Opcode.INVOKE_VIRTUAL ||
            child.definingClass != "Landroid/view/ViewGroup;" || child.name != "getChildAt" ||
            child.returnType != "Landroid/view/View;" ||
            child.parameterTypes.map(CharSequence::toString) != listOf("I")) return@singleOrNull false
        val target = addresses.indexOf(addresses[index] + gate.codeOffset)
        if (target <= choose || target >= favorites || code[target].opcode != Opcode.INVOKE_VIRTUAL) {
            return@singleOrNull false
        }
        val adapter = methodAt(target) ?: return@singleOrNull false
        adapter.definingClass == "Landroid/widget/ListView;" && adapter.name == "getAdapter" &&
            adapter.returnType == "Landroid/widget/ListAdapter;" && adapter.parameterTypes.isEmpty() &&
            (code[target] as? FiveRegisterInstruction)?.registerC ==
                (code[index - 3] as? FiveRegisterInstruction)?.registerC
    }
}

internal fun suppressChooseTip(body: MutableMethodImplementation) {
    val index = requireNotNull(findChooseTipGate(body)) { "Choose-reaction hint branch changed or is ambiguous" }
    val branch = body.instructions[index] as BuilderInstruction21t
    body.replaceInstruction(index, BuilderInstruction30t(Opcode.GOTO_32, branch.target))
}

@Suppress("unused")
val quietReactionPickerPatch = patch(
    name = "Quiet Reaction Picker",
    description = "Experimental. Hides the Choose reaction hint, with an option to also hide the Edit favorites hint.",
    default = false,
) {
    compatibleWith(ZALO_AUDITED_RESOURCE_COMPATIBILITY)
    category("03 · Studios & Productivity")
    val keepFavoritesHint by booleanOption(
        key = "keepFavoritesHint",
        default = true,
        title = "Keep the Edit favorites hint",
        description = "Turn off to hide both introductory hints.",
        required = true,
    )
    execute {
        val match = ReactionTipsFingerprint.matchAll(1..1).single()
        val body = checkNotNull(match.method.implementation)
        if (keepFavoritesHint == true) suppressChooseTip(body) else suppressReactionTips(body)
        registerApplied(PatchId.QUIET_REACTION_PICKER, mapOf("keepFavoritesHint" to (keepFavoritesHint == true)))
        registerTouched(PatchId.QUIET_REACTION_PICKER, match.method)
    }
}
