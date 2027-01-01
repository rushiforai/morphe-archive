package app.dutchpharaoh.patches.gearslip.music

import app.dutchpharaoh.patches.shared.Constants.COMPATIBILITY_GEARSLIP
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.smali.ExternalLabel

private const val EXTENSION_CLASS = "Lapp/dutchpharaoh/extension/gearslip/NoCarAutoplayPatch;"

/** `ScreenProjector.start(...)`: a new projection to the car, logged as "projecting WxH @ dpi". */
internal object ProjectionStartFingerprint : Fingerprint(
    definingClass = "Lapp/seb3thehacker/gearslip/ScreenProjector;",
    name = "start",
    returnType = "V",
    filters = listOf(string("projecting ")),
)

/** `GearslipRunner.onInputMessage(type, payload)`: a touch from the car, logged as "<- Touch action=". */
internal object CarTouchFingerprint : Fingerprint(
    definingClass = "Lapp/seb3thehacker/gearslip/GearslipRunner;",
    name = "onInputMessage",
    filters = listOf(string("<- Touch action=")),
)

/** `CarKeys.onKey(keyCode, down, longPress)`: a key from the car. True when it was handled. */
internal object CarKeyFingerprint : Fingerprint(
    definingClass = "Lapp/seb3thehacker/gearslip/car/CarKeys;",
    name = "onKey",
    returnType = "Z",
    parameters = listOf("I", "Z", "Z"),
)

@Suppress("unused")
val noCarAutoplayPatch = patch(
    name = "No autoplay from the car",
    description = "Some cars, such as the 2023 Hyundai Kona, press Play themselves shortly after connecting, " +
        "even with the car's own resume option off. This ignores the car's Play key for the first 30 seconds " +
        "of a connection, until you touch the screen. Play/pause on the steering wheel keeps working.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GEARSLIP)

    extendWith("extensions/extension.mpe")

    execute {
        ProjectionStartFingerprint.method.addInstruction(0, "invoke-static { }, $EXTENSION_CLASS->connected()V")

        CarTouchFingerprint.let {
            val index = it.instructionMatches.first().index
            it.method.addInstruction(index + 1, "invoke-static { }, $EXTENSION_CLASS->touched()V")
        }

        CarKeyFingerprint.method.apply {
            addInstructionsWithLabels(
                0,
                """
                    invoke-static { p0 }, $EXTENSION_CLASS->ignore(I)Z
                    move-result v0
                    if-eqz v0, :keep
                    const/4 v0, 0x1
                    return v0
                """,
                ExternalLabel("keep", getInstruction(0)),
            )
        }
    }
}
