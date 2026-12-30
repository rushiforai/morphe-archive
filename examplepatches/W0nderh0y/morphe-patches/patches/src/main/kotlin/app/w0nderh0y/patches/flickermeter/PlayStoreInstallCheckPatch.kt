package app.w0nderh0y.patches.flickermeter

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.w0nderh0y.patches.shared.Constants.COMPATIBILITY_FLICKER_METER

@Suppress("unused")
val playStoreInstallCheckPatch = patch(
    name = "Disable Play Store Install Check",
    description = "Skips the PairIP local installer check so sideloaded installs do not show the Play Store paywall screen.",
    default = true
) {
    compatibleWith(COMPATIBILITY_FLICKER_METER)

    execute {
        LocalInstallerCheckFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """
        )
    }
}
