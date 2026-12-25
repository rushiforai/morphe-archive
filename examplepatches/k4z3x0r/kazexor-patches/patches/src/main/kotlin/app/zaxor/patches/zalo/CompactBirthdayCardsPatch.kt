/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction22t
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction30t
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.MethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

internal const val BIRTHDAY_ART_KEY = "contacttab@birthdayhub@enable_illus_header_close_friend"
private const val LIST_ITEM = "Lcom/zing/zalo/zdesign/component/ListItem;"
private const val IMAGE_VIEW = "Landroidx/appcompat/widget/ZAppCompatImageView;"
private const val DRAWABLE = "Landroid/graphics/drawable/Drawable;"
private const val LAYER = "Landroid/graphics/drawable/LayerDrawable;"

private object BirthdayArtFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("L"),
    filters = listOf(string(BIRTHDAY_ART_KEY)),
    custom = { method, _ -> isBirthdayArtBinder(method) },
)

internal fun isBirthdayArtBinder(method: Method): Boolean =
    method.returnType == "V" && method.parameterTypes.singleOrNull()?.startsWith("L") == true &&
        !AccessFlags.STATIC.isSet(method.accessFlags) &&
        method.implementation?.let(::findArtworkBranch) != null

private val Instruction.reference get() = (this as? ReferenceInstruction)?.reference
private val Instruction.register get() = (this as? OneRegisterInstruction)?.registerA
private val Instruction.constantInt: Int?
    get() = when (opcode) {
        Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST, Opcode.CONST_HIGH16 ->
            (this as? NarrowLiteralInstruction)?.narrowLiteral
        else -> null
    }
private val Instruction.method get() = reference as? MethodReference

private fun Instruction.virtualCall(owner: String, name: String, ret: String, vararg params: String): Boolean {
    if (opcode != Opcode.INVOKE_VIRTUAL && opcode != Opcode.INVOKE_VIRTUAL_RANGE) return false
    val ref = method ?: return false
    return ref.definingClass == owner && ref.name == name && ref.returnType == ret &&
        ref.parameterTypes.map(CharSequence::toString) == params.toList()
}

private fun Instruction.arguments(): List<Int> = when (this) {
    is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
    is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
    else -> emptyList()
}

private fun List<Instruction>.lastWrite(register: Int): Instruction? = asReversed().firstOrNull {
    val first = it.register ?: return@firstOrNull false
    (first == register && (it.opcode.setsRegister() || it.opcode == Opcode.CHECK_CAST)) ||
        (it.opcode.setsWideRegister() && first + 1 == register)
}

