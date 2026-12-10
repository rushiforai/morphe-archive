package app.sjshb57.patches.pixelstudio.disablesdk

import app.morphe.patcher.patch.patch
import app.sjshb57.patches.pixelstudio.patchNativeInstruction
import app.sjshb57.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val disableUnityAdsPatch = patch(
    name = "Disable Unity Ads",
    description = "Uses the unsupported platform implementation instead of initializing the Android ads SDK.",
    default = true,
) {
    compatibleWith(AppCompatibilities.PIXEL_STUDIO)
    category("Disable SDKs")
    execute {
        patchNativeInstruction(
            offsets = listOf(0x1E491CCL),
            expected = byteArrayOf(0x80.toByte(), 0x02, 0x40, 0xF9.toByte()),
            replacement = byteArrayOf(0x52, 0x00, 0x00, 0x14),
        )
    }
}
