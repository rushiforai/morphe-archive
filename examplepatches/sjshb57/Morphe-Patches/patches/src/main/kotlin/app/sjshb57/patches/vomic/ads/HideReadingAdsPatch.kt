package app.sjshb57.patches.vomic.ads

import app.morphe.patcher.patch.patch
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.vomic.patchNativeInstruction

@Suppress("unused")
val hideReadingAdsPatch = patch(
    name = "Hide Reading Ads",
    description = "Hides chapter advertising areas and the reward-ad promotion entry without changing membership status.",
    default = true,
) {
    compatibleWith(AppCompatibilities.VOMIC)
    category("Ads")
    execute {
        patchNativeInstruction(0x977FF8L,
            byteArrayOf(0x76, 0x8D.toByte(), 0xF6.toByte(), 0x97.toByte(), 0x01, 0xF0.toByte(), 0x5F, 0xF8.toByte()),
            byteArrayOf(0x00, 0x00, 0x80.toByte(), 0xD2.toByte(), 0x21, 0x00, 0x00, 0x14))
    }
}
