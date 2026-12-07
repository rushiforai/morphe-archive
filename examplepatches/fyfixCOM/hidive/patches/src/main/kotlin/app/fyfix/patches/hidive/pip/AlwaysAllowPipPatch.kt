package app.fyfix.patches.hidive.pip

import app.fyfix.patches.hidive.shared.Constants.COMPATIBILITY_HIDIVE
import app.fyfix.patches.hidive.shared.Fingerprints.SetPipEnabledFingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch

/**
 * The React Native player config may carry pipEnabled = false, which reaches
 * PictureInPictureService through PlayerManagerConfigToggles.setPipEnabled.
 * Forcing the argument to true keeps the feature on. Doris still turns PiP
 * off while casting, because that call goes through a different path.
 */
@Suppress("unused")
val alwaysAllowPipPatch = patch(
    name = "Always allow picture-in-picture",
    description = "Keeps picture-in-picture available even when the app's own player " +
        "configuration turns it off, so leaving the app while a video plays keeps it in a " +
        "floating window. PiP is still paused while casting, and the device must support it.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_HIDIVE)

    execute {
        SetPipEnabledFingerprint.method.addInstruction(0, "const/4 p1, 0x1")
    }
}
