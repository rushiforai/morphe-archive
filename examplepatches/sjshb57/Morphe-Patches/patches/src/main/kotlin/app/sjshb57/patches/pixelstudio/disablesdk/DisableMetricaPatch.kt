package app.sjshb57.patches.pixelstudio.disablesdk

import app.morphe.patcher.patch.patch
import app.sjshb57.patches.pixelstudio.patchNativeInstruction
import app.sjshb57.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val disableMetricaPatch = patch(
    name = "Disable Yandex Metrica",
    description = "Uses the dummy Metrica implementation instead of the Android SDK.",
    default = true,
) {
    compatibleWith(AppCompatibilities.PIXEL_STUDIO)
    category("Disable SDKs")
    execute {
        patchNativeInstruction(
            offsets = listOf(0xEF4264L),
            expected = byteArrayOf(0x01, 0x02, 0x00, 0x54),
            replacement = byteArrayOf(0x10, 0x00, 0x00, 0x14),
        )
    }
}
