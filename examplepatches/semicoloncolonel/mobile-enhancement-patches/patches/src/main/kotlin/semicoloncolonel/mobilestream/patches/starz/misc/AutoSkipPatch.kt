package semicoloncolonel.mobilestream.patches.starz.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import semicoloncolonel.mobilestream.patches.shared.misc.AUTO_SKIP
import semicoloncolonel.mobilestream.patches.shared.misc.AUTO_SKIP_DESCRIPTION
import semicoloncolonel.mobilestream.patches.shared.misc.AUTO_SKIP_TITLE
import semicoloncolonel.mobilestream.patches.shared.misc.invokeArgumentRegister
import semicoloncolonel.mobilestream.patches.shared.misc.setAutoSkipOptions
import semicoloncolonel.mobilestream.patches.starz.shared.Constants

// Starz 6.12.3 shows one skip button for intros and recaps. A Runnable on the
// player's skip controller slides the button in, and when it is on screen,
// another case of the same Runnable starts the timer that hides it again,
// reading its length from the partner property "skipIntroDisplayTime" or
// "skipRecapDisplayTime". That timer call takes the button.
//
// Right after each timer call, the button goes to AutoSkip, which presses it.
// The tap handler reads the button's tag to tell an intro from a recap and
// seeks past it.

internal object SkipButtonTimerFingerprint : Fingerprint(
    name = "run",
    returnType = "V",
    parameters = listOf(),
    strings = listOf("skipIntroDisplayTime", "skipRecapDisplayTime"),
)

@Suppress("unused")
val autoSkipPatch = bytecodePatch(
    name = AUTO_SKIP_TITLE,
    description = AUTO_SKIP_DESCRIPTION,
    default = false,
) {
    category("Playback")
    compatibleWith(Constants.PLAYER_FEATURES_COMPATIBILITY)

    extendWith("extensions/extension.mpe")

    val intros by booleanOption(
        key = "skipIntros",
        default = true,
        title = "Skip intros",
        description = "Presses Skip Intro.",
        required = true,
    )
    val recaps by booleanOption(
        key = "skipRecaps",
        default = true,
        title = "Skip recaps",
        description = "Presses Skip Recap.",
        required = true,
    )

    execute {
        setAutoSkipOptions(intros, recaps)

        val method = SkipButtonTimerFingerprint.method
        val instructions = method.instructions.toList()

        fun timerCall(key: String): Pair<Int, Int> {
            val keyIndex = instructions.indexOfFirst {
                it.opcode == Opcode.CONST_STRING &&
                    ((it as ReferenceInstruction).reference as StringReference).string == key
            }
            val call = (keyIndex + 1 until instructions.size).firstOrNull { index ->
                val reference = (instructions[index] as? ReferenceInstruction)?.reference as? MethodReference
                instructions[index].opcode in setOf(Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_VIRTUAL_RANGE) &&
                    reference?.parameterTypes?.map { it.toString() }?.take(3) ==
                    listOf("J", "J", "Landroid/view/View;")
            } ?: throw PatchException("Starz skip button timer for $key not found")
            return call to invokeArgumentRegister(instructions[call], 3)
        }

        val intro = timerCall("skipIntroDisplayTime")
        val recap = timerCall("skipRecapDisplayTime")
        listOf(intro to "clickIntro", recap to "clickRecap")
            .sortedByDescending { it.first.first }
            .forEach { (call, helper) ->
                val (index, button) = call
                method.addInstruction(
                    index + 1,
                    "invoke-static/range { v$button .. v$button }, $AUTO_SKIP->$helper(Ljava/lang/Object;)V",
                )
            }
    }
}
