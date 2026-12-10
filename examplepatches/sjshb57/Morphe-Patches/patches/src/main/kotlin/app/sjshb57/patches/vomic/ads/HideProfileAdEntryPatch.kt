package app.sjshb57.patches.vomic.ads

import app.morphe.patcher.patch.patch
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.vomic.patchNativeInstruction

@Suppress("unused")
val hideProfileAdEntryPatch = patch(
    name = "Hide Profile Ad Entry",
    description = "Hides the advertising entry in the profile toolbar.",
    default = true,
) {
    compatibleWith(AppCompatibilities.VOMIC)
    category("Ads")
    execute {
        patchNativeInstruction(0x99E61CL,
            byteArrayOf(0x41, 0x00, 0x80.toByte(), 0xD2.toByte()),
            byteArrayOf(0x0A, 0x00, 0x00, 0x14))
    }
}
