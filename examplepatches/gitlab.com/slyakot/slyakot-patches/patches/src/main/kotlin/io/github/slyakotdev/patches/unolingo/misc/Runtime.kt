package io.github.slyakotdev.patches.unolingo.misc

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

internal const val UI = "Lcom/equazi/unolingo/ui/"
internal const val GAME = "Lcom/equazi/unolingo/game/UnolingoGame;"
internal const val EXT = "Lio/github/slyakotdev/extension/unolingo/"

internal val runtimePatch = patch(description = "Shared Unolingo runtime helpers.") {
    extendWith("extensions/extension.mpe")
}

internal fun MutableMethod.referenceIndex(fragment: String): Int =
    implementation!!.instructions.indexOfFirst {
        (it as? ReferenceInstruction)?.reference?.toString()?.contains(fragment) == true
    }.also { check(it >= 0) { "Missing $fragment in $definingClass->$name" } }

internal fun MutableMethod.beforeReturns(code: String) {
    val returns = implementation!!.instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_VOID }
    check(returns.isNotEmpty())
    for ((index, _) in returns.asReversed()) addInstructionsAtControlFlowLabel(index, code)
}

internal fun MutableMethod.afterLayout(helper: String) {
    addInstructions(
        referenceIndex("->setContentView(I)V") + 1,
        "invoke-static {p0}, $EXT$helper(Landroid/app/Activity;)V",
    )
}
