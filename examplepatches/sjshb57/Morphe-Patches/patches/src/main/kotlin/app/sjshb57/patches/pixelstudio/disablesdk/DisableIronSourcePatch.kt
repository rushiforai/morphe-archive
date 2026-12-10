package app.sjshb57.patches.pixelstudio.disablesdk

import app.morphe.patcher.patch.patch
import app.sjshb57.patches.pixelstudio.patchNativeInstruction
import app.sjshb57.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val disableIronSourcePatch = patch(
    name = "Disable IronSource",
    description = "Disables selected IronSource calls to prevent errors when opening the About page.",
    default = true,
) {
    compatibleWith(AppCompatibilities.PIXEL_STUDIO)
    category("Disable SDKs")
    execute {
        patchNativeInstruction(
            offsets = listOf(0x171D1D0L, 0x171D230L),
            expected = byteArrayOf(0xFE.toByte(), 0x0F, 0x1E, 0xF8.toByte(), 0xF4.toByte(), 0x4F, 0x01, 0xA9.toByte()),
            replacement = byteArrayOf(0x00, 0x00, 0x80.toByte(), 0x52, 0xC0.toByte(), 0x03, 0x5F, 0xD6.toByte()),
        )
    }
}
