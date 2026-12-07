package app.template.patches.vitruvian.sound

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_VITRUVIAN

private const val EXTENSION_CLASS = "Lapp/template/extension/vitruvian/EnableSoundsPatch;"

@Suppress("unused")
val enableSoundsPatch = patch(
    name = "Enable workout sounds",
    description = "Unlocks the workout sounds setting that is disabled in the app.",
    default = true
) {
    compatibleWith(COMPATIBILITY_VITRUVIAN)

    extendWith("extensions/extension.mpe")

    execute {
        // Mark the 'workoutSounds' feature as available, both for the feature set
        // received from the server and for the built-in default feature set.
        SubscriptionFeatureSetDeserializingConstructorFingerprint.method.addInstruction(
            0,
            "invoke-static { p9 }, $EXTENSION_CLASS->unlockFeature(Ljava/lang/Object;)V"
        )

        SubscriptionFeatureSetConstructorFingerprint.method.addInstruction(
            0,
            "invoke-static { p8 }, $EXTENSION_CLASS->unlockFeature(Ljava/lang/Object;)V"
        )
    }
}