private fun findArtworkBranch(body: MethodImplementation): Int? {
    val instructions = body.instructions.toList()
    val semantic = instructions.withIndex().filter { it.value.opcode != Opcode.NOP }
    val keyAt = semantic.indices.filter {
        (semantic[it].value.reference as? StringReference)?.string == BIRTHDAY_ART_KEY
    }.singleOrNull() ?: return null
    val window = semantic.drop(keyAt).take(5)
    if (window.size != 5) return null
    val (anchor, read, result, enabled, selector) = window.map { it.value }
    if (anchor.opcode !in listOf(Opcode.CONST_STRING, Opcode.CONST_STRING_JUMBO) ||
        read.opcode !in listOf(Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE) ||
        result.opcode != Opcode.MOVE_RESULT || window[2].index != window[1].index + 1 ||
        selector.opcode != Opcode.IF_NE) return null
    val branch = selector as? TwoRegisterInstruction ?: return null
    val pref = read.method ?: return null
    val arguments = read.arguments()
    if (pref.parameterTypes.map(CharSequence::toString) != listOf("Ljava/lang/String;", "I") ||
        pref.returnType != "I" || arguments.size != 2 || arguments.first() != anchor.register ||
        enabled.constantInt != 1 || enabled.register == null || result.register == enabled.register ||
        setOf(branch.registerA, branch.registerB) != setOf(result.register, enabled.register)) return null

    // Resolve actual instruction addresses and check that the validated prefix has no alternate entries.
    var address = 0
    val addresses = instructions.map { insn ->
        val start = address
        address += insn.codeUnits
        start
    }
    val branchIndex = window.last().index
    val branchAddress = addresses[branchIndex]
    if (instructions.any { it is SwitchPayload } ||
        instructions.withIndex().any { (index, insn) ->
            insn is OffsetInstruction && addresses[index] + insn.codeOffset in 0..branchAddress
        } || body.tryBlocks.any { it.exceptionHandlers.any { handler -> handler.handlerCodeAddress <= branchAddress } } ||
        instructions.take(branchIndex).any { !it.opcode.canContinue() }) return null
    val targetAddress = branchAddress + (selector as? OffsetInstruction ?: return null).codeOffset
    val target = addresses.indexOf(targetAddress)
    if (target <= branchIndex) return null

    val prefix = instructions.take(branchIndex)
    if (instructions.take(window[1].index).lastWrite(arguments[1])?.constantInt != 0) return null
    val beforeKey = instructions.take(window.first().index)
    val subtitle = beforeKey.indexOfFirst { it.virtualCall(LIST_ITEM, "setSubtitle", "V", "Ljava/lang/CharSequence;") }
    val subtitleReceiver = beforeKey.getOrNull(subtitle)?.arguments()?.firstOrNull() ?: return null
    if (beforeKey.drop(subtitle + 1).none {
        it.virtualCall(LIST_ITEM, "getBadgeSubtitle", "Lcom/zing/zalo/zdesign/component/Badge;") &&
            it.arguments().firstOrNull() == subtitleReceiver
    }) return null

    val cleanup = semantic.dropWhile { it.index < target }.take(3).map { it.value }
    if (cleanup.size != 3 || !cleanup[0].virtualCall("Landroid/view/View;", "setVisibility", "V", "I") ||
        !cleanup[1].virtualCall(IMAGE_VIEW, "setImageDrawable", "V", DRAWABLE) ||
        cleanup[2].opcode != Opcode.RETURN_VOID) return null
    val visibility = cleanup[0].arguments()
    val clear = cleanup[1].arguments()
    if (visibility.size != 2 || clear.size != 2 || visibility[0] != clear[0] ||
        prefix.lastWrite(visibility[1])?.constantInt != 8 || prefix.lastWrite(clear[1])?.constantInt != 0) return null
    val imageCast = prefix.lastWrite(clear[0]) ?: return null
    if (imageCast.opcode != Opcode.CHECK_CAST || (imageCast.reference as? TypeReference)?.type != IMAGE_VIEW) return null

    val render = semantic.filter { it.index in branchIndex + 1 until target }.map { it.value }
    val layerCall = render.indices.filter {
        render[it].virtualCall(LAYER, "setDrawableByLayerId", "Z", "I", DRAWABLE)
    }.singleOrNull() ?: return null
    val attachAt = render.indices.filter { render[it].virtualCall(IMAGE_VIEW, "setImageDrawable", "V", DRAWABLE) }
        .singleOrNull() ?: return null
    val layer = render[layerCall].arguments().firstOrNull() ?: return null
    val attach = render[attachAt].arguments()
    if (layerCall >= attachAt || attach != listOf(clear[0], layer)) return null
    val showAt = render.indices.singleOrNull {
        it > attachAt && render[it].virtualCall("Landroid/view/View;", "setVisibility", "V", "I") &&
            render[it].arguments().firstOrNull() == clear[0]
    } ?: return null
    if (render.take(showAt).any { !it.opcode.canContinue() || it is OffsetInstruction }) return null
    val shownValue = render[showAt].arguments().getOrNull(1) ?: return null
    if ((prefix + render.take(showAt)).lastWrite(shownValue)?.constantInt != 0) return null
    return branchIndex
}

internal fun installCompactBirthdayCards(body: MutableMethodImplementation) {
    val index = requireNotNull(findArtworkBranch(body)) { "Birthday artwork branch is missing, changed or ambiguous" }
    val branch = body.instructions[index] as BuilderInstruction22t
    body.replaceInstruction(index, BuilderInstruction30t(Opcode.GOTO_32, branch.target))
}

@Suppress("unused")
val compactBirthdayCardsPatch = patch(
    name = "Compact Close-Friend Birthday Cards",
    description = "Experimental. Hides the illustration on close-friend birthday cards. Keeps names, badges and actions. Select when patching.",
    default = false,
) {
    compatibleWith(ZALO_AUDITED_RESOURCE_COMPATIBILITY)
    category("03 · Studios & Productivity")

    execute {
        val match = BirthdayArtFingerprint.matchAll(1..1).single()
        installCompactBirthdayCards(checkNotNull(match.method.implementation))
        registerApplied(PatchId.COMPACT_CLOSE_FRIEND_BIRTHDAY_CARDS)
        registerTouched(PatchId.COMPACT_CLOSE_FRIEND_BIRTHDAY_CARDS, match.method)
    }
}
