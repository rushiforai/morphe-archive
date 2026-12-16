package app.scytalezero.morphe.shark

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction

private const val LAUNCH_ACTIVITY = "Lcom/sharkninja/shark/v2/LaunchActivity;"

private val launchAnimationFingerprint = Fingerprint(
    definingClass = LAUNCH_ACTIVITY,
    name = "launchAnimation",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        literal(850L),
        methodCall(
            definingClass = "Landroid/animation/ValueAnimator;",
            name = "setDuration",
            parameters = listOf("J"),
        ),
        methodCall(
            definingClass = "Landroid/animation/ValueAnimator;",
            name = "setRepeatCount",
            parameters = listOf("I"),
        ),
    ),
)

val skipLaunchAnimationPatch = patch(
    name = "Skip launch animation",
    description = "Shortens the SharkClean robot launch animation and starts the app when it ends.",
    default = true,
) {
    compatibleWith(Constants.SHARKCLEAN)

    execute {
        launchAnimationFingerprint.method.apply {
            val durationIndex = launchAnimationFingerprint.instructionMatches[1].index
            val durationInstruction = getInstruction<FiveRegisterInstruction>(durationIndex)
            addInstructions(
                durationIndex,
                "const-wide/16 v${durationInstruction.registerD}, 0x1",
            )

            val repeatIndex = launchAnimationFingerprint.instructionMatches[2].index + 1
            val repeatInstruction = getInstruction<FiveRegisterInstruction>(repeatIndex)
            addInstructions(
                repeatIndex,
                """
                    const/4 t0, 0x0
                    invoke-virtual { v${repeatInstruction.registerC}, t0 }, Landroid/animation/ValueAnimator;->setRepeatCount(I)V
                """,
            )
            replaceInstruction(repeatIndex + 2, "nop")
        }
    }
}
