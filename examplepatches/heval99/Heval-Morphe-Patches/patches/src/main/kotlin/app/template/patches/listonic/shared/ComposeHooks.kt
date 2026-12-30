// Based on JoFSlash/morphe-patches (GPL-3.0), https://github.com/JoFSlash/morphe-patches:
// patches/src/main/kotlin/app/jofslash/patches/listonic/shared/Compose.kt.
// Modified for Heval's Morphe Patches on 2026-12-20: reworked, checked instruction helpers.

package app.template.patches.listonic.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.template.patches.shared.addInstructionChecked
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

// Listonic's composables are R8-renamed, but each keeps its Compose trace name
// ("com.l.shared.ui.user.profile.Carousel (ProfileScreenContent.kt:566)"). The line number changes
// with every release, so the name is matched up to and including ".kt:".
internal fun composableFingerprint(trace: String) = Fingerprint(
    returnType = "V",
    strings = listOf(string(trace, StringComparisonType.STARTS_WITH)),
)

// The profile screen's card row (rate the app, Premium, Broccoli coins).
internal val ProfileCarouselFingerprint =
    composableFingerprint("com.l.shared.ui.user.profile.Carousel (ProfileScreenContent.kt:")

/**
 * Makes the composable draw nothing. It returns before it opens its own restart group, so the
 * composition stays balanced: the caller opens no group for it.
 */
internal fun Fingerprint.hideComposable(label: String) {
    val composable = method
    if (composable.implementation == null || composable.returnType != "V") {
        throw PatchException("$label: ${composable.definingClass}->${composable.name} is not a composable body")
    }
    composable.addInstructionChecked(0, "return-void")
}

private fun Instruction.isListAdd() =
    (opcode == Opcode.INVOKE_VIRTUAL || opcode == Opcode.INVOKE_INTERFACE) &&
        ((this as ReferenceInstruction).reference as MethodReference).let { it.name == "add" && it.parameterTypes.size == 1 }

/**
 * Leaves the enum constant [constant] of [enumType] out wherever this method adds it to a list:
 * the add right after the constant's sget-object (and its move-result, if any) becomes a nop.
 * Fails when the constant is never added.
 */
internal fun MutableMethod.dropAddsOfConstant(enumType: String, constant: String) {
    val insns = implementation!!.instructions.toList()
    var dropped = 0
    insns.forEachIndexed { index, insn ->
        val field = (insn as? ReferenceInstruction)?.reference as? FieldReference ?: return@forEachIndexed
        if (insn.opcode != Opcode.SGET_OBJECT || field.definingClass != enumType || field.name != constant) return@forEachIndexed
        val add = (index + 1..minOf(index + 3, insns.lastIndex)).firstOrNull { insns[it].isListAdd() } ?: return@forEachIndexed
        replaceInstruction(add, "nop")
        if (insns.getOrNull(add + 1)?.opcode == Opcode.MOVE_RESULT) replaceInstruction(add + 1, "nop")
        dropped++
    }
    if (dropped == 0) throw PatchException("$definingClass->$name never adds $enumType->$constant to a list")
}

/** The enum class of the profile cards: the type of the RateApp constant the card row reads. */
internal fun MutableMethod.profileCardEnum(): String =
    implementation!!.instructions.firstNotNullOfOrNull { insn ->
        ((insn as? ReferenceInstruction)?.reference as? FieldReference)
            ?.takeIf { insn.opcode == Opcode.SGET_OBJECT && it.name == "RateApp" && it.type == it.definingClass }
            ?.definingClass
    } ?: throw PatchException("The profile card row reads no RateApp card constant")
