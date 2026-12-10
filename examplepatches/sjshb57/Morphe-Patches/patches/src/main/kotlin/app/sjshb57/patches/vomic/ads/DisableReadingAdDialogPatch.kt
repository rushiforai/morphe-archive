package app.sjshb57.patches.vomic.ads

import app.morphe.patcher.patch.patch
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.vomic.patchNativeInstruction

@Suppress("unused")
val disableReadingAdDialogPatch = patch(
    name = "Disable Reading Ad Dialog",
    description = "Disables the automatic reading ad promotion dialog without changing membership status.",
    default = true,
) {
    compatibleWith(AppCompatibilities.VOMIC)
    category("Ads")
    execute {
        patchNativeInstruction(0xC4A1E0L,
            byteArrayOf(0xA0.toByte(), 0x83.toByte(), 0x5E, 0xF8.toByte()),
            byteArrayOf(0x08, 0x00, 0x00, 0x14))
    }
}
