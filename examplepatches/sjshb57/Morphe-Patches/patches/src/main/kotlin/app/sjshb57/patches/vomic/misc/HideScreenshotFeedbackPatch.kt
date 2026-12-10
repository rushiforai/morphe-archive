package app.sjshb57.patches.vomic.misc

import app.morphe.patcher.patch.patch
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.vomic.patchNativeInstruction

@Suppress("unused")
val hideScreenshotFeedbackPatch = patch(
    name = "Hide Screenshot Feedback",
    description = "Hides the feedback overlay shown after taking a screenshot.",
    default = true,
) {
    compatibleWith(AppCompatibilities.VOMIC)
    category("Misc")
    execute {
        patchNativeInstruction(0x723230L,
            byteArrayOf(0x21, 0x00, 0x80.toByte(), 0xD2.toByte()),
            byteArrayOf(0x52, 0x00, 0x00, 0x14))
    }
}
