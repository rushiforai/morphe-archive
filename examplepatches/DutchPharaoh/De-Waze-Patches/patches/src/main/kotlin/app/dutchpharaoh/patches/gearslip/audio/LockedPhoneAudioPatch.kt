package app.dutchpharaoh.patches.gearslip.audio

import app.dutchpharaoh.patches.shared.Constants.COMPATIBILITY_GEARSLIP
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction

private const val EXTENSION_CLASS = "Lapp/dutchpharaoh/extension/gearslip/LockedPhoneAudioPatch;"
private const val ACTIVITY = "Lapp/seb3thehacker/gearslip/GearslipActivity;"

/** `GearslipActivity.askAudioCapture()`: asks Android for the screen capture consent behind the car audio. */
internal object AskAudioCaptureFingerprint : Fingerprint(
    definingClass = ACTIVITY,
    name = "askAudioCapture",
    returnType = "V",
    parameters = listOf(),
)

/** The answer to that consent: starts AudioCaptureService, or logs "audio: capture consent declined". */
internal object AudioConsentResultFingerprint : Fingerprint(
    name = "onActivityResult",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        string("audio: capture consent declined"),
    ),
)

/** When the car's screen is up, Gearslip moves itself off the phone's screen. */
internal object StepAsideFingerprint : Fingerprint(
    filters = listOf(
        string("the car's screen is up - moving Gearslip off the phone's screen"),
        methodCall(definingClass = "Landroid/app/Activity;", name = "moveTaskToBack"),
    ),
)

@Suppress("unused")
val lockedPhoneAudioPatch = patch(
    name = "Audio with a locked phone",
    description = "Starts the car audio (audio through Gearslip) when the phone is still locked as it is " +
        "connected. Gearslip shows itself over the lock screen only for the moment it asks Android for the " +
        "audio, then steps aside to the lock screen again.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GEARSLIP)

    extendWith("extensions/extension.mpe")

    execute {
        // Before the consent is asked: over the lock screen, if the phone is locked.
        AskAudioCaptureFingerprint.method.addInstructions(
            0,
            "invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->beforeConsent(Landroid/app/Activity;)V",
        )

        // The answer: step back behind the lock screen shortly after.
        AudioConsentResultFingerprint.method.addInstructions(
            0,
            "invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->consentAnswered(Ljava/lang/Object;)V",
        )

        // Moving off the phone's screen waits for the answer.
        StepAsideFingerprint.let { fingerprint ->
            val match = fingerprint.instructionMatches.last()
            val call = fingerprint.method.getInstruction<FiveRegisterInstruction>(match.index)
            fingerprint.method.replaceInstruction(
                match.index,
                "invoke-static { v${call.registerC}, v${call.registerD} }, " +
                    "$EXTENSION_CLASS->moveTaskToBack(Landroid/app/Activity;Z)Z",
            )
        }
    }
}
