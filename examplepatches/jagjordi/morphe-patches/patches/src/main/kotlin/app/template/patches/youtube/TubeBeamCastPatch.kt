package app.template.patches.youtube

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.YOUTUBE_COMPATIBILITY

private const val HELPER = "Lapp/template/extension/extension/TubeBeamCast;"

// Extension switch that turns the TubeBeam entries of the Cast button list on.
val TubeBeamCastEnabledFingerprint = Fingerprint(
    definingClass = HELPER,
    name = "isEnabled",
    returnType = "Z",
    parameters = listOf(),
)

@Suppress("unused")
val tubeBeamCastPatch = bytecodePatch(
    name = "TubeBeam Cast",
    description = "Adds TubeBeam to the Cast button. With the TubeBeam app installed, tapping " +
        "the Cast button while a video is open offers to send the video to SmartTube on an " +
        "Android TV, or with a long press to add it to the queue of the TV, next to the usual " +
        "Cast dialog. The " +
        "Cast button is also shown when no Cast device is on the network.",
    default = false,
) {
    dependsOn(castButtonHookPatch)

    compatibleWith(YOUTUBE_COMPATIBILITY)

    extendWith("extensions/extension.mpe")

    execute {
        TubeBeamCastEnabledFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """,
        )
    }
}
