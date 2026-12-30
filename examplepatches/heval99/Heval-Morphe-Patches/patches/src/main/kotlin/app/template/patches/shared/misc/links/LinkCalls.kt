package app.template.patches.shared.misc.links

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal const val CLEAN_LINKS_EXTENSION = "extensions/cleanlinks.mpe"
private const val LINK_CALLS = "Lapp/template/extension/cleanlinks/LinkCalls;"

private fun Instruction.virtualCall(): String? {
    if (opcode != Opcode.INVOKE_VIRTUAL && opcode != Opcode.INVOKE_VIRTUAL_RANGE) return null
    val r = (this as ReferenceInstruction).reference as MethodReference
    return "${r.definingClass}->${r.name}(${r.parameterTypes.joinToString("")})${r.returnType}"
}

internal fun Instruction.copiesAClip() =
    virtualCall() == "Landroid/content/ClipboardManager;->setPrimaryClip(Landroid/content/ClipData;)V"

internal fun Instruction.putsATextExtra() =
    virtualCall() == "Landroid/content/Intent;->putExtra(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;"

/** Sends every ClipboardManager.setPrimaryClip call here through the extension, which cleans the links in it. Returns how many. */
internal fun MutableMethod.cleanCopiedLinks(): Int = redirect(
    "$LINK_CALLS->setPrimaryClip(Landroid/content/ClipboardManager;Landroid/content/ClipData;)V",
) { it.copiesAClip() }

/** The same for Intent.putExtra(String, String); the extension changes nothing but EXTRA_TEXT. */
internal fun MutableMethod.cleanSharedLinks(): Int = redirect(
    "$LINK_CALLS->putExtra(Landroid/content/Intent;Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;",
) { it.putsATextExtra() }

/** The static [target] takes the receiver first, so each call keeps its registers and its place. */
private fun MutableMethod.redirect(target: String, matches: (Instruction) -> Boolean): Int {
    val calls = implementation!!.instructions.withIndex().filter { matches(it.value) }
    if (calls.isEmpty()) throw PatchException("$definingClass->$name no longer calls what $target replaces")
    for ((index, call) in calls) {
        val replacement = when (call) {
            is FiveRegisterInstruction ->
                listOf(call.registerC, call.registerD, call.registerE, call.registerF, call.registerG)
                    .take(call.registerCount).joinToString(", ", "invoke-static { ", " }, $target") { "v$it" }
            is RegisterRangeInstruction ->
                "invoke-static/range { v${call.startRegister} .. v${call.startRegister + call.registerCount - 1} }, $target"
            else -> throw PatchException("unexpected ${call.opcode} in $definingClass->$name")
        }
        replaceInstruction(index, replacement)
    }
    return calls.size
}
