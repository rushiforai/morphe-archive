package semicoloncolonel.mobilestream.patches.fawesome.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import semicoloncolonel.mobilestream.patches.fawesome.shared.Constants
import semicoloncolonel.mobilestream.patches.shared.misc.AUTO_SKIP
import semicoloncolonel.mobilestream.patches.shared.misc.setAutoSkipOptions

// Fawesome 21.6 has a Skip Intro button (skipIntroButton) and no recap
// button. The player's skip intro controller refreshes the button on every
// position update, and when the button goes from hidden to shown it reports
// "SkipIntroShown" to the player before it makes the button visible. A tap
// reports "SkipIntroSelected" and seeks to the end of the intro.
//
// Right after the "SkipIntroShown" report, the button goes to AutoSkip, which
// presses it once it is on screen. The button is the view whose visibility
// the method sets next.

internal object SkipIntroRefreshFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(),
    strings = listOf("SkipIntroShown"),
)

@Suppress("unused")
val autoSkipPatch = bytecodePatch(
    name = "Auto-skip (experimental)",
    description = "Presses the player's Skip Intro button when it appears. " +
        "Experimental and not yet confirmed on a device.",
    default = false,
) {
    category("Playback")
    compatibleWith(Constants.PLAYER_FEATURES_COMPATIBILITY)

    extendWith("extensions/extension.mpe")

    execute {
        setAutoSkipOptions(intros = true, recaps = false)

        val method = SkipIntroRefreshFingerprint.method
        val instructions = method.instructions.toList()
        val shown = instructions.indexOfFirst {
            it.opcode == Opcode.CONST_STRING &&
                ((it as ReferenceInstruction).reference as StringReference).string == "SkipIntroShown"
        }
        val report = (shown + 1 until instructions.size).firstOrNull {
            instructions[it].opcode == Opcode.INVOKE_VIRTUAL
        } ?: throw PatchException("Fawesome SkipIntroShown report not found")
        val button = (report + 1 until instructions.size).firstNotNullOfOrNull { index ->
            val reference = (instructions[index] as? ReferenceInstruction)?.reference as? MethodReference
            if (instructions[index].opcode == Opcode.INVOKE_VIRTUAL &&
                reference?.definingClass == "Landroid/view/View;" && reference.name == "setVisibility"
            ) {
                (instructions[index] as FiveRegisterInstruction).registerC
            } else {
                null
            }
        } ?: throw PatchException("Fawesome skip intro button not found")

        method.addInstruction(
            report + 1,
            "invoke-static/range { v$button .. v$button }, $AUTO_SKIP->clickIntro(Ljava/lang/Object;)V",
        )
    }
}
