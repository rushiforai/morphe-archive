package app.template.patches.vitruvian.justlift

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_VITRUVIAN

@Suppress("unused")
val enableJustLiftPatch = patch(
    name = "Enable Just Lift",
    description = "Unlocks Just Lift mode, its progression toggles and mirror mode.",
    default = true
) {
    compatibleWith(COMPATIBILITY_VITRUVIAN)

    execute {
        // Force 'available', 'progressionToggles' and 'mirrorMode' to true, both for the
        // feature set received from the server and for the built-in default feature set.
        JustLiftFeatureDeserializingConstructorFingerprint.method.addInstructions(
            0,
            """
                const/4 p3, 0x1
                const/4 p5, 0x1
                const/4 p6, 0x1
            """
        )

        JustLiftFeatureConstructorFingerprint.method.addInstructions(
            0,
            """
                const/4 p2, 0x1
                const/4 p4, 0x1
                const/4 p5, 0x1
            """
        )
    }
}
