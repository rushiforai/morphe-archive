package app.sjshb57.patches.pixelstudio.disablesdk

import app.morphe.patcher.patch.patch
import app.sjshb57.patches.pixelstudio.patchNativeInstruction
import app.sjshb57.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val disableAppCenterPatch = patch(
    name = "Disable AppCenter",
    description = "Skips AppCenter initialization and event reporting while preserving startup callbacks.",
    default = true,
) {
    compatibleWith(AppCompatibilities.PIXEL_STUDIO)
    category("Disable SDKs")
    execute {
        patchNativeInstruction(
            offsets = listOf(0xEEFCCCL),
            expected = byteArrayOf(0x99.toByte(), 0x99.toByte(), 0x00, 0xD0.toByte()),
            replacement = byteArrayOf(0xAE.toByte(), 0x00, 0x00, 0x14),
        )
        patchNativeInstruction(
            offsets = listOf(0xEF2E50L, 0xEF2F94L),
            expected = byteArrayOf(0xFE.toByte(), 0x57, 0xBE.toByte(), 0xA9.toByte()),
            replacement = byteArrayOf(0xC0.toByte(), 0x03, 0x5F, 0xD6.toByte()),
        )
    }
}
