package app.template.patches.vitruvian.modes

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_VITRUVIAN

@Suppress("unused")
val unlockWorkoutModesPatch = patch(
    name = "Unlock workout modes",
    description = "Makes every workout mode available (Old School, Pump, Echo, Eccentric, etc.) " +
        "in Just Lift, routines and single exercises. Echo still requires a Trainer+ or newer.",
    default = true
) {
    compatibleWith(COMPATIBILITY_VITRUVIAN)

    execute {
        // Mark every mode received from the server as available.
        WorkoutModeAvailabilityConstructorFingerprint.method.addInstruction(
            0,
            "const/4 p3, 0x1"
        )
    }
}
