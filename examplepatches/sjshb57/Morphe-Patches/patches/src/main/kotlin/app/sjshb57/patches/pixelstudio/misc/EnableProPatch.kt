package app.sjshb57.patches.pixelstudio.misc

import app.morphe.patcher.patch.patch
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.pixelstudio.patchNativeInstruction

@Suppress("unused")
val enableProPatch = patch(
    name = "Enable Pro",
    description = "Unlocks Pro features.",
    default = true,
) {
    compatibleWith(AppCompatibilities.PIXEL_STUDIO)
    category("Misc")
    execute {
        patchNativeInstruction(
            offsets = listOf(0x160B4ECL),
            expected = byteArrayOf(0xFE.toByte(), 0x0F, 0x1E, 0xF8.toByte(), 0xF4.toByte(), 0x4F, 0x01, 0xA9.toByte()),
            replacement = byteArrayOf(0x20, 0x00, 0x80.toByte(), 0x52, 0xC0.toByte(), 0x03, 0x5F, 0xD6.toByte()),
        )
    }
}
