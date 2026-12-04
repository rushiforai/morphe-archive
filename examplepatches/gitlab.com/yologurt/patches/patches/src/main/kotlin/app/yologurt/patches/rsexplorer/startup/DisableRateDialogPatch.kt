package app.yologurt.patches.rsexplorer.startup

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.yologurt.patches.rsexplorer.shared.Constants.COMPATIBILITY_RS_EXPLORER
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

/**
 * The "rate us" dialog with the star rating.
 */
internal object RateDialogFingerprint : Fingerprint(
    name = "<init>",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(
        methodCall(definingClass = "Landroid/app/Dialog;", name = "setContentView", parameters = listOf("I")),
        methodCall(definingClass = "Landroid/widget/RatingBar;", name = "setOnRatingBarChangeListener"),
    )
)

/**
 * Runs after the splash screen and decides whether to pop up the premium page or the rate dialog.
 * The rate dialog in Settings and About only opens when you tap it, and is not changed.
 */
internal object AutoPromptFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf("key_premium_splash_sw_v5", "key_premium_splash_show_count"),
)

@Suppress("unused")
val disableRateDialogPatch = patch(
    name = "Disable rate us dialog",
    description = "Stops the rate us dialog from popping up on its own. Rate us in Settings still works.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_RS_EXPLORER)
    category("Other")

    execute {
        val rateDialog = RateDialogFingerprint.originalClassDef.type
        val method = AutoPromptFingerprint.method
        val instructions = method.implementation!!.instructions.toList()

        val created = instructions.indexOfFirst { instruction ->
            instruction.opcode == Opcode.NEW_INSTANCE &&
                ((instruction as ReferenceInstruction).reference as TypeReference).type == rateDialog
        }
        if (created < 0) throw PatchException("Could not find where the rate dialog pops up")

        val show = (created + 1 until instructions.size).firstOrNull { index ->
            val reference = (instructions[index] as? ReferenceInstruction)?.reference as? MethodReference
            instructions[index].opcode == Opcode.INVOKE_VIRTUAL &&
                reference?.name == "show" && reference.parameterTypes.isEmpty() && reference.returnType == "V"
        } ?: throw PatchException("Could not find where the rate dialog is shown")

        method.replaceInstruction(show, "nop")
    }
}
